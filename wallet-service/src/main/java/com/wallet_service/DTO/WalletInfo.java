package com.wallet_service.DTO;


import java.io.Serializable;

import com.wallet_service.enums.WalletStatus;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public class WalletInfo implements Serializable {
	Long id ; 
	double totalBalance ;
	@Enumerated(EnumType.STRING)
	WalletStatus walletStaus ; 
	
	double rewardPoints ;
	
	double totalRewardPoint ;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public double getTotalBalance() {
		return totalBalance;
	}

	public void setTotalBalance(double totalBalance) {
		this.totalBalance = totalBalance;
	}

	public WalletStatus getWalletStaus() {
		return walletStaus;
	}

	public void setWalletStaus(WalletStatus walletStaus) {
		this.walletStaus = walletStaus;
	}

	public double getRewardPoints() {
		return rewardPoints;
	}

	public void setRewardPoints(double rewardPoints) {
		this.rewardPoints = rewardPoints;
	}

	public double getTotalRewardPoint() {
		return totalRewardPoint;
	}

	public void setTotalRewardPoint(double totalRewardPoint) {
		this.totalRewardPoint = totalRewardPoint;
	} 
}
