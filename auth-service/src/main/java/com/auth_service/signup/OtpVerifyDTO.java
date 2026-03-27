package com.auth_service.signup;


public class OtpVerifyDTO {
	String email ; 
	String generatedOtp ;
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getGeneratedOtp() {
		return generatedOtp;
	}
	public void setGeneratedOtp(String generatedOtp) {
		this.generatedOtp = generatedOtp;
	}
}
