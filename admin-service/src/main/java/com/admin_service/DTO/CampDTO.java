package com.admin_service.DTO;

import java.time.LocalDateTime;

import com.admin_service.enums.RewardType;
import com.admin_service.enums.WalletTier;

public class CampDTO {
	String name ; 
	String description ; 
	LocalDateTime startDate  ; 
	LocalDateTime endDate ; 
	double minAmount ; 
	int times ;
	int cashback ; 
	
	double bonus ; 
	
	public void setBonus(double bonus ) {
		this.bonus = bonus ;
	}
	public double getBonus() {
		return bonus ;
	}
	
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
	
	RewardType reward ;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDateTime getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDateTime startDate) {
		this.startDate = startDate;
	}

	public LocalDateTime getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDateTime endDate) {
		this.endDate = endDate;
	}

	public double getMinAmount() {
		return minAmount;
	}

	public void setMinAmount(double minAmount) {
		this.minAmount = minAmount;
	}

	public RewardType getReward() {
		return reward;
	}

	public void setReward(RewardType reward) {
		this.reward = reward;
	}
}
