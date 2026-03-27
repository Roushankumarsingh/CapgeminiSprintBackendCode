package com.wallet_service.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.wallet_service.JPA.TransactionJpa;
import com.wallet_service.enums.TransactionLimit;
import com.wallet_service.enums.TransactionType;

@Service
public class TransactionService {
	private final TransactionJpa tjpa ; 
	public TransactionService(TransactionJpa tjpa) {
		this.tjpa = tjpa ; 
	}
	
	public boolean checkDailyTopUpLimit(Long fromUser , double amount) {
		LocalDateTime start = LocalDate.now().atStartOfDay()  ; 
		LocalDateTime end = LocalDate.now().atTime(23, 59, 59) ; 
		double total = tjpa.totalTopUpAmount(fromUser, start, end , TransactionType.TOPUP) ; 
		if(total + amount > TransactionLimit.DAILY_TOPUP.getValue() ) {
			return false ;
		}
		return true ; 
	}
	
}
