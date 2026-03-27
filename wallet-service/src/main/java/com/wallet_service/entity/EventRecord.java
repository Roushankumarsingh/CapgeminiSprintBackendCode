package com.wallet_service.entity;

import jakarta.persistence.*;

@Entity
public class EventRecord {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id ; 
	Long campId ; 
	Long userId ; 
	int times ;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getCampId() {
		return campId;
	}
	public void setCampId(Long campId) {
		this.campId = campId;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public int getTimes() {
		return times;
	}
	public void setTimes(int times) {
		this.times = times;
	} 
	
}
