package com.admin_service.UserInfo;

import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.admin_service.DTO.AcceptOrRejectDTO;
import com.admin_service.DTO.UserDTO;



@FeignClient(
	    name = "user-service",
	    configuration = FeignConfig.class
)
public interface UserRequestInterface {
	
	@GetMapping("user/admin/get/alluser")
	public List<UserDTO> getAllUser() ; 
//	@RequestHeader("Authorization") String token
	
	@GetMapping("user/admin/get/user/pending/kyc")
	public List<UserDTO> getAllPendingUser() ; 
	
	@PostMapping("user/admin/update/reason/{id}")
	public ResponseEntity<Map<String,Object>>  updateReason(@PathVariable Long id , @RequestBody AcceptOrRejectDTO dto ) ;
}
