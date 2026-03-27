package com.notification_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;





@Configuration
public class RabbitConfig {
	
	public static final String QUEUE_NAME = "USER_QUEUE" ; 
	public static final String EXCHANGE = "DIRECT_EXCHANGE"  ; 
	
	public static final String routing_key = "routing_key" ; 
	
	@Bean
	public Queue queue() {
		return new Queue(QUEUE_NAME,true) ; 
	}
	
	@Bean
	public DirectExchange createExchange() {
		return new DirectExchange(EXCHANGE) ; 
	}
	
	@Bean
	public Binding binding(Queue queue , DirectExchange exchange ) {
		return BindingBuilder.bind(queue).to(exchange).with(routing_key) ; 
	}
	
	
}
