package com.admin_service.global;

import org.springframework.stereotype.Component;

@Component
public class GlobalComponent {
	String token  ; 
	public String getToken() {
		return token ; 
	}
	public void setToken(String token) {
		this.token = token ;
	}
}
