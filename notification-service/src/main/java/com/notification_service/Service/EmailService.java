package com.notification_service.Service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.notification_service.dto.MailSenderDTO;
import com.notification_service.dto.NotificationDTO;

@Service
public class EmailService {
	
	
	private JavaMailSender javaMailSender ;
	public EmailService(JavaMailSender javaMailSender) {
		this.javaMailSender = javaMailSender ;
	}
	
	public void sendMail(NotificationDTO dto) {
		String toEmail = dto.getEmail()  ; 
		String subject = dto.getSubject() ; 
		String body = dto.getBody() ; 
		SimpleMailMessage message = new SimpleMailMessage() ; 
//		message.setFrom("Payment - digital - app");
		message.setTo(toEmail) ;
		message.setSubject(subject);
		message.setText(body);
		javaMailSender.send(message);
	}
}
