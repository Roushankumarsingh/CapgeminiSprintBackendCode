package com.wallet_service.DTO;

public class EventMoneyDTO {
	Long id ;
	public Long getId() {
		return id ; 
	}
	public void setId(Long id) {
		this.id = id ;
	}
	String email ; 
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	String fromUser ; 
	String toUser ; 
	double amount ; 
	String key  ;
	public String getFromUser() {
		return fromUser;
	}
	public void setFromUser(String fromUser) {
		this.fromUser = fromUser;
	}
	public String getToUser() {
		return toUser;
	}
	public void setToUser(String toUser) {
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
