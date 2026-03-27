package com.wallet_service.Service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.wallet_service.DTO.NotificationDTO;



@Service
public class NotificationService {
	
	private final RabbitTemplate rabbitTemplate ; 
	
	public NotificationService(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate ;
	}
	
	public void sendNotification(NotificationDTO dto) {
		rabbitTemplate.convertAndSend(
				"DIRECT_EXCHANGE" ,
				"routing_key" , 
				dto
				);
		
		System.out.println("Message Sent")  ; 
	}
}