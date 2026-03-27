package com.wallet_service.enums;

public enum TransactionLimit {
	DAILY_TRANSACTION(25000) , 
	DAILY_TOPUP(50000)  , 
	MAX_TRANSACTION(10) ; 
	
	double value ; 
	TransactionLimit(double value) {
		this.value = value ;
	}
	public double getValue() {
		return value ;
	}
}
