package com.user_service.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.twilio.Twilio;

import jakarta.annotation.PostConstruct;

@Configuration
public class TwilioConfig {
	
	@Value("${twilio.account.sid}")
	private String accountSId ; 
	
	@Value("${twilio.account.authToken}")
	private String authToken ; 
	
	@PostConstruct
	public void initialiseTwilio() {
		Twilio.init(accountSId, authToken);
		System.out.println("Twilio is initialised");
	}
	
}
