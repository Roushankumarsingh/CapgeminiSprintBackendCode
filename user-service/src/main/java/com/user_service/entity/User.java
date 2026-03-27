package com.user_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;
import java.time.*;

import com.user_service.enums.kycStatus;


@Entity
@Table(name="userservice")
public class User implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id ; 
	
	@Column(nullable = false)
	String name ; 
	// can't be null or cannot be null
	@Column(unique = true , nullable = false)
	String email ; 
	
	@Column(nullable = false) // should not be empty
	String password  ;
	
	@Pattern(regexp  = "^[6-9][0-9]{9}$")
	@Column(unique = true) // each one carry one phone number 
	String phone ; 
	
	
	private String roles ; // admin , user
	
	
	@Enumerated(EnumType.STRING)
	private kycStatus status ; 
	
	private String profilePhoto ;  // profile photo url link 
	
	private String address ;
	
	@Column(updatable = false)  // cannot be created once created 
	LocalDate createdAt ;
	
	@PrePersist
	public void initialiseDate() {
		this.createdAt = LocalDate.now() ;
	}
	
	
	public LocalDate getCreatedAt() {
		return createdAt ; 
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

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getRoles() {
		return roles;
	}

	public void setRoles(String roles) {
		this.roles = roles;
	}

	public kycStatus getStatus() {
		return status;
	}

	public void setStatus(kycStatus status) {
		this.status = status;
	}

	public String getProfilePhoto() {
		return profilePhoto;
	}

	public void setProfilePhoto(String profilePhoto) {
		this.profilePhoto = profilePhoto;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	@Override
	public String toString() {
		return "User [id=" + id + ", name=" + name + ", email=" + email + ", password=" + password + ", phone=" + phone
				+ ", roles=" + roles + ", status=" + status + ", profilePhoto=" + profilePhoto + ", address=" + address
				+ ", createdAt=" + createdAt + "]";
	} 
	
}
