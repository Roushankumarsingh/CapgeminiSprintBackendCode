package com.notification_service;

import java.util.Map;
import java.util.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.notification_service.Service.EmailService;
import com.notification_service.dto.MailSenderDTO;
import com.notification_service.dto.NotificationDTO;

@RestController
public class EmailController {
	
	private final EmailService es ;
	public EmailController(EmailService es) {
		this.es = es ; 
	}
	
	public Map<String, Object> jsonResponse(String status, String message, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }
	
	@PostMapping("/send-mail")
	public ResponseEntity<Map<String,Object>>  sendMail(@RequestBody NotificationDTO dto ) {
		es.sendMail(dto) ;
		return ResponseEntity.ok(jsonResponse("message" , "sent" , null)) ; 
	}
	
}
