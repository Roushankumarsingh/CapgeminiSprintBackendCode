package com.wallet_service.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wallet_service.DTO.CampResponseDTO;
import com.wallet_service.DTO.CampTransactionWallet;
import com.wallet_service.DTO.EventMoneyDTO;
import com.wallet_service.DTO.NotificationDTO;
import com.wallet_service.DTO.TransferMoneyDTO;
import com.wallet_service.JPA.EventRecordJpa;
import com.wallet_service.JPA.LedgerJpa;
import com.wallet_service.JPA.TransactionJpa;
import com.wallet_service.JPA.WalletJpa;
import com.wallet_service.UserRequsetInterface.AdminRequestInterface;
import com.wallet_service.UserRequsetInterface.UserRequestInterface;
import com.wallet_service.config.RabbitConfig;
import com.wallet_service.entity.EventRecord;
import com.wallet_service.entity.Idempotency;
import com.wallet_service.entity.LedgerEntry;
import com.wallet_service.entity.Transactions;
import com.wallet_service.entity.Wallet;
import com.wallet_service.enums.LedgerType;
import com.wallet_service.enums.RewardType;
import com.wallet_service.enums.TransactionType;
import com.wallet_service.enums.WalletStatus;
import java.util.*;
import com.wallet_service.enums.WalletTier;

@Service
public class WalletServiceCampaign {

    private final RabbitConfig rabbitConfig;
	
	private final LedgerJpa ljpa  ;
	private final TransactionJpa tjpa;
	private final WalletJpa wjpa;
	private final LedgerService ls;
	private final TransactionService ts ;
	private final NotificationService ns ; 
	private final AdminRequestInterface ari ; 
	
	private final UserRequestInterface uri ;
	private final EventRecordJpa ejpa ; 
	
	private final IdempotencyService is ; 
	
	public WalletServiceCampaign(LedgerJpa ljpa , TransactionJpa tjpa , WalletJpa wjpa  , LedgerService ls , TransactionService ts , IdempotencyService is , NotificationService ns ,
			AdminRequestInterface ari , EventRecordJpa ejpa, RabbitConfig rabbitConfig , UserRequestInterface uri) {
		this.ljpa = ljpa ; 
		this.ari = ari ; 
		this.ejpa = ejpa ; 
		this.ns = ns ;
		this.tjpa = tjpa ;
		this.uri = uri;
		this.wjpa = wjpa ;
		this.ls = ls ;
		this.ts = ts ;
		this.is = is ;
		this.rabbitConfig = rabbitConfig;
	}
	
	public CampResponseDTO getCampaignDetail(Long id) {
		return ari.getResponseCampaign(id) ; 
	}
	
	private Map<String, Object> jsonResponse(String status, String message, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }
	
	
	@Transactional
	public ResponseEntity<Map<String,Object>> utilizeEvent(EventMoneyDTO dto) {
		Long id = dto.getId() ; 
		CampResponseDTO camp = getCampaignDetail(id) ;
		
		// first of all validate the event captured means whether the date is expired or not 
		
		if(camp.getEndDate().isBefore(LocalDateTime.now()) ) {
			return ResponseEntity.badRequest().body(jsonResponse("error" , "Date expired " , null)) ; 
		}
		
		Long fromUser = uri.getIdByPhoneNumber(dto.getFromUser() ); 
		Long toUser = uri.getIdByPhoneNumber( dto.getToUser()) ; 
		
		int times = camp.getTimes() ; 
		
		Optional<EventRecord> event = ejpa.findByUserIdAndCampId(fromUser ,id) ; 
		if(event.isPresent()) 
		{
			if(event.get().getTimes() == times ) {
				return ResponseEntity.badRequest().body(jsonResponse("error" , "Cannnot use this event " , null)) ; 
			}
		}
		
		String email = dto.getEmail() ; 
		
		
		double amount = dto.getAmount() ;  // the amoutn which is being to be transfered
		
		if(amount < camp.getMinAmountRule()) {
			return ResponseEntity.badRequest().body(jsonResponse("error" , "Spend atLeast Minimum amount " , null)) ; 
		}
		
		
		if(camp.getRewardType() == RewardType.BONUS) {
			// bonus means 

			String key = dto.getKey() ;
			
			
			
			// key is used because if the user clicks twice then only single transaction is performed 
			
			Optional<Idempotency>  existing = is.find(key) ; 
			if(existing.isPresent()) {
				 return ResponseEntity.ok(jsonResponse("message" , existing.get().getResponse() ,null));  // return the response 
			}
			
			Idempotency idm = new Idempotency() ; // have created the new idempotency 
			idm.setCreatedAt(LocalDateTime.now());
			idm.setKey(key);
			is.save(idm) ; 
			
			 if (fromUser.equals(toUser)) {
				 idm.setResponse("Cannot transfer to self");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("error" , "Can't send money to yourself " , null)) ; 
			 }
			
			// sender wallet record 
			Optional<Wallet> option1 = wjpa.findByUserId(fromUser) ;
			if(option1.isEmpty()) {
				 idm.setResponse("Sender not found");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("error" , "sender not found " , null)) ;
			}
			Wallet sender = option1.get() ; 
			if(sender.getWalletStaus() == WalletStatus.BLOCKED) {
				 idm.setResponse("Sender blocked");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("error" , "Sender is blocked by the admin " , null)) ;
			}
			
			Optional<Wallet> option2 = wjpa.findByUserId(toUser) ; 
			if(option2.isEmpty()) {
				 idm.setResponse("Receiver not found");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("error" , "Receiver not found " , null)) ;
			}
			
			Wallet receiver = option2.get() ; 
			if(receiver.getWalletStaus() == WalletStatus.BLOCKED) {
				 idm.setResponse("Receiver is blocked");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("error" , "Receiver blocked " , null)) ;
			}
			
			// now for the sender  we have to check for the balance
			
			// first of all check for both the account that they have not exceeded the 10 transactions per day and the total 
			// transaction cost should be less than 25000 top up should be 25000 and the number of transaction should be less than 10 everyday
			
			// check for the ledger entry how many transactions and total cost are there 
			
			// send the ledger entry id and check for it 
			// check for the sender transfer limit because sender have to send 
			
			boolean checkSender = ls.countAndSumTotalTransaction(fromUser, amount) ; 
			if(!checkSender) {
				// if it has exceed in any terms simply reject it 
				 idm.setResponse("Transfer limit exceed");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("error" , "Can't send money to yourself " , null)) ; 
			}
			
			if(sender.getTotalBalance() < amount) {
				 idm.setResponse("Insufficient balance");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("error" , "Insufficient balance" , null)) ;
			}
			
			Transactions trans = new Transactions() ; 
			trans.setType(TransactionType.TRANSFER);
			trans.setAmount(amount);
			trans.setCreatedAt(LocalDateTime.now());
			trans.setFromUserId(fromUser);
			trans.setToUserId(toUser);
			trans = tjpa.save(trans) ;  // to get the id 
			
			// update the sender and receiver money 
			double beforeBalance = sender.getTotalBalance() ; 
			sender.setTotalBalance(beforeBalance - amount);
			
			// money is deducted from the sender now update the ledgerEntry
			
			LedgerEntry debited = new LedgerEntry() ; 
			debited.setAmount(amount);
			debited.setCreatedAt(LocalDateTime.now());
			debited.setTransactionId(trans.getId());
			debited.setType(LedgerType.DEBIT); // amount is debited from the account 
			debited.setWalletId(sender.getId());
			
			ljpa.save(debited) ; 
			
			
			
			
			double beforeBalanceForReceiver = receiver.getTotalBalance() ; 
			receiver.setTotalBalance(beforeBalanceForReceiver + amount); 
			
			// now create the same ledger for the receiver
			
			LedgerEntry credited = new LedgerEntry() ; 
			credited.setAmount(amount);
			credited.setCreatedAt(LocalDateTime.now());
			credited.setTransactionId(trans.getId());
			credited.setType(LedgerType.CREDIT);
			credited.setWalletId(receiver.getId());
			ljpa.save(credited) ;
			
			
			// after everything is done now update the bonus point after wards 
			
			// basically this is the transaction so 1 point will be credited per 100 amount
			
			double totalPoints = amount / 100.0 ; 
			totalPoints *= Math.max(1.0,camp.getBonus()) ;  // by how much we have to   // always greater than that                             
			
			double senderPoints = sender.getTotalRewardPoint(); 
			sender.setTotalRewardPoint(totalPoints + senderPoints);
			
			double rewardPoints = senderPoints + totalPoints ;  // for checking 
			// points for updating the total points 
			
			// now update the remaining point 
			
			double remainingPoints = sender.getRewardPoints() + totalPoints ; 
			sender.setRewardPoints(remainingPoints);
			
			if(rewardPoints >= 1000 && rewardPoints <= 4999 ) {
				// it lies between the gold range 
				sender.setTier(WalletTier.GOLD);
			}
			else if(rewardPoints >= 5000) {
				sender.setTier(WalletTier.PLATINUM);
			}
			else {
				// silver tier is there
				sender.setTier(WalletTier.SILVER);
			}
			
			
			// save both sender and receiver 
			wjpa.save(sender) ; 
			wjpa.save(receiver) ; 
			
			 idm.setResponse("Transfer Successful");
			 is.save(idm) ; 
			  // once it is set send the email
			 
			 NotificationDTO dtos = new NotificationDTO() ; 
			 dtos.setEmail(email);
			 dtos.setSubject("Payment !!");
			 dtos.setBody("Payment successful for the amount " + amount + " is successful to the  " + toUser );
			 ns.sendNotification(dtos) ;
			
//			return "Transfer successful" ;  // for the transfer 
		}
		else {

			String key = dto.getKey() ;
			
			
			
			// key is used because if the user clicks twice then only single transaction is performed 
			
			Optional<Idempotency>  existing = is.find(key) ; 
			if(existing.isPresent()) {
				return ResponseEntity.ok(jsonResponse("message" , existing.get().getResponse() ,null));  // return the response   // return the response 
			}
			
			Idempotency idm = new Idempotency() ; // have created the new idempotency 
			idm.setCreatedAt(LocalDateTime.now());
			idm.setKey(key);
			is.save(idm) ; 
			
			 if (fromUser.equals(toUser)) {
				 idm.setResponse("Cannot transfer to self");
				 is.save(idm) ;
				 return ResponseEntity.ok(jsonResponse("message" , "Can't send to yourself" ,null));  // return the response 
			 }
			
			// sender wallet record 
			Optional<Wallet> option1 = wjpa.findByUserId(fromUser) ;
			if(option1.isEmpty()) {
				 idm.setResponse("Sender not found");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("message" ,"Sender not found" ,null));  // return the response 
			}
			Wallet sender = option1.get() ; 
			if(sender.getWalletStaus() == WalletStatus.BLOCKED) {
				 idm.setResponse("Sender blocked");
				 is.save(idm) ;

				 return ResponseEntity.badRequest().body(jsonResponse("message" ,"Sender not found" ,null));
			}
			
			Optional<Wallet> option2 = wjpa.findByUserId(toUser) ; 
			if(option2.isEmpty()) {
				 idm.setResponse("Receiver not found");
				 is.save(idm) ;

				 return ResponseEntity.badRequest().body(jsonResponse("message" ,"Receiver not found" ,null));
			}
			
			Wallet receiver = option2.get() ; 
			if(receiver.getWalletStaus() == WalletStatus.BLOCKED) {
				 idm.setResponse("Receiver is blocked");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("message" ,"Receiver blocked not found" ,null));
			}
			
			// now for the sender  we have to check for the balance
			
			// first of all check for both the account that they have not exceeded the 10 transactions per day and the total 
			// transaction cost should be less than 25000 top up should be 25000 and the number of transaction should be less than 10 everyday
			
			// check for the ledger entry how many transactions and total cost are there 
			
			// send the ledger entry id and check for it 
			// check for the sender transfer limit because sender have to send 
			
			boolean checkSender = ls.countAndSumTotalTransaction(fromUser, amount) ; 
			if(!checkSender) {
				// if it has exceed in any terms simply reject it 
				 idm.setResponse("Transfer limit exceed");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("message" ,"Transaction limit" ,null));
			}
			
			if(sender.getTotalBalance() < amount) {
				 idm.setResponse("Insufficient balance");
				 is.save(idm) ;
				 return ResponseEntity.badRequest().body(jsonResponse("message" ,"Insufficient balance" ,null));
			}
			
			Transactions trans = new Transactions() ; 
			trans.setType(TransactionType.TRANSFER);
			trans.setAmount(amount);
			trans.setCreatedAt(LocalDateTime.now());
			trans.setFromUserId(fromUser);
			trans.setToUserId(toUser);
			trans = tjpa.save(trans) ;  // to get the id 
			
			// update the sender and receiver money 
			double totalCashback = (amount * camp.getCashback() ) / 100 ; 
			double beforeBalance = sender.getTotalBalance() ; 
			sender.setTotalBalance(beforeBalance - amount + totalCashback);
			
			// money is deducted from the sender now update the ledgerEntry
			
			LedgerEntry debited = new LedgerEntry() ; 
			debited.setAmount(amount);
			debited.setCreatedAt(LocalDateTime.now());
			debited.setTransactionId(trans.getId());
			debited.setType(LedgerType.DEBIT); // amount is debited from the account 
			debited.setWalletId(sender.getId());
			
			ljpa.save(debited) ; 
			
			
			
			
			double beforeBalanceForReceiver = receiver.getTotalBalance() ; 
			receiver.setTotalBalance(beforeBalanceForReceiver + amount); 
			
			// now create the same ledger for the receiver
			
			LedgerEntry credited = new LedgerEntry() ; 
			credited.setAmount(amount);
			credited.setCreatedAt(LocalDateTime.now());
			credited.setTransactionId(trans.getId());
			credited.setType(LedgerType.CREDIT);
			credited.setWalletId(receiver.getId());
			ljpa.save(credited) ;
			
			// no need to update the reward point as cashback should be provided 
			
			
			
			
			// after everything is done now update the bonus point after wards 
			
			// basically this is the transaction so 1 point will be credited per 100 amount
			
//			double totalPoints = amount / 100.0 ; 
//			
//			double senderPoints = sender.getTotalRewardPoint(); 
//			sender.setTotalRewardPoint(totalPoints + senderPoints);
//			
//			double rewardPoints = senderPoints + totalPoints ;  // for checking 
//			// points for updating the total points 
//			
//			// now update the remaining point 
//			
//			double remainingPoints = sender.getRewardPoints() + totalPoints ; 
//			sender.setRewardPoints(remainingPoints);
			
//			if(rewardPoints >= 1000 && rewardPoints <= 4999 ) {
//				// it lies between the gold range 
//				sender.setTier(WalletTier.GOLD);
//			}
//			else if(rewardPoints >= 5000) {
//				sender.setTier(WalletTier.PLATINUM);
//			}
//			else {
//				// silver tier is there
//				sender.setTier(WalletTier.SILVER);
//			}
			
			
			// save both sender and receiver 
			wjpa.save(sender) ; 
			wjpa.save(receiver) ; 
			
			 idm.setResponse("Transfer Successful");
			 is.save(idm) ; 
			  // once it is set send the email
			 
			 NotificationDTO dtos = new NotificationDTO() ; 
			 dtos.setEmail(email);
			 dtos.setSubject("Payment !!");
			 dtos.setBody("Payment successful for the amount " + amount + " is successful to the  " + toUser );
			 ns.sendNotification(dtos) ;
			
//			return "Transfer successful" ;
		}
		
		// once the transaction is complete simply increase the event times or create an event
		
		if(event.isPresent()) {
			int totalTimes = event.get().getTimes() ; 
			event.get().setTimes(totalTimes + 1);
			ejpa.save(event.get()) ;
			return ResponseEntity.ok(jsonResponse("message" , "Congrats you have earned it " , null)) ; 
		}
		else {
			EventRecord events = new EventRecord() ; 
			events.setUserId(fromUser);
			events.setCampId(id); 
			events.setTimes(1); // its their first time 
			ejpa.save(events) ;
			return ResponseEntity.ok(jsonResponse("message" , "Congrats you have enjoyed the events" , null)) ;
		}
		
	}
	
	
}
