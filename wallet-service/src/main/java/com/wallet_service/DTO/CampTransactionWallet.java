package com.wallet_service.DTO;

import java.time.LocalDateTime;

import com.wallet_service.enums.RewardType;
import com.wallet_service.enums.WalletTier;


public class CampTransactionWallet {
	String email ; 
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	Long fromUser ; 
	Long toUser ; 
	double amount ; 
	String key  ;
	public Long getFromUser() {
		return fromUser;
	}
	public void setFromUser(Long fromUser) {
		this.fromUser = fromUser;
	}
	public Long getToUser() {
		return toUser;
	}
	public void setToUser(Long toUser) {
		this.toUser = toUser;
	}
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	} 
	
	String name ; 
	LocalDateTime endDate;
	private WalletTier allowed; 
	private RewardType rewardType ;
	private double minAmountRule  ;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public LocalDateTime getEndDate() {
		return endDate;
	}
	public void setEndDate(LocalDateTime endDate) {
		this.endDate = endDate;
	}
	public WalletTier getAllowed() {
		return allowed;
	}
	public void setAllowed(WalletTier allowed) {
		this.allowed = allowed;
	}
	public RewardType getRewardType() {
		return rewardType;
	}
	public void setRewardType(RewardType rewardType) {
		this.rewardType = rewardType;
	}
	public double getMinAmountRule() {
		return minAmountRule;
	}
	public void setMinAmountRule(double minAmountRule) {
		this.minAmountRule = minAmountRule;
	} 
}