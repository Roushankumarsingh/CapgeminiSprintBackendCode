package com.admin_service.UserInfo;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient( 
		name = "WALLET-SERVICE" , 
		configuration = FeignConfig.class
)

public interface WalletRequestInterface {
	
//	@PutMapping("wallet/admin/block/wallet{id}")
//	public String blackListBlockWallet(@PathVariable Long id) ; 
//	
//	@PutMapping("wallet/admin/active/wallet/{id}")
//	public String activeBackWallet(@PathVariable Long id) ;
 //we can do it directly 	
	
}
