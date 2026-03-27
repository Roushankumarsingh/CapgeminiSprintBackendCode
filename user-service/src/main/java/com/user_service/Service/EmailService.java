package com.user_service.Service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
	private JavaMailSender mailSender ; 
	public EmailService(JavaMailSender mailSender) {
		this.mailSender = mailSender ;
	}
	
	public String sendOtpToEmail(String email , String otp) {
		SimpleMailMessage message = new SimpleMailMessage() ; 
		message.setTo(email);
		message.setSubject("Your otp for the verification");
		message.setText("Your otp is :- " + otp + "\nIt will be valid for 10 minutes");
		mailSender.send(message);
		return "Otp sent go and verify it" ;
	}
}
