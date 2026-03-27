package com.wallet_service.entity;

import java.time.LocalDateTime;

import com.wallet_service.enums.LedgerType;

import jakarta.persistence.*;

@Entity
@Table(name = "ledger")
public class LedgerEntry {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id ; 
	
	
	Long walletId ; 
	
	Long transactionId ; 
	double amount ; 
	
	@Enumerated(EnumType.STRING)
	LedgerType type ;
	LocalDateTime createdAt ;

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getWalletId() {
		return walletId;
	}

	public void setWalletId(Long walletId) {
		this.walletId = walletId;
	}

	public Long getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(Long transactionId) {
		this.transactionId = transactionId;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	public LedgerType getType() {
		return type;
	}

	public void setType(LedgerType type) {
		this.type = type;
	}
	
}
