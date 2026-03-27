package com.wallet_service.config;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {
	
	@Bean
	public Jackson2JsonMessageConverter jacksonMessage() {
		return new Jackson2JsonMessageConverter() ; 
	}
	
	
}