package com.wallet_service.entity;

import java.time.LocalDateTime;
import java.util.*;
import jakarta.persistence.*;

@Entity
public class Idempotency {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id ; 
	
	@Column(unique = true , nullable = false) 
	String key ; 
	
	String response ; 
	
	
	LocalDateTime createdAt ;
	
	public String getResponse() {
		return response ;
	}
	
	public void setResponse(String response) {
		this.response = response ;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	} 
	
	
}
