package com.user_service.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import com.user_service.Service.UserService;
import com.user_service.UserRepo.UserJpa;
import com.user_service.entity.User;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class MyUserDetails implements UserDetailsService {

	
	private final UserJpa ujpa ;  
	public MyUserDetails(UserJpa ujpa)
	{
		this.ujpa = ujpa ;
	}
	
	
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		
		Optional<User> option ;
		if(username.contains("@")) {
			//for the Email
			option = ujpa.findByEmail(username) ; 
		}
		else {
			// it is phone number user is trying to login with the phone number 
			option = ujpa.findByPhone(username) ; 
		}
		
		if(option.isEmpty()) {
			throw new RuntimeException("User not found") ; 
		}
		
		User user = option.get() ; 
		
		return new UserDetail(user,username) ;
		

	}

	

	
	
	
}
