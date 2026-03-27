package com.auth_service.Controller;

import org.springframework.web.bind.annotation.*;

import com.auth_service.Service.AuthService;
import com.auth_service.signup.LoginRequestDTO;
import com.auth_service.signup.LoginRequestPhoneDTO;
import com.auth_service.signup.OtpPhoneVerification;
import com.auth_service.signup.OtpVerifyDTO;
import com.auth_service.signup.SignupRequestDTO;

@RestController
public class AuthController {
	
	private final AuthService as ; 
	public AuthController(AuthService as) {
		this.as = as ;
	}
	
	@PostMapping("/signup/email")
	public String signup(@RequestBody SignupRequestDTO request) {
		return  as.Signup(request) ;
	}
	
	
	@PostMapping("/login/email")
	public String login(@RequestBody LoginRequestDTO request) {
		return as.loggedIn(request) ; 
	}
	
	@GetMapping("/get/{id}")
	public SignupRequestDTO getById(@PathVariable Long id) {
		return as.getById(id) ;
	}
	
	@PostMapping("/verify-otp")
	public String verifyOtp(@RequestBody OtpVerifyDTO request) {
		return as.getVerifiyOtp(request)  ;
	}
	
	@PostMapping("/login/phone")
	public String loggedInWithPhone(@RequestBody LoginRequestPhoneDTO request) {
		return as.loggedInWithPhone(request) ; 
	}
	
	
	@PostMapping("/phone/verify/login")
	public String verifyForLoginWithPhone(@RequestBody OtpPhoneVerification request) {
		System.out.println(request.getOptEntered());
		System.out.println(request.getPhone());
		return as.verifyLoginWithPhone(request) ; 
	}
	
	
	
}
