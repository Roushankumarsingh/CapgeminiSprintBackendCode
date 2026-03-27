package com.user_service;


import com.user_service.DTO.NotificationDTO;
import com.user_service.Service.JwtService;
import com.user_service.Service.NotificationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private JwtService jwtService;

    // Example secret key for testing
    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        // Set the jwtSecretKey using reflection since it is private and @Value
        java.lang.reflect.Field field = JwtService.class.getDeclaredField("jwtSecretKey");
        field.setAccessible(true);
        field.set(jwtService, "MySuperSecretKeyForJwtTesting1234567890"); // Must be at least 32 chars
    }

    @Test
    void testGenerateToken_SendsNotificationAndReturnsToken() {
        String email = "test@example.com";
        String roles = "USER";
        Long id = 1L;

        String token = jwtService.generateToken(email, roles, id);

        assertNotNull(token);
        // Verify NotificationService is called once
        ArgumentCaptor<NotificationDTO> captor = ArgumentCaptor.forClass(NotificationDTO.class);
        verify(notificationService, times(1)).sendNotification(captor.capture());

        NotificationDTO dtoSent = captor.getValue();
        assertEquals(email, dtoSent.getEmail());
        assertEquals("You have just logged in ", dtoSent.getBody());
        assertEquals("Logged In alert", dtoSent.getSubject());
    }

    @Test
    void testExtractEmail_ReturnsCorrectEmail() {
        String email = "user@test.com";
        String roles = "ADMIN";
        Long id = 10L;

        String token = jwtService.generateToken(email, roles, id);
        String extractedEmail = jwtService.extractEmail(token);

        assertEquals(email, extractedEmail);
    }

    @Test
    void testValidateToken_ReturnsTrueForValidToken() {
        String token = jwtService.generateToken("valid@test.com", "USER", 1L);
        boolean isValid = jwtService.validateToken(token);

        assertTrue(isValid);
    }

    @Test
    void testValidateToken_ReturnsFalseForExpiredToken() throws Exception {
        // Create a token that expires immediately
        java.lang.reflect.Field field = JwtService.class.getDeclaredField("jwtSecretKey");
        field.setAccessible(true);
        field.set(jwtService, "MySuperSecretKeyForJwtTesting1234567890");

        // Generate token with past expiration using reflection of generateToken
        String expiredToken = io.jsonwebtoken.Jwts.builder()
                .setSubject("expired@test.com")
                .setExpiration(new Date(System.currentTimeMillis() - 1000)) // expired 1 second ago
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                        "MySuperSecretKeyForJwtTesting1234567890".getBytes()))
                .compact();

        boolean isValid = jwtService.validateToken(expiredToken);
        assertFalse(isValid);
    }

    @Test
    void testLogout_ClearsSecurityContext() {
        String message = jwtService.logout();
        assertEquals("Logged out successfully", message);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}