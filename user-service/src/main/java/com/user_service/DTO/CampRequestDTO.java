package com.user_service.DTO;

import java.time.LocalDateTime;

import com.user_service.enums.RewardType;
import com.user_service.enums.WalletTier;


public class CampRequestDTO {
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
