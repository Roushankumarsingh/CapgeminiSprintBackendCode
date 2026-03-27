package com.wallet_service.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;

import com.wallet_service.DTO.NotificationDTO;
import com.wallet_service.DTO.TopUpDTO;
import com.wallet_service.DTO.TransferMoneyDTO;
import com.wallet_service.DTO.WalletInfo;
import com.wallet_service.JPA.IdempotencyJpa;
import com.wallet_service.JPA.LedgerJpa;
import com.wallet_service.JPA.TransactionJpa;
import com.wallet_service.JPA.WalletJpa;
import com.wallet_service.UserRequsetInterface.UserRequestInterface;
import com.wallet_service.entity.Idempotency;
import com.wallet_service.entity.LedgerEntry;
import com.wallet_service.entity.Transactions;
import com.wallet_service.entity.Wallet;
import com.wallet_service.enums.LedgerType;
import com.wallet_service.enums.TransactionType;
import com.wallet_service.enums.WalletStatus;
import com.wallet_service.enums.WalletTier;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class WalletService {

    private final LedgerJpa ljpa;
    private final TransactionJpa tjpa;
    private final WalletJpa wjpa;
    private final LedgerService ls;
    private final TransactionService ts;
    private final NotificationService ns;
    private final IdempotencyService is;
    private final UserRequestInterface uri ;

    public WalletService(LedgerJpa ljpa, TransactionJpa tjpa, WalletJpa wjpa,
                         LedgerService ls, TransactionService ts, IdempotencyService is,
                         NotificationService ns , UserRequestInterface uri) {
        this.ljpa = ljpa;
        this.tjpa = tjpa;
        this.uri = uri;
        this.wjpa = wjpa;
        this.ls = ls;
        this.ts = ts;
        this.is = is;
        this.ns = ns;
    }

    private Map<String, Object> jsonResponse(String status, String message, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }

    // Create wallet
    public ResponseEntity<Map<String,Object>> createWallet(Long userId) {
        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setWalletStaus(WalletStatus.ACTIVE);
        wallet.setTier(WalletTier.SILVER);
        wallet.setRewardPoints(0.0);
        wallet.setTotalBalance(0.0);
        wjpa.save(wallet);
        return ResponseEntity.ok(jsonResponse("success", "Wallet created", null));
    }

    // Transfer money
    @Transactional
    public ResponseEntity<Map<String,Object>> transferMoney(TransferMoneyDTO dto) {
        String email = dto.getEmail();
        
        Long fromUser = uri.getIdByPhoneNumber(dto.getFromUser()) ;
        Long toUser = uri.getIdByPhoneNumber(dto.getToUser());
        double amount = dto.getAmount();
        String key = dto.getKey();

        Optional<Idempotency> existing = is.find(key);
        if (existing.isPresent()) {
            return ResponseEntity.ok(jsonResponse("success", existing.get().getResponse(), null));
        }

        Idempotency idm = new Idempotency();
        idm.setCreatedAt(LocalDateTime.now());
        idm.setKey(key);
        is.save(idm);

        try {
            if (fromUser.equals(toUser)) {
                idm.setResponse("Cannot transfer to self");
                is.save(idm);
                return ResponseEntity.badRequest().body(jsonResponse("error", "Cannot transfer to self", null));
            }

            Optional<Wallet> senderOpt = wjpa.findByUserId(fromUser);
            Optional<Wallet> receiverOpt = wjpa.findByUserId(toUser);

            if (senderOpt.isEmpty()) return ResponseEntity.badRequest().body(jsonResponse("error", "Sender not found", null));
            if (receiverOpt.isEmpty()) return ResponseEntity.badRequest().body(jsonResponse("error", "Receiver not found", null));

            Wallet sender = senderOpt.get();
            Wallet receiver = receiverOpt.get();

            if (sender.getWalletStaus() == WalletStatus.BLOCKED) return ResponseEntity.badRequest().body(jsonResponse("error", "Sender blocked", null));
            if (receiver.getWalletStaus() == WalletStatus.BLOCKED) return ResponseEntity.badRequest().body(jsonResponse("error", "Receiver blocked", null));

            boolean checkSender = ls.countAndSumTotalTransaction(fromUser, amount);
            if (!checkSender) return ResponseEntity.badRequest().body(jsonResponse("error", "Transfer limit exceeded", null));
            if (sender.getTotalBalance() < amount) return ResponseEntity.badRequest().body(jsonResponse("error", "Insufficient balance", null));

            Transactions trans = new Transactions();
            trans.setType(TransactionType.TRANSFER);
            trans.setAmount(amount);
            trans.setCreatedAt(LocalDateTime.now());
            trans.setFromUserId(fromUser);
            trans.setToUserId(toUser);
            trans = tjpa.save(trans);

            // Debit sender
            sender.setTotalBalance(sender.getTotalBalance() - amount);
            LedgerEntry debited = new LedgerEntry();
            debited.setAmount(amount);
            debited.setCreatedAt(LocalDateTime.now());
            debited.setTransactionId(trans.getId());
            debited.setType(LedgerType.DEBIT);
            debited.setWalletId(sender.getId());
            ljpa.save(debited);

            // Credit receiver
            receiver.setTotalBalance(receiver.getTotalBalance() + amount);
            LedgerEntry credited = new LedgerEntry();
            credited.setAmount(amount);
            credited.setCreatedAt(LocalDateTime.now());
            credited.setTransactionId(trans.getId());
            credited.setType(LedgerType.CREDIT);
            credited.setWalletId(receiver.getId());
            ljpa.save(credited);

            // Update reward points for sender
            double totalPoints = amount / 100.0;
            double rewardPoints = sender.getTotalRewardPoint() + totalPoints;
            sender.setTotalRewardPoint(rewardPoints);
            sender.setRewardPoints(sender.getRewardPoints() + totalPoints);
            if (rewardPoints >= 5000) sender.setTier(WalletTier.PLATINUM);
            else if (rewardPoints >= 1000) sender.setTier(WalletTier.GOLD);
            else sender.setTier(WalletTier.SILVER);

            wjpa.save(sender);
            wjpa.save(receiver);

            idm.setResponse("Transfer Successful");
            is.save(idm);

            NotificationDTO dtos = new NotificationDTO();
            dtos.setEmail(email);
            dtos.setSubject("Payment !!");
            dtos.setBody("Payment successful for the amount " + amount + " to user " + toUser);
            ns.sendNotification(dtos);

            return ResponseEntity.ok(jsonResponse("success", "Transfer successful", null));

        } catch (Exception e) {
            idm.setResponse("Transfer failed: " + e.getMessage());
            is.save(idm);
            return ResponseEntity.badRequest().body(jsonResponse("error", e.getMessage(), null));
        }
    }

    // Top-up
    @Transactional
    public ResponseEntity<Map<String,Object>> topUp(TopUpDTO dto) {
        String email = dto.getEmail();
        Long fromUser = dto.getFromUser();
        double amount = dto.getAmount();
        String key = dto.getKey();

        Optional<Idempotency> existing = is.find(key);
        if (existing.isPresent()) {
            return ResponseEntity.ok(jsonResponse("success", existing.get().getResponse(), null));
        }

        Idempotency idm = new Idempotency();
        idm.setCreatedAt(LocalDateTime.now());
        idm.setKey(key);
        is.save(idm);

        Optional<Wallet> walletOpt = wjpa.findByUserId(fromUser);
        if (walletOpt.isEmpty()) return ResponseEntity.badRequest().body(jsonResponse("error", "Wallet not found, verify KYC first", null));

        Wallet wallet = walletOpt.get();
        if (wallet.getWalletStaus() == WalletStatus.BLOCKED) return ResponseEntity.badRequest().body(jsonResponse("error", "Wallet is blocked", null));
        if (amount <= 0) return ResponseEntity.badRequest().body(jsonResponse("error", "Amount must be positive", null));
        if (!ts.checkDailyTopUpLimit(fromUser, amount)) return ResponseEntity.badRequest().body(jsonResponse("error", "Top-up limit exceeded", null));

        boolean checkFirstTopUp = ls.checkFirstTopUpForPoints(fromUser);

        Transactions trans = new Transactions();
        trans.setFromUserId(fromUser);
        trans.setAmount(amount);
        trans.setCreatedAt(LocalDateTime.now());
        trans.setType(TransactionType.TOPUP);
        trans = tjpa.save(trans);

        LedgerEntry ledger = new LedgerEntry();
        ledger.setAmount(amount);
        ledger.setCreatedAt(LocalDateTime.now());
        ledger.setTransactionId(trans.getId());
        ledger.setType(LedgerType.CREDIT);
        ledger.setWalletId(wallet.getId());
        ljpa.save(ledger);

        wallet.setTotalBalance(wallet.getTotalBalance() + amount);
        double points = checkFirstTopUp ? 100 + (amount / 100.0) : (amount / 100.0);
        wallet.setTotalRewardPoint(wallet.getTotalRewardPoint() + points);
        wallet.setRewardPoints(wallet.getRewardPoints() + points);

        double rewardsPoints = wallet.getTotalRewardPoint();
        if (rewardsPoints >= 5000) wallet.setTier(WalletTier.PLATINUM);
        else if (rewardsPoints >= 1000) wallet.setTier(WalletTier.GOLD);
        else wallet.setTier(WalletTier.SILVER);

        wjpa.save(wallet);
        idm.setResponse("Top-up successful");
        is.save(idm);

        NotificationDTO dtos = new NotificationDTO();
        dtos.setEmail(email);
        dtos.setSubject("Top Up !!");
        dtos.setBody("Top-up successful for amount " + amount);
        ns.sendNotification(dtos);

        return ResponseEntity.ok(jsonResponse("success", "Top-up successful", null));
    }

    // Cashback redeem
    @Transactional
    public ResponseEntity<Map<String,Object>> cashbackReedm(TopUpDTO dto) {
        String email = dto.getEmail();
        Long fromUser = dto.getFromUser();
        double withdrawPoints = dto.getAmount();
        String key = dto.getKey();

        Optional<Idempotency> existing = is.find(key);
        if (existing.isPresent()) return ResponseEntity.ok(jsonResponse("success", existing.get().getResponse(), null));

        Idempotency idm = new Idempotency();
        idm.setCreatedAt(LocalDateTime.now());
        idm.setKey(key);
        is.save(idm);

        Optional<Wallet> walletOpt = wjpa.findByUserId(fromUser);
        if (walletOpt.isEmpty()) return ResponseEntity.badRequest().body(jsonResponse("error", "Wallet not found", null));

        Wallet wallet = walletOpt.get();
        if (wallet.getWalletStaus() == WalletStatus.BLOCKED) return ResponseEntity.badRequest().body(jsonResponse("error", "Wallet is blocked", null));
        if (withdrawPoints <= 0) return ResponseEntity.badRequest().body(jsonResponse("error", "Withdraw points must be > 0", null));
        if (withdrawPoints > wallet.getRewardPoints()) return ResponseEntity.badRequest().body(jsonResponse("error", "Not enough reward points", null));

        wallet.setRewardPoints(wallet.getRewardPoints() - withdrawPoints);
        wallet.setTotalBalance(wallet.getTotalBalance() + withdrawPoints);
        wjpa.save(wallet);

        Transactions trans = new Transactions();
        trans.setAmount(withdrawPoints);
        trans.setFromUserId(fromUser);
        trans.setCreatedAt(LocalDateTime.now());
        trans.setType(TransactionType.REWARD);
        trans = tjpa.save(trans);

        LedgerEntry ledger = new LedgerEntry();
        ledger.setAmount(withdrawPoints);
        ledger.setCreatedAt(LocalDateTime.now());
        ledger.setTransactionId(trans.getId());
        ledger.setType(LedgerType.CREDIT);
        ledger.setWalletId(wallet.getId());
        ljpa.save(ledger);

        idm.setResponse("Cashback successful");
        is.save(idm);

        NotificationDTO dtos = new NotificationDTO();
        dtos.setEmail(email);
        dtos.setSubject("Cashback !!");
        dtos.setBody("Cashback redeemed: " + withdrawPoints);
        ns.sendNotification(dtos);

        return ResponseEntity.ok(jsonResponse("success", "Cashback successful", null));
    }

    // Wallet info (unchanged)
    
    @Cacheable(value = "wallets" , key= "#fromUser" )
    public WalletInfo getWalletInfo(Long fromUser) {
    	System.out.println("This is coming from the database");
        Optional<Wallet> option = wjpa.findByUserId(fromUser);
        if (option.isPresent()) {
            Wallet wallet = option.get();
            WalletInfo dto = new WalletInfo();
            dto.setId(wallet.getId());
            dto.setRewardPoints(wallet.getRewardPoints());
            dto.setTotalBalance(wallet.getTotalBalance());
            dto.setTotalRewardPoint(wallet.getTotalRewardPoint());
            dto.setWalletStaus(wallet.getWalletStaus());
            return dto;
        }
        return null;
    }

    public ResponseEntity<Map<String,Object>> blockWalletByAdmin(Long userId) {
        Optional<Wallet> option = wjpa.findByUserId(userId);
        if (option.isEmpty()) return ResponseEntity.badRequest().body(jsonResponse("error", "Wallet not found", null));

        option.get().setWalletStaus(WalletStatus.BLOCKED);
        wjpa.save(option.get());
        return ResponseEntity.ok(jsonResponse("success", "Wallet blacklisted", null));
    }

    public ResponseEntity<Map<String,Object>> activeBackBlockedWallet(Long userId) {
        Optional<Wallet> option = wjpa.findByUserId(userId);
        if (option.isEmpty()) return ResponseEntity.badRequest().body(jsonResponse("error", "Wallet not found", null));

        option.get().setWalletStaus(WalletStatus.ACTIVE);
        wjpa.save(option.get());
        return ResponseEntity.ok(jsonResponse("success", "Wallet activated again", null));
    }
}