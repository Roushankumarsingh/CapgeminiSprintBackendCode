package com.user_service.Controller;

import com.user_service.DTO.EmailVerifyDTO;
import java.util.*;
import com.user_service.DTO.OtpPhoneVerification;
import com.user_service.DTO.OtpSendPhoneDTO;
import com.user_service.DTO.OtpVerifyDTO;
import com.user_service.Service.OtpPhoneService;
import com.user_service.Service.OtpService;
import com.user_service.UserRepo.OtpRepo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class OptController {
	private final OtpService otpService ;
	private final OtpPhoneService phoneService ; 
	public OptController(OtpService otpService  , OtpPhoneService phoneService  ) {
		this.otpService = otpService ;
		this.phoneService = phoneService ;
	}
	
	@PostMapping("/login/email/verify-otp")
	public ResponseEntity<Map<String,Object>> verifyOtp(@RequestBody OtpVerifyDTO request) {
		return otpService.verifyOtp(request)  ; 
	}
	
	
//	@PostMapping("/email/verify")
//	public String verifyEmailId(EmailVerifyDTO email) {
//		return otpService.sendOtpForVerifyEmail(email) ; 
//	}
	
	@PostMapping("/email/status/verify-otp")
	public ResponseEntity<Map<String,Object>> EmailIdStatusVerification(@RequestBody  OtpVerifyDTO request ) {
		return otpService.EmailVerificationStatus(request) ;
	}
	
	
	@PostMapping("/login/phone/verify-login")
	public ResponseEntity<Map<String,Object>> verifyForLoginWithPhone(@RequestBody OtpPhoneVerification request) {
		return phoneService.verifyOtpFromPhone(request)  ; 
	}
	
	@PostMapping("/send/otp/verify/phone")
	public ResponseEntity<Map<String,Object>> sendOtpToVerifyPhone(@RequestBody OtpSendPhoneDTO request) {
		return phoneService.sendOtpToPhone(request) ; 
	}
	
	
	@PostMapping("/phone/status/verify-otp")
	public ResponseEntity<Map<String,Object>> verifyOtpSentForPhoneVerification(@RequestBody OtpPhoneVerification request) {
		return phoneService.verifyPhoneWithOtpSetStatus(request) ;
	}
}
