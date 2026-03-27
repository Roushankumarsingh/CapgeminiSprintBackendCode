package com.wallet_service.entity;

import java.util.*;

import org.springframework.beans.factory.annotation.Value;

import com.wallet_service.enums.WalletStatus;
import com.wallet_service.enums.WalletTier;

import jakarta.persistence.*;

@Entity
@Table(name = "wallets")
public class Wallet {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id ; 
	// each user can consists of only single wallet 
	@Column(unique = true) 
	Long userId ; 
	double totalBalance ;
	@Enumerated(EnumType.STRING)
	WalletStatus walletStaus ; 
	
	double rewardPoints ;
	
	double totalRewardPoint ; 
	
	public double getTotalRewardPoint() {
		return totalRewardPoint;
	}
	public void setTotalRewardPoint(double totalRewardPoint) {
		this.totalRewardPoint = totalRewardPoint;
	}
	@Enumerated(EnumType.STRING)
	WalletTier tier  ;

	
	public double getRewardPoints() {
		return rewardPoints;
	}
	public void setRewardPoints(double rewardPoints) {
		this.rewardPoints = rewardPoints;
	}
	public WalletTier getTier() {
		return tier;
	}
	public void setTier(WalletTier tier) {
		this.tier = tier;
	}
	public WalletStatus getWalletStaus() {
		return walletStaus;
	}
	public void setWalletStaus(WalletStatus walletStaus) {
		this.walletStaus = walletStaus;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public double getTotalBalance() {
		return totalBalance;
	}
	public void setTotalBalance(double totalBalance) {
		this.totalBalance = totalBalance;
	}
}
