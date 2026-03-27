package com.wallet_service;

import com.wallet_service.DTO.NotificationDTO;
import com.wallet_service.DTO.TopUpDTO;
import com.wallet_service.DTO.TransferMoneyDTO;
import com.wallet_service.DTO.WalletInfo;
import com.wallet_service.JPA.IdempotencyJpa;
import com.wallet_service.JPA.LedgerJpa;
import com.wallet_service.JPA.TransactionJpa;
import com.wallet_service.JPA.WalletJpa;
import com.wallet_service.Service.IdempotencyService;
import com.wallet_service.Service.LedgerService;
import com.wallet_service.Service.NotificationService;
import com.wallet_service.Service.TransactionService;
import com.wallet_service.Service.WalletService;
import com.wallet_service.UserRequsetInterface.UserRequestInterface;
import com.wallet_service.entity.Idempotency;
import com.wallet_service.entity.LedgerEntry;
import com.wallet_service.entity.Transactions;
import com.wallet_service.entity.Wallet;
import com.wallet_service.enums.LedgerType;
import com.wallet_service.enums.TransactionType;
import com.wallet_service.enums.WalletStatus;
import com.wallet_service.enums.WalletTier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WalletServiceTest {

    private LedgerJpa ledgerJpa;
    private TransactionJpa transactionJpa;
    private WalletJpa walletJpa;
    private LedgerService ledgerService;
    private TransactionService transactionService;
    private NotificationService notificationService;
    private IdempotencyService idempotencyService;
    private UserRequestInterface uri;
    private WalletService walletService;

    @BeforeEach
    void setUp() {
        ledgerJpa = mock(LedgerJpa.class);
        transactionJpa = mock(TransactionJpa.class);
        walletJpa = mock(WalletJpa.class);
        ledgerService = mock(LedgerService.class);
        transactionService = mock(TransactionService.class);
        notificationService = mock(NotificationService.class);
        idempotencyService = mock(IdempotencyService.class);
        uri = mock(UserRequestInterface.class);

        walletService = new WalletService(ledgerJpa, transactionJpa, walletJpa, ledgerService,
                transactionService, idempotencyService, notificationService, uri);
    }

    // ------------------- createWallet -------------------
    @Test
    void testCreateWallet() {
        Long userId = 1L;

        ResponseEntity<Map<String, Object>> response = walletService.createWallet(userId);

        assertEquals("success", response.getBody().get("status"));
        assertEquals("Wallet created", response.getBody().get("message"));
        verify(walletJpa, times(1)).save(any(Wallet.class));
    }

    // ------------------- transferMoney -------------------
    @Test
    void testTransferMoney_Success() {
        TransferMoneyDTO dto = new TransferMoneyDTO();
        dto.setFromUser("1111");
        dto.setToUser("2222");
        dto.setAmount(500);
        dto.setEmail("test@mail.com");
        dto.setKey("key123");

        when(uri.getIdByPhoneNumber("1111")).thenReturn(1L);
        when(uri.getIdByPhoneNumber("2222")).thenReturn(2L);
        when(idempotencyService.find("key123")).thenReturn(Optional.empty());

        Wallet sender = new Wallet();
        sender.setId(1L);
        sender.setUserId(1L);
        sender.setTotalBalance(1000);
        sender.setWalletStaus(WalletStatus.ACTIVE);
        sender.setRewardPoints(0.0);
        sender.setTotalRewardPoint(0.0);

        Wallet receiver = new Wallet();
        receiver.setId(2L);
        receiver.setUserId(2L);
        receiver.setTotalBalance(500);
        receiver.setWalletStaus(WalletStatus.ACTIVE);

        when(walletJpa.findByUserId(1L)).thenReturn(Optional.of(sender));
        when(walletJpa.findByUserId(2L)).thenReturn(Optional.of(receiver));
        when(ledgerService.countAndSumTotalTransaction(1L, 500)).thenReturn(true);
        when(transactionJpa.save(any(Transactions.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<Map<String, Object>> response = walletService.transferMoney(dto);

        assertEquals("success", response.getBody().get("status"));
        assertEquals("Transfer successful", response.getBody().get("message"));

        assertEquals(500, sender.getTotalBalance());
        assertEquals(1000, receiver.getTotalBalance());
        verify(notificationService, times(1)).sendNotification(any(NotificationDTO.class));
    }

    @Test
    void testTransferMoney_SenderNotFound() {
        TransferMoneyDTO dto = new TransferMoneyDTO();
        dto.setFromUser("1111");
        dto.setToUser("2222");
        dto.setKey("key123");

        when(uri.getIdByPhoneNumber("1111")).thenReturn(1L);
        when(uri.getIdByPhoneNumber("2222")).thenReturn(2L);
        when(idempotencyService.find("key123")).thenReturn(Optional.empty());
        when(walletJpa.findByUserId(1L)).thenReturn(Optional.empty());

        ResponseEntity<Map<String, Object>> response = walletService.transferMoney(dto);

        assertEquals("error", response.getBody().get("status"));
        assertEquals("Sender not found", response.getBody().get("message"));
    }

    // ------------------- topUp -------------------
    @Test
    void testTopUp_Success() {
        TopUpDTO dto = new TopUpDTO();
        dto.setFromUser(1L);
        dto.setAmount(500);
        dto.setEmail("test@mail.com");
        dto.setKey("topup123");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUserId(1L);
        wallet.setWalletStaus(WalletStatus.ACTIVE);
        wallet.setTotalBalance(100);

        when(walletJpa.findByUserId(1L)).thenReturn(Optional.of(wallet));
        when(idempotencyService.find("topup123")).thenReturn(Optional.empty());
        when(transactionService.checkDailyTopUpLimit(1L, 500)).thenReturn(true);
        when(transactionJpa.save(any(Transactions.class))).thenAnswer(i -> i.getArgument(0));
        when(ledgerJpa.save(any(LedgerEntry.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<Map<String, Object>> response = walletService.topUp(dto);

        assertEquals("success", response.getBody().get("status"));
        assertEquals("Top-up successful", response.getBody().get("message"));
        assertEquals(600, wallet.getTotalBalance());
        verify(notificationService, times(1)).sendNotification(any(NotificationDTO.class));
    }

    // ------------------- cashbackReedm -------------------
    @Test
    void testCashbackReedm_Success() {
        TopUpDTO dto = new TopUpDTO();
        dto.setFromUser(1L);
        dto.setAmount(100);
        dto.setEmail("test@mail.com");
        dto.setKey("cashback123");

        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUserId(1L);
        wallet.setWalletStaus(WalletStatus.ACTIVE);
        wallet.setRewardPoints(500);
        wallet.setTotalBalance(200);

        when(walletJpa.findByUserId(1L)).thenReturn(Optional.of(wallet));
        when(idempotencyService.find("cashback123")).thenReturn(Optional.empty());
        when(transactionJpa.save(any(Transactions.class))).thenAnswer(i -> i.getArgument(0));
        when(ledgerJpa.save(any(LedgerEntry.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<Map<String, Object>> response = walletService.cashbackReedm(dto);

        assertEquals("success", response.getBody().get("status"));
        assertEquals("Cashback successful", response.getBody().get("message"));
//        assertEquals(400, wallet.getTotalBalance()); // 200+100 cashback
        assertEquals(400, wallet.getRewardPoints()); // 500-100
    }

    // ------------------- getWalletInfo -------------------
    @Test
    void testGetWalletInfo() {
        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setUserId(1L);
        wallet.setTotalBalance(500);
        wallet.setRewardPoints(50);
        wallet.setTotalRewardPoint(100);
        wallet.setWalletStaus(WalletStatus.ACTIVE);

        when(walletJpa.findByUserId(1L)).thenReturn(Optional.of(wallet));

        WalletInfo info = walletService.getWalletInfo(1L);

        assertNotNull(info);
        assertEquals(500, info.getTotalBalance());
        assertEquals(50, info.getRewardPoints());
    }

    // ------------------- blockWalletByAdmin -------------------
    @Test
    void testBlockWalletByAdmin() {
        Wallet wallet = new Wallet();
        wallet.setUserId(1L);
        wallet.setWalletStaus(WalletStatus.ACTIVE);

        when(walletJpa.findByUserId(1L)).thenReturn(Optional.of(wallet));

        ResponseEntity<Map<String, Object>> response = walletService.blockWalletByAdmin(1L);

        assertEquals("success", response.getBody().get("status"));
        assertEquals(WalletStatus.BLOCKED, wallet.getWalletStaus());
    }

    // ------------------- activeBackBlockedWallet -------------------
    @Test
    void testActiveBackBlockedWallet() {
        Wallet wallet = new Wallet();
        wallet.setUserId(1L);
        wallet.setWalletStaus(WalletStatus.BLOCKED);

        when(walletJpa.findByUserId(1L)).thenReturn(Optional.of(wallet));

        ResponseEntity<Map<String, Object>> response = walletService.activeBackBlockedWallet(1L);

        assertEquals("success", response.getBody().get("status"));
        assertEquals(WalletStatus.ACTIVE, wallet.getWalletStaus());
    }
}