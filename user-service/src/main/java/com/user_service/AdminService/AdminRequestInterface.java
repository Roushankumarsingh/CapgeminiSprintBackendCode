package com.user_service.AdminService;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.user_service.DTO.CampRequestDTO;



@FeignClient(name = "ADMIN-SERVICE")
public interface AdminRequestInterface {
	@GetMapping("admin/get/campaign/{id}")
	public CampRequestDTO getResponseCampaign(@PathVariable Long id) ; 
	
	@GetMapping("admin/get/all/campaign")
	public List<CampRequestDTO> getAllCompaign() ;
}
