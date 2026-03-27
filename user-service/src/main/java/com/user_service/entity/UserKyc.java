package com.user_service.entity;

import com.user_service.enums.FileType;
import com.user_service.enums.kycStatus;

import jakarta.persistence.*;

@Entity
public class UserKyc {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id ; 
	Long userId ; 
	
	@Enumerated(EnumType.STRING)
	FileType upload ; 
	
	String fileNumber ; // for the file type 
	
	private String fileUrl ;
	
	private String reason ;
	
	
	@Enumerated(EnumType.STRING)
	private  kycStatus status  ; 

	public String getFileNumber() {
		return fileNumber;
	}

	public void setFileNumber(String fileNumber) {
		this.fileNumber = fileNumber;
	}

	public kycStatus getStatus() {
		return status;
	}

	public void setStatus(kycStatus status) {
		this.status = status;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public FileType getUpload() {
		return upload;
	}

	public void setUpload(FileType upload) {
		this.upload = upload;
	}

	public String getFileUrl() {
		return fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	} 
}
