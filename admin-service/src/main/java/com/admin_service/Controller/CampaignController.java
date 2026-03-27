package com.admin_service.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import java.util.*;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.admin_service.DTO.CampDTO;
import com.admin_service.DTO.CampResponseDTO;
import com.admin_service.Service.AdminService;
import com.admin_service.Service.CampaignService;
import com.admin_service.entity.Campaign;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
public class CampaignController {
	
	private final CampaignService cs ;
	public CampaignController(CampaignService cs) {
		this.cs = cs ;
	}
	
	@PostMapping("/admininfo/campaign/create")
	public ResponseEntity<Map<String,Object>> createCampaign(@RequestBody CampDTO c) {
		return cs.createCampaign(c) ; 
	}
	
	@GetMapping("/get/all/campaign")
	public List<CampResponseDTO> getAllCompaign(){
		return cs.getAllCampaign() ; 
	}
	
	
	@GetMapping("/get/campaign/{id}")
	public CampResponseDTO getResponseCampaign(@PathVariable Long id) {
		return cs.getCampaginById(id) ; 
	}
	
	
	@DeleteMapping("/admininfo/delete/campaign/{id}")
	public ResponseEntity<Map<String,Object>>  deleteCampaign(@PathVariable Long id) {
		return cs.deleteCampaign(id) ; 
	}
	
}
