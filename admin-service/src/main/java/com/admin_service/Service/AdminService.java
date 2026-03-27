package com.admin_service.Service;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.admin_service.DTO.AcceptOrRejectDTO;
import com.admin_service.DTO.UserDTO;
import com.admin_service.UserInfo.UserRequestInterface;
import com.admin_service.UserInfo.WalletRequestInterface;
import com.admin_service.global.GlobalComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminService {

	private static final Logger logger = LoggerFactory.getLogger(AdminService.class);
	
	private final UserRequestInterface uri ;
	private final GlobalComponent gc  ;
	private final WalletRequestInterface wri ; 
	public AdminService(UserRequestInterface uri , GlobalComponent gc , WalletRequestInterface wri) {
		this.uri = uri ; 
		this.gc = gc ;
		this.wri = wri ;
	}
	
	
	@Cacheable(value = "get_all_user" )
	public List<UserDTO> getAllUser(){
//		List<UserDTO> list =  uri.getAllUser() ;
//		return list.stream().filter(x -> x.getRoles().equals("USER")).collect(Collectors.toList()) ;
		String token = "Bearer " + gc.getToken()  ;
		System.out.println(token);
		return uri.getAllUser() ; 
	}
	
	@Cacheable(value = "get_all_pendinguser")
	public List<UserDTO> getAllPendingUser(){
		logger.info("Getting all the users ");
		return uri.getAllPendingUser() ; 
	}
	
	public ResponseEntity<Map<String,Object>>  updateReason(Long id , AcceptOrRejectDTO dto) {
		logger.info("It is going to update the data");
		return uri.updateReason(id, dto) ; 
	}
	
	
	
	
}
