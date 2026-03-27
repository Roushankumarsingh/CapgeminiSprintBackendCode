package com.user_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;


@Entity
@Table(name="otps")
public class OtpTable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id ;
	String email ;  // we can store the email because at the time of login we will send the email and for the verification also we will send email
	String generatedOtp ;
	LocalDateTime expiryTime ;
	public OtpTable() {} 
	public OtpTable(Long id, String email, String generatedOtp, LocalDateTime expiryTime) {
		super();
		this.id = id;
		this.email = email;
		this.generatedOtp = generatedOtp;
		this.expiryTime = expiryTime;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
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
	public LocalDateTime getExpiryTime() {
		return expiryTime;
	}
	public void setExpiryTime(LocalDateTime expiryTime) {
		this.expiryTime = expiryTime;
	}
	public String toString() {
		return "OtpTable [id=" + id + ", email=" + email + ", generatedOtp=" + generatedOtp + ", expiryTime="
				+ expiryTime + "]";
	} 
}
