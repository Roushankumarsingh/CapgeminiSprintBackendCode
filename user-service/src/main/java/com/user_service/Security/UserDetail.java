package com.user_service.Security;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.user_service.entity.User;

public class UserDetail implements UserDetails {

	private  User user ; 
	String username ;  // for the number or the email
	public UserDetail(User user ,String username) {
		this.user = user ;
		this.username = username ;
	}
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
	    return Arrays.stream(user.getRoles().split(",")) 
	                 .map(String::trim)
	                 .map(role -> new SimpleGrantedAuthority("ROLE_" + role)) // add prefix
	                 .collect(Collectors.toList());
	}

	public String getPassword() {
		return user.getPassword();
	}

	public String getUsername() {
		return username ;
	}
	
	public User getUser() {
		return user ;
	}
	
	// for not coming the error to implement the User Detail class 

	public boolean isAccountNonExpired() { 
		return true; 
	}

	public boolean isAccountNonLocked() { 
		return true;
	}


	public boolean isCredentialsNonExpired() { 
		return true; 
	}


	public boolean isEnabled() { 
		return true; 
	}
}
