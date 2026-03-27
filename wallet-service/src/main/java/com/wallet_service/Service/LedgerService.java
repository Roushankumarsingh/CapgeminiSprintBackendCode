package com.wallet_service.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.wallet_service.JPA.LedgerJpa;
import com.wallet_service.JPA.TransactionJpa;
import com.wallet_service.enums.LedgerType;
import com.wallet_service.enums.TransactionLimit;
import com.wallet_service.enums.TransactionType;

@Service
public class LedgerService {
	private final LedgerJpa ljpa ;
	
	private final TransactionJpa tjpa ; 
	
	
	public LedgerService(LedgerJpa ljpa , TransactionJpa tjpa ) {
		this.ljpa = ljpa ;
		this.tjpa = tjpa ;
	}
	
	
	public boolean countAndSumTotalTransaction(Long walletId,double amount) {
		LocalDateTime start = LocalDate.now().atStartOfDay() ; 
		LocalDateTime end = LocalDate.now().atTime(23,59,59);
		long totalTransaction = ljpa.countTodayTotalTransaction(walletId, start, end , LedgerType.DEBIT) ; 
		if(totalTransaction > TransactionLimit.MAX_TRANSACTION.getValue()) {
			return false ;
		}
		double totalCost = ljpa.sumTodayTotalAmount(walletId , start,end,LedgerType.DEBIT) ;
		return totalCost + amount > TransactionLimit.DAILY_TRANSACTION.getValue() ? false : true ;
	}
	
	public boolean checkFirstTopUpForPoints(Long fromUser) {
		long totalCount = tjpa.countTotalTopUpFromAccount(fromUser,TransactionType.TOPUP) ; 
		return totalCount == 0 ; // if it is 0 then it is known as 0 
	}
	
}
