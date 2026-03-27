package com.user_service.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.user_service.Service.JwtFilterChain;

import java.util.*;
@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	private final JwtFilterChain jwtFilterChain ; 
	
	public SecurityConfig(JwtFilterChain jwtFilterChain) {
		this.jwtFilterChain = jwtFilterChain ;
	}
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		
		http.csrf(csrf->csrf.disable())
		.cors(cors -> {})
		.authorizeHttpRequests(auth ->
				auth.requestMatchers("/login/**").permitAll()  // for the login purpose 
				.requestMatchers("/phone/verify-login/**").permitAll()  
				.requestMatchers("/logout/**").permitAll()
				.requestMatchers("/create/**").permitAll()  // for the signup purpose
				.requestMatchers(
					    "/v3/api-docs/**",
					    "/swagger-ui/**",
					    "/swagger-ui.html"
					    
					).permitAll() // for the swagger endpoints 
				.requestMatchers("/userinfo/**").hasAnyRole("USER" , "ADMIN")
				.requestMatchers("/admin/**").hasRole("ADMIN") 
				.anyRequest().authenticated()
				);
		
		
//		.anyRequest().authenticated()  // as of now all are permitted 
		http.addFilterBefore(jwtFilterChain, UsernamePasswordAuthenticationFilter.class);
		
		return http.build() ; 
		
	}
	
	// now create the bean for the corsConfiguration
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration() ; 
		config.setAllowCredentials(true);
		config.setAllowedOrigins(List.of("http://localhost:4200"));
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH" , "OPTIONS"));
	    config.setAllowedHeaders(List.of("*"));

	    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
	    source.registerCorsConfiguration("/**", config);
	    return source ;
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder() ;
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager() ;
	}
	
}
