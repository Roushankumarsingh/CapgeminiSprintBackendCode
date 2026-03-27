package com.admin_service.UserInfo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.Client;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import com.admin_service.Security.JwtService;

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

           
            System.out.println("Outgoing token: " + token);
        };
                                   
    }
    
    
}