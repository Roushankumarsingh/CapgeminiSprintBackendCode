package com.wallet_service.UserRequsetInterface;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.wallet_service.DTO.CampResponseDTO;
import com.wallet_service.config.FeignConfig;

@FeignClient(
		name = "ADMIN-SERVICE" , 
		configuration =  FeignConfig.class
)
public interface AdminRequestInterface {
	
	@GetMapping("admin/get/campaign/{id}")
	public CampResponseDTO getResponseCampaign(@PathVariable Long id)  ;
	
}
