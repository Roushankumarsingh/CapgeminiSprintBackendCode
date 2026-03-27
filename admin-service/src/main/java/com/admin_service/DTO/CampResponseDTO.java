package com.admin_service.DTO;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.admin_service.enums.RewardType;
import com.admin_service.enums.WalletTier;

public class CampResponseDTO implements Serializable {
	Long id ; 
	String name ; 
	LocalDateTime endDate;
	private RewardType rewardType ;
	int times ;
	
	int cashback ; 
	double bonus ; 
	public Long getId() {
		return id ; 
	}
	public void setId(Long id) {
		this.id = id ; 
	}
	public double getBonus() {
		return bonus  ; 
	}
	
	public void setBonus(double bonus) {
		this.bonus = bonus ; 
	}
	
	private double minAmountRule  ;
	public int getCashback() {
		return cashback ; 
	}
	
	public void setCashback(int cashback) {
		this.cashback = cashback ;
	}
	
	public int getTimes() {
		return times ; 
	}
	public void setTimes(int times) {
		this.times = times ;
	}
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
