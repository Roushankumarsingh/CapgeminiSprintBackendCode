package com.wallet_service.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wallet_service.DTO.CampResponseDTO;
import com.wallet_service.DTO.EventMoneyDTO;
import com.wallet_service.DTO.TopUpDTO;
import com.wallet_service.DTO.TransferMoneyDTO;
import com.wallet_service.DTO.WalletInfo;
import com.wallet_service.Service.WalletService;
import com.wallet_service.Service.WalletServiceCampaign;
import com.wallet_service.entity.Wallet;
import com.wallet_service.enums.WalletStatus;
import com.wallet_service.enums.WalletTier;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class WalletController {
	
	public final WalletService ws ; 
	public final WalletServiceCampaign wsc ;
	public WalletController(WalletService ws , WalletServiceCampaign wsc) {
		this.ws = ws;
		this.wsc = wsc;
	}
	
	
	@PostMapping("/create/wallet/{id}")
	public ResponseEntity<Map<String,Object>> createWallet(@PathVariable Long id) {
		return ws.createWallet(id);
	}
	
	
	@GetMapping("/admin/hii")
	public String getHiiAdmin() {
		return "Admin Hello" ; 
	}
	
	@GetMapping("/hii")
	public String getHi() {
		return "Hello from the wallet service"  ; 
	}
	
	
	@PostMapping("/userinfo/transaction/transfer")
	public ResponseEntity<Map<String,Object>> transferMoney(@RequestBody TransferMoneyDTO dto) {
		return ws.transferMoney(dto)  ; 
	}
	
	@PostMapping("/userinfo/transaction/topup")
	public ResponseEntity<Map<String,Object>> topUpTransaction(@RequestBody TopUpDTO dto) {
		return ws.topUp(dto) ;
	}
	
	@PostMapping("/userinfo/transaction/get/cashback")
	public ResponseEntity<Map<String,Object>> cashbackTransaction(@RequestBody TopUpDTO dto) {
		return ws.cashbackReedm(dto) ;
	}
	
	
	@GetMapping("/userinfo/get/wallet/info/{id}")
	public WalletInfo getWalletFromUser(@PathVariable Long id) {
		return ws.getWalletInfo(id) ; 
	}
	
	@PostMapping("/admin/block/wallet/{id}")
	public ResponseEntity<Map<String,Object>> blackListBlockWallet(@PathVariable Long id) {
		return ws.blockWalletByAdmin(id) ; 
	}
	
	@PostMapping("/admin/active/wallet/{id}")
	public ResponseEntity<Map<String,Object>> activeBackWallet(@PathVariable Long id) {
		return ws.activeBackBlockedWallet(id) ; 
	}
	
	@GetMapping("/get/campaign/{id}")
	public CampResponseDTO getCampaignId(@PathVariable Long id) {
		return wsc.getCampaignDetail(id) ;
	}
	
	@PostMapping("/userinfo/use/campaign")
	public ResponseEntity<Map<String,Object>> useEvent(@RequestBody EventMoneyDTO dto) {
		return wsc.utilizeEvent(dto) ; 
	}
	
}
