package com.admin_service.DTO;

import java.io.Serializable;

public class UserDTO implements Serializable {
	Long id ; 
	String name ; 
	String email ; 
	private String roles ;
	String phone ; 
	String kycStatus ;
	String fileUrl ;
	String address ;
	public void setRoles(String roles) {
		this.roles = roles ; 
	}
	public String getRoles() {
		return roles ;
	}
	public String getFileUrl() {
		return fileUrl ; 
	}
	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl ;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getKycStatus() {
		return kycStatus;
	}
	public void setKycStatus(String kycStatus) {
		this.kycStatus = kycStatus;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
}
