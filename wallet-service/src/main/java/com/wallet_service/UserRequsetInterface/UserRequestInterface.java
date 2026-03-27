package com.wallet_service.UserRequsetInterface;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.wallet_service.config.FeignConfig;

@FeignClient(name = "USER-SERVICE" , configuration =  FeignConfig.class)
public interface UserRequestInterface {
	
	@GetMapping("user/get/id-by/phone/{phone}")
	public Long getIdByPhoneNumber(@PathVariable String phone) ; 
}
