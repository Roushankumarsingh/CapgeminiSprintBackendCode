package com.user_service.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.user_service.DTO.AcceptOrRejectDTO;
import com.user_service.DTO.CampRequestDTO;
import com.user_service.DTO.EmailVerifyDTO;
import com.user_service.DTO.LoginRequestDTO;
import com.user_service.DTO.LoginRequestPhoneDTO;
import com.user_service.DTO.OtpVerifyDTO;
import com.user_service.DTO.SignupRequestDTO;
import com.user_service.DTO.TopUpDTO;
import com.user_service.DTO.TransferMoneyDTO;
import com.user_service.DTO.UpdateEmail;
import com.user_service.DTO.UpdateNameAddress;
import com.user_service.DTO.UpdatePassword;
import com.user_service.DTO.UpdatePhone;
import com.user_service.DTO.WalletInfo;
import com.user_service.Security.UserDetail;
import com.user_service.Service.UserKycService;
import com.user_service.Service.UserService;
import com.user_service.entity.User;
import com.user_service.entity.UserKyc;
import com.user_service.enums.FileType;

import java.io.IOException;
import java.util.*;

@RestController
public class UserController {
	
	private final UserService us ;
	private final UserKycService uks ; 
	public UserController(UserService us , UserKycService uks) {
		this.us = us ; 
		this.uks = uks ;
	}
	
	@PostMapping("/create")   // updated
	public ResponseEntity<Map<String,Object>> addUser(@RequestBody SignupRequestDTO user) {
		return us.addUser(user) ; 
	}
	
	// update the all 
	@PatchMapping("/userinfo/update/user/email")
	public ResponseEntity<Map<String,Object>> updateEmail(@RequestBody UpdateEmail dto) {
		return us.changeEmail(dto) ; 
	}
	
	@PatchMapping("/userinfo/update/user/password")
	public ResponseEntity<Map<String,Object>> updatePassword(@RequestBody UpdatePassword dto) {
		return us.changePassword(dto) ; 
	}
	
	@PatchMapping("/userinfo/update/user/name/address")
	public ResponseEntity<Map<String,Object>> updateNameAddress(@RequestBody UpdateNameAddress dto) {
		return us.changeNameAndAddress(dto) ; 
	}
	
	@PatchMapping("/userinfo/update/user/phone")
	public ResponseEntity<Map<String,Object>> updatePhone(@RequestBody UpdatePhone dto) {
		return us.changePhoneNumber(dto)  ; 
	}
	
	
	@GetMapping("/admin/get/{id}")
	public User getUser(@PathVariable Long id) {
		return us.getUserById(id) ;
	}
	
	
	@GetMapping("/admin/get/alluser")
	public List<User> getAllUser(){
		return us.getAll() ;
	}
	
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<Map<String,Object>> deleteById(@PathVariable Long id) {
		return us.deleteById(id ) ; 
	}
	
	@PostMapping("/login/email")
	public ResponseEntity<Map<String,Object>> loggedIn(@RequestBody LoginRequestDTO request) {
		return us.loggedIn(request) ; 
	}
	
	
	@PostMapping("/login/phone")
	public ResponseEntity<Map<String,Object>> loggedInWithPhone(@RequestBody LoginRequestPhoneDTO request) {
		return us.loggedInWithPhone(request) ; 
	}
	
	@GetMapping("/userinfo/profile")
	public ResponseEntity<Map<String,Object>> getUserProfile() {
//		return userDetails.getUser().toString() ;
		return us.getProfile() ;
	}
	
	@GetMapping("/logouts")
	public String logout() {
	    SecurityContextHolder.clearContext(); // clears current request’s authentication
	    return ("Logged out successfully");
	}
	
	@PostMapping("/userinfo/update/profile/picture")
	public ResponseEntity<Map<String,Object>> changeProfilePicture(@RequestParam("id") Long id , @RequestParam("file") MultipartFile file) {
		return uks.changeProfilePicture(id, file) ; 
	}
	
	
//	@GetMapping("/profile")
//	public String getProfile(@AuthenticationPrincipal Object principal) {
//	    if (principal instanceof UserDetail userDetails) {
//	        return "Email: " + userDetails.getUsername();
//	    }
//	    return "Invalid principal!";
//	}
	
	
	@GetMapping("/get/id-by/phone/{phone}")
	public Long getIdByPhoneNumber(@PathVariable String phone) {
		return us.getIdByPhone(phone) ; 
	}
	
	@PostMapping("/userinfo/upload")
	public ResponseEntity<Map<String,Object>> uploadFile(@RequestParam("id") Long id , @RequestParam("file") MultipartFile file , @RequestParam("fileNo") String fileNumber , @RequestParam("fileType") FileType type ) throws IOException {
		return us.uploadFile(id, file ,fileNumber ,type ) ;
	}
	
	@GetMapping("/admin/get/user/upload/{id}")
	public ResponseEntity<Map<String,Object>> getFileLink(@PathVariable Long id) {
		return us.getFileLink(id) ;
	}
	
	
	@GetMapping("/admin/get/user/pending/kyc")
	public List<UserKyc> getAllUserWithPendingKYC(){
		return us.getAllUserWithPendingKyc() ;
	}
	
	@PostMapping("/admin/update/reason/{id}")
	public ResponseEntity<Map<String,Object>> updateReasonFromAdmin(@PathVariable Long id , @RequestBody AcceptOrRejectDTO dto) {
		return us.updateReason(id , dto) ; 
	}
	
	@GetMapping("/userinfo/wallet/hii")
	public ResponseEntity<Map<String,Object>> getHelloFromWallet() {
		return us.getHiiFromWallet() ; 
	}
	
	
	@GetMapping("/userinfo/get/wallet/{id}")
	public WalletInfo getWalletFromWallet(@PathVariable Long id) {
		return us.getWalletInfoFromWallet(id) ; 
	}
	
	
	@PostMapping("/userinfo/transfer/money/wallet")
	public ResponseEntity<Map<String,Object>> tansferMoney(@RequestBody TransferMoneyDTO dto){
		return us.transferMoeny(dto) ; 
	}
	
	@PostMapping("/userinfo/money/topup/wallet")
	public ResponseEntity<Map<String,Object>> topUpMoney(@RequestBody TopUpDTO dto) {
		return us.topUpMoeny(dto) ; 
	}
	
	@PostMapping("/userinfo/money/withdraw/rewards")
	public ResponseEntity<Map<String,Object>> withdrawPoints(@RequestBody TopUpDTO dto) {
		return us.withdrawMoney(dto) ; 
	}
	
	
	@GetMapping("/get/campaign/{id}")
	public CampRequestDTO getcampaignRequestId(@PathVariable Long id) {
		return us.getCampRequest(id) ; 
	}
	
	@GetMapping("/userinfo/get/all/campagin")
	public List<CampRequestDTO> getAllCampaign(){
		return us.getAllCampaign() ; 
	}
	
	
	
	
}
