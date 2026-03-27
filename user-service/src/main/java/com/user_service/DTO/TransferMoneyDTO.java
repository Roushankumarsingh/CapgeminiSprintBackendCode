package com.user_service.DTO;

public class TransferMoneyDTO {
	String email ; 
	Long fromUser ; 
	Long toUser ; 
	double amount ; 
	String key  ;
	public String getEmail() {
		return email ; 
	}
	public void setEmail(String email) {
		this.email = email ; 
	}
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
}
