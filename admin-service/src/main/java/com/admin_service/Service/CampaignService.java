package com.admin_service.Service;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;

import java.util.*;

import com.admin_service.DTO.CampDTO;
import com.admin_service.DTO.CampResponseDTO;
import com.admin_service.JPA.CampainJpa;
import com.admin_service.entity.Campaign;
import com.admin_service.enums.RewardType;

@Service
public class CampaignService {
	
	private static final Logger logger = LoggerFactory.getLogger(CampaignService.class);

    private final CampainJpa cjpa ;

    public CampaignService(CampainJpa cjpa) {
        this.cjpa = cjpa ; 
    }

    public Map<String, Object> jsonResponse(String status, String message, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }

    public ResponseEntity<Map<String,Object>> createCampaign(CampDTO camp) {
        System.out.print(camp.getTimes());
        logger.info("Creating the new Campaaign");

        Campaign c = new Campaign() ; 
        c.setDescription(camp.getDescription());
        c.setEnd(camp.getEndDate());
        c.setStartDate(camp.getStartDate());
        c.setMinAmountRule(camp.getMinAmount());
        c.setName(camp.getName());
        c.setRewardType(camp.getReward());
        c.setTimes(camp.getTimes());
        c.setCashback(camp.getCashback());
        c.setBonus(camp.getBonus());
        cjpa.save(c) ; 
        logger.debug("Created");

        return ResponseEntity.ok(jsonResponse("message", "Created", null)) ;
    }

    @Cacheable(value = "get_all_campaign") // get all the campaign
    public List<CampResponseDTO> getAllCampaign(){
    	System.out.println("Fetching from the database");
    	logger.info("Get all the campaign ");
        List<Campaign> list = cjpa.findAll() ; 
        List<CampResponseDTO> res = new ArrayList<>() ;
        for(Campaign c : list) {
            CampResponseDTO camp = new CampResponseDTO() ;
            camp.setId(c.getId());
            camp.setTimes(c.getTimes());
            camp.setEndDate(c.getEndDate());
            camp.setMinAmountRule(c.getMinAmountRule());
            camp.setName(c.getName());
            camp.setRewardType(c.getRewardType());
            camp.setCashback(c.getCashback());
            camp.setBonus(c.getBonus()); 
            res.add(camp) ; 
        }
        return res ;
    }

    @Cacheable(value = "getCampaignbyid" , key = "#id")
    public CampResponseDTO getCampaginById(Long id) {
    	logger.info("Getting campaign by id {}" , id);
    	System.out.println("Fetching from the database ");
        Optional<Campaign> option = cjpa.findById(id) ; 
        if(option.isPresent()) {
            Campaign c = option.get() ; 
            CampResponseDTO camp = new CampResponseDTO() ;
            camp.setId(c.getId());
            camp.setTimes(c.getTimes());
            camp.setEndDate(c.getEndDate());
            camp.setMinAmountRule(c.getMinAmountRule());
            camp.setName(c.getName());
            camp.setRewardType(c.getRewardType());
            camp.setCashback(c.getCashback());
            camp.setBonus(c.getBonus());
            logger.debug("The Campaign is fetched");
            return camp ;
        }
        return null ; 
    }

    @CacheEvict(value = "delete_campaign" , key = "#id")
    public ResponseEntity<Map<String,Object>> deleteCampaign(Long id) {
        Optional<Campaign> option = cjpa.findById(id) ; 
        logger.info("Going to delete the campaign by the admin");
        if(option.isPresent()) {
            cjpa.delete(option.get());
            return ResponseEntity.ok(jsonResponse("message", "Deleted", null)) ;
        }
        return ResponseEntity.badRequest().body(jsonResponse("error", "Campaign not found", null)) ;
    }
}