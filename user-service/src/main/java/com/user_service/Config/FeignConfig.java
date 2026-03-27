package com.user_service.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.user_service.Service.JwtService;

import feign.Client;
import feign.RequestInterceptor;

@Configuration
public class FeignConfig {

    private final JwtService jwtService;

    public FeignConfig(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Bean
    public RequestInterceptor requestInterceptor() {
        return template -> {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            String token = null;

            if (attrs != null) {
                token = attrs.getRequest().getHeader("Authorization");
            }

            if (token == null || token.isEmpty()) {
                // Generate service token
               
                token = "Beare " ;//no token is there
            } else if (!token.startsWith("Bearer ")) {
                token = "Bearer " + token;
            }

            template.header("Authorization", token);

            /// for the check whether it is working or not
            System.out.println("outgoing token: " + token);
        };
    }
    

    
}