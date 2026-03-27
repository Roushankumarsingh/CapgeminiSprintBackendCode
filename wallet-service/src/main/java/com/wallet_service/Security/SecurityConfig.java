package com.wallet_service.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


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
		.formLogin(form -> form.disable())      
        .httpBasic(basic -> basic.disable())  
		.authorizeHttpRequests(auth ->
				auth.requestMatchers("/login/**").permitAll()  // for the login purpose 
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
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder() ;
	}
	
}