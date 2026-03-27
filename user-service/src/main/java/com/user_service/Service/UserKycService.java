package com.user_service.Service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.user_service.UserRepo.UserJpa;
import com.user_service.UserRepo.UserKycJpa;
import com.user_service.entity.User;

@Service
public class UserKycService {
	private final UserJpa ujpa  ; 
	private final CloudinaryService cloudService ;
	private final UserKycJpa ukj ; 
	public UserKycService(UserJpa ujpa , CloudinaryService cloudService , UserKycJpa ukj) {
		this.ujpa = ujpa ; 
		this.cloudService = cloudService ; 
		this.ukj = ukj ;
	}
	public Map<String, Object> jsonResponse(String status, String message, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }
	public ResponseEntity<Map<String,Object>> changeProfilePicture(Long id , MultipartFile file) {
		User user = ujpa.findById(id).orElseThrow(() ->  new RuntimeException("User not found") ) ;
		String profileUrl = cloudService.uploadFile(file) ; 
		user.setProfilePhoto(profileUrl);
		ujpa.save(user) ; 
		return ResponseEntity.ok(jsonResponse("message" , "saved" , null)) ; 
	}
}
