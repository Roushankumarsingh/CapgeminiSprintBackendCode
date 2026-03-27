package com.user_service.Service;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.user_service.Security.MyUserDetails;
import com.user_service.Security.UserDetail;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.SecurityContext;

@Component

// it will be fetced once per request
public class JwtFilterChain extends OncePerRequestFilter {

	private final JwtService jwt ;
	private final MyUserDetails userDetailsService ;
	
	public JwtFilterChain(JwtService jwt , MyUserDetails userDetailsService) {
		this.jwt = jwt ;
		this.userDetailsService = userDetailsService ;
	}
	
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authHeader = request.getHeader("Authorization") ; 
		String token = null ; 
		String email = null ; // as per now both are null 
		if(authHeader != null && authHeader.startsWith("Bearer ")) {
			token = authHeader.substring(7) ;  // string is Bearer (token) bearer is of 6 words and 1 space 
			try {
				email = jwt.extractEmail(token) ; 
			}
			catch(Exception e) {
				// continue no need to extract 
			}
		}
		if(email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			 // means email is not null and securitycontextHolder is also empty then we can add user right now 
			UserDetail userDetails = (UserDetail) userDetailsService.loadUserByUsername(email) ; 
			if(jwt.validateToken(token)) {
				// create the username
				UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails,null , userDetails.getAuthorities()) ;
				System.out.println("AuthToken " + authToken);
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
		}
		filterChain.doFilter(request, response); 
	}
}
