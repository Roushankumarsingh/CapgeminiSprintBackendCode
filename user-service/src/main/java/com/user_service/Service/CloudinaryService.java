package com.user_service.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.user_service.Config.CloudinaryConfig;

@Service
public class CloudinaryService {
	private  final Cloudinary cloudinary ; 
	public CloudinaryService(Cloudinary cloudinary) {
		this.cloudinary = cloudinary ; 
	}
	 public String uploadFile(MultipartFile file) {
	    try {
	        Map uploadResult = cloudinary.uploader().upload(file.getBytes(),ObjectUtils.asMap("resource_type", "auto") );
	
	        System.out.println(uploadResult);
	        System.out.println(uploadResult.get("secure_url").toString());
	        return uploadResult.get("secure_url").toString();
	
	    } catch (Exception e) {
	        throw new RuntimeException("File upload failed" + e.getMessage());
	    }
	  }
}
