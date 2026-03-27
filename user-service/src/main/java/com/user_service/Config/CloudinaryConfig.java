package com.user_service.Config;

import java.util.HashMap;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.cloudinary.Cloudinary;

@Configuration
public class  CloudinaryConfig {
	@Value("${cloduinary.cloud_name}")
	private String cloudName ; 
	@Value("${cloudinary.cloud_api_key}")
	private String cloudApi ; 
	@Value("${cloudinary.api_secret}")
	private String cloudSecret ; 
	
	@Bean
	public Cloudinary cloudinaryConf() {
		Map<String,String> mp = new HashMap<>() ;
		mp.put("cloud_name", cloudName);
        mp.put("api_key", cloudApi);
        mp.put("api_secret", cloudSecret);
        return new Cloudinary(mp) ; 
	}
}
