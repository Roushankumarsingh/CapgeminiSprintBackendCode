package com.auth_service.Service;

import org.springframework.stereotype.Service;
import com.auth_service.Controller.AuthController;
import com.auth_service.DifferentServerInterface.UserRequestInterface;
import com.auth_service.signup.LoginRequestDTO;
import com.auth_service.signup.LoginRequestPhoneDTO;
import com.auth_service.signup.OtpPhoneVerification;
import com.auth_service.signup.OtpVerifyDTO;
import com.auth_service.signup.SignupRequestDTO;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Service
public class AuthService {

	
	private final UserRequestInterface uri ; 
	
	public AuthService(UserRequestInterface uri) {
		this.uri = uri ;
	}
	
	
	@CircuitBreaker(name="signupBreaker"  , fallbackMethod="signUpCircuitBreaker" )
	public String Signup(SignupRequestDTO sign) {
		System.out.println(sign) ; 
		String response = uri.addUser(sign) ;
		return response ;
	}
	
	
	public String signUpCircuitBreaker(SignupRequestDTO sign , Throwable ex) { 
		return "Server is currently under maintenance !! Please Try again later" ; 
	}
	
	
	public SignupRequestDTO getById(Long id) {
		return uri.getUser(id) ;
	}
	
	
	@Retry(name = "LoginUserRegistry")
	@CircuitBreaker(name="LoginUser" , fallbackMethod="LoggedInCircuitBreaker" )
	public String loggedIn(LoginRequestDTO login) {
		return uri.getLoggedIn(login) ;
	}
	
	public String LoggedInCircuitBreaker(LoginRequestDTO login , Throwable ex) {
		return "Server is not able to fetch the current user credentials !! Please Try after some time." ; 
	}
	
	@Retry(name = "OtpVerifyRegistry") // three retry max it will hit 
	@CircuitBreaker(name="VerifyOtpFromUser" , fallbackMethod="verifyOtpLoggedIn" )
	public String getVerifiyOtp(OtpVerifyDTO request) {
		return uri.verifyOtp(request) ;
	}
	
	public String verifyOtpLoggedIn(OtpVerifyDTO request , Throwable t) {
		return "Server is not able to send the otp!! Please Try again later" ; 
	}
	
	public String loggedInWithPhone(LoginRequestPhoneDTO request) {
		return uri.loggedInWithPhone(request) ; 
	}
	
	public String verifyLoginWithPhone(OtpPhoneVerification request) {
		return uri.verifyForLoginWithPhone(request) ; 
	}
	
}
