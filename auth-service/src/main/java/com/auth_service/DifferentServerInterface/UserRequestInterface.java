package com.auth_service.DifferentServerInterface;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.auth_service.signup.LoginRequestDTO;
import com.auth_service.signup.LoginRequestPhoneDTO;
import com.auth_service.signup.OtpPhoneVerification;
import com.auth_service.signup.OtpVerifyDTO;
import com.auth_service.signup.SignupRequestDTO;


@FeignClient(name = "USER-SERVICE")
public interface UserRequestInterface {
	
	@PostMapping("user/create")
	public String addUser(@RequestBody  SignupRequestDTO user) ; 
	
	@GetMapping("user/admin/get/{id}")
	public SignupRequestDTO getUser(@PathVariable Long id) ;
	
	@PostMapping("user/login/email")
	public String getLoggedIn(@RequestBody LoginRequestDTO request) ; 
	
	@PostMapping("user/login/email/verify-otp")
	public String verifyOtp(@RequestBody OtpVerifyDTO request)  ;
	
	
	@PostMapping("user/login/phone")
	public String loggedInWithPhone(@RequestBody LoginRequestPhoneDTO request) ; 
	
	@PostMapping("user/login/phone/verify-login")
	public String verifyForLoginWithPhone(@RequestBody OtpPhoneVerification request) ; 
	
}
