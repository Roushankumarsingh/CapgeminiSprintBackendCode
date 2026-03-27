package com.notification_service.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.stereotype.Service;

import com.notification_service.Service.EmailService;
import com.notification_service.dto.MailSenderDTO;
import com.notification_service.dto.NotificationDTO;

@Service
public class NotificationConsumer {

    
    private final EmailService es ; 

    public NotificationConsumer(EmailService es){
    	this.es = es ;
    }
	
	@RabbitListener(queues = "USER_QUEUE")
	public void receiveMessage(NotificationDTO dto) {
		System.out.println(dto.getBody());
		System.out.println(dto.getSubject());
		es.sendMail(dto);
	}
}
