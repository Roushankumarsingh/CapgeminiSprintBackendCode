package com.user_service.UserRepo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.user_service.entity.User;

import java.util.*;

public interface UserJpa  extends JpaRepository<User, Long> {
	Optional<User> findByEmail(String email)  ; 
	Optional<User> findByPhone(String phone) ;  
	
	
}
