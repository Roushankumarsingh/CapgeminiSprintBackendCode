package com.admin_service.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.admin_service.DTO.AcceptOrRejectDTO;
import com.admin_service.DTO.UserDTO;
import com.admin_service.Service.AdminService;
import com.admin_service.Service.CampaignService;
import com.admin_service.entity.Campaign;
import com.admin_service.global.GlobalComponent;

import java.util.*;

@RestController
public class AdminController {
	
	public final AdminService as ;
	private final CampaignService cs ;
	private final GlobalComponent gc ; 
	public AdminController(AdminService as , CampaignService cs , GlobalComponent gc) {
		this.as = as ;
		this.cs = cs ;
		this.gc = gc ;
	}
	
	@GetMapping("/hii")
	public String getHiiFromAdmin() {
		System.out.println(gc.getToken());
		return "Hii from the admin" ; 
	}
	
	
	@GetMapping("/admininfo/get/all/user")
	public List<UserDTO> getAllUser(){
		return as.getAllUser() ;
	}
	
	@GetMapping("/admininfo/get/all/pendingKyc")
	public List<UserDTO> getAllPendingUser(){
		return as.getAllPendingUser() ;
	}
	
	
	
	@PostMapping("/admininfo/admin/verify/user/kycStatus/{id}")
	public ResponseEntity<Map<String,Object>>  rejectKycReason(@PathVariable Long id ,@RequestBody AcceptOrRejectDTO dto) {
		return as.updateReason(id, dto) ;  // send the false data 
	}
	
	
	
	
}
