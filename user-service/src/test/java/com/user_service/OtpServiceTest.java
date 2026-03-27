package com.user_service;

import com.user_service.DTO.OtpVerifyDTO;
import com.user_service.Service.EmailService;
import com.user_service.Service.JwtService;
import com.user_service.Service.OtpService;
import com.user_service.UserRepo.OtpRepo;
import com.user_service.UserRepo.UserJpa;
import com.user_service.entity.OtpTable;
import com.user_service.entity.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OtpServiceTest {

    @Mock
    private OtpRepo otpRepo;

    @Mock
    private UserJpa userJpa;

    @Mock
    private EmailService emailService;

    @Mock
    private JwtService jwtService;

    @Mock
    private io.swagger.v3.oas.models.OpenAPI openAPI;

    @InjectMocks
    private OtpService otpService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGenerate_Returns6DigitOtp() {
        String otp = otpService.generate();
        assertNotNull(otp);
        assertEquals(6, otp.length());
    }

    @Test
    void testGenerateOtp_UserNotFound() {
        String email = "test@example.com";
        when(userJpa.findByEmail(email)).thenReturn(Optional.empty());

        String result = otpService.generateOtp(email);
        assertEquals("User email not found", result);
    }

    @Test
    void testGenerateOtp_Success() throws Exception {
        String email = "test@example.com";
        User user = new User();
        user.setEmail(email);

        when(userJpa.findByEmail(email)).thenReturn(Optional.of(user));
        when(emailService.sendOtpToEmail(anyString(), anyString())).thenReturn("OTP Sent");

        String result = otpService.generateOtp(email);

        assertEquals("OTP Sent", result);
        verify(otpRepo, times(1)).save(any(OtpTable.class));
    }

    @Test
    void testVerifyOtp_InvalidOtp() {
        String email = "test@example.com";
        OtpTable otpTable = new OtpTable();
        otpTable.setGeneratedOtp("123456");
        otpTable.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        when(otpRepo.findByEmail(email)).thenReturn(Optional.of(otpTable));

        OtpVerifyDTO request = new OtpVerifyDTO();
        request.setEmail(email);
        request.setGeneratedOtp("999999");

        ResponseEntity<?> response = otpService.verifyOtp(request);
        Map<String, Object> body = (Map<String, Object>) response.getBody(); // ✅ cast

        assertEquals("Otp Not matched", body.get("message"));
    }

    @Test
    void testVerifyOtp_ExpiredOtp() {
        String email = "test@example.com";
        OtpTable otpTable = new OtpTable();
        otpTable.setGeneratedOtp("123456");
        otpTable.setExpiryTime(LocalDateTime.now().minusMinutes(1));

        when(otpRepo.findByEmail(email)).thenReturn(Optional.of(otpTable));

        OtpVerifyDTO request = new OtpVerifyDTO();
        request.setEmail(email);
        request.setGeneratedOtp("123456");

        ResponseEntity<?> response = otpService.verifyOtp(request);
        Map<String, Object> body = (Map<String, Object>) response.getBody(); // ✅ cast

        assertEquals("Time expired. Try again with new OTP", body.get("message"));
    }

    @Test
    void testVerifyOtp_Success() {
        String email = "test@example.com";
        OtpTable otpTable = new OtpTable();
        otpTable.setGeneratedOtp("123456");
        otpTable.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        User user = new User();
        user.setEmail(email);
        user.setRoles("USER");
        user.setId(1L);

        when(otpRepo.findByEmail(email)).thenReturn(Optional.of(otpTable));
        when(userJpa.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtService.generateToken(email, "USER", 1L)).thenReturn("jwt-token");

        OtpVerifyDTO request = new OtpVerifyDTO();
        request.setEmail(email);
        request.setGeneratedOtp("123456");

        ResponseEntity<?> response = otpService.verifyOtp(request);
        Map<String, Object> body = (Map<String, Object>) response.getBody(); // ✅ cast

        assertEquals("Verification successful", body.get("message"));
        assertEquals("jwt-token", body.get("data"));
    }

    @Test
    void testEmailVerificationStatus_Success() {
        String email = "test@example.com";

        User user = new User();
        user.setEmail(email);
        user.setRoles("USER");
        user.setId(1L);

        OtpVerifyDTO request = new OtpVerifyDTO();
        request.setEmail(email);
        request.setGeneratedOtp("123456");

        // Mock OTP and User
        when(otpRepo.findByEmail(email)).thenReturn(Optional.of(new OtpTable() {{
            setGeneratedOtp("123456");
            setExpiryTime(LocalDateTime.now().plusMinutes(5));
        }}));
        when(userJpa.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtService.generateToken(email, "USER", 1L)).thenReturn("jwt-token");

        ResponseEntity<?> response = otpService.EmailVerificationStatus(request);
        Map<String, Object> body = (Map<String, Object>) response.getBody(); // ✅ cast

        assertEquals("Verification done!!", body.get("message"));
    }
}