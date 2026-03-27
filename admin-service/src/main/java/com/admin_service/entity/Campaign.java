package com.admin_service.entity;


import java.time.LocalDate;
import java.time.LocalDateTime;

import com.admin_service.enums.RewardType;
import com.admin_service.enums.WalletTier;

import jakarta.persistence.*;

@Entity
public class Campaign {
	
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id  ; 
	
	private String name  ; 
	
	@Column(length=500)  // max description can be of this much length
	private String description ; 
	
	private LocalDateTime startDate ; 
	private LocalDateTime endDate; 
	
	@Column(updatable =  false)
	private LocalDateTime  createdAt ; 
	
	
	@Enumerated(EnumType.STRING)
	private RewardType rewardType ; // reward Type which are cashback or bonus points 
	
	int times ; 
	
	double bonus ; 
	public double getBonus() {
		return bonus; 
	}
	public void setBonus(double bonus) {
		this.bonus = bonus ; 
	}
	
	private int cashback = 0 ; 
	
	private double minAmountRule ;
	
	
	@PrePersist
	public void createdAtDate() {
		this.createdAt = LocalDateTime.now() ; 
	}
	
	public int getTimes() {
		return times ;
	}
	
	public int getCashback() {
		return cashback ;
	}
	
	public void setCashback(int cashback) {
		this.cashback = cashback ;
	}
	
	public void setTimes(int times) {
		this.times = times ;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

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

	public void setEnd(LocalDateTime endDate) {
		this.endDate = endDate;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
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
