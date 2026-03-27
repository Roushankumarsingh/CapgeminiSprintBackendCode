package com.user_service.WalletService;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.user_service.Config.FeignConfig;
import com.user_service.DTO.TopUpDTO;
import com.user_service.DTO.TransferMoneyDTO;
import com.user_service.DTO.WalletInfo;


@FeignClient(
		name = "WALLET-SERVICE" , 
		configuration = FeignConfig.class
)
public interface WalletRequestInterface {
	
	@GetMapping("wallet/hii")
	public String getHelloFromWallet() ; 
	
	@PostMapping("wallet/create/wallet/{id}")
	public ResponseEntity<Map<String,Object>> createWallet(@PathVariable Long id)  ; 
	
	@GetMapping("wallet/userinfo/get/wallet/info/{id}")
	public WalletInfo getWalletFromWallet(@PathVariable Long id) ; 
	
	
	// for the transfer money 
	@PostMapping("wallet/userinfo/transaction/transfer")
	public ResponseEntity<Map<String,Object>> transferMoney(@RequestBody TransferMoneyDTO dto) ; 
	
	// for the top up money add money to the wallet 
	@PostMapping("wallet/userinfo/transaction/topup")
	public ResponseEntity<Map<String,Object>> topUpTransaction(@RequestBody TopUpDTO dto) ; 
	
	
	// withdraw the reward point
	@PostMapping("wallet/userinfo/transaction/get/cashback")
	public ResponseEntity<Map<String,Object>> cashbackTransaction(@RequestBody TopUpDTO dto) ; 
	
}
