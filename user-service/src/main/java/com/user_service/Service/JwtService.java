package com.user_service.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.user_service.DTO.NotificationDTO;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	
	@Value("${jwt.secretkey}")
	private String jwtSecretKey ; 
	
	private final NotificationService ns ;
	public JwtService(NotificationService ns) {
		this.ns = ns ;
	}
	
	public String generateToken(String email,String roles , Long id) {
		
		NotificationDTO dto = new NotificationDTO() ; 
		dto.setEmail(email) ; 
		dto.setBody("You have just logged in ");
		dto.setSubject("Logged In alert");
		
		ns.sendNotification(dto); 
		Key key = Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8)) ; 
		// before generating the token send the email that someone has logged in 
		return Jwts.builder().setSubject(email)
				.claim("roles" ,"ROLE_" + roles)
				.claim("userId", id)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + (1000*60*60*3))) // valid for 3 hour
				.signWith(key, SignatureAlgorithm.HS256)
				.compact() ; 
	}
	
	
	public String extractEmail(String token) {
		Key key = Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8)) ;  
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject()   ; 
	}
	
	public boolean validateToken(String token) {
		try {
			Key key = Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8)) ; 
			Claims claim = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody() ;
			if(claim.getExpiration().after(new Date())) {
				return true ; 
			}
			else {
				return false ;
			}
		}
		catch(Exception e) {
			return false ; // there is an exception that we have to configure 
		}
	}
	
	public String logout() {
	    SecurityContextHolder.clearContext(); // clears current request’s authentication
	    return ("Logged out successfully");
	}
	
}
