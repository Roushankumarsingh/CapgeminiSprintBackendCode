package com.user_service;

import com.user_service.Controller.OptController;
import com.user_service.DTO.OtpPhoneVerification;
import com.user_service.DTO.OtpSendPhoneDTO;
import com.user_service.DTO.OtpVerifyDTO;
import com.user_service.Service.OtpPhoneService;
import com.user_service.Service.OtpService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OptControllerTest {

    @Mock
    private OtpService otpService;

    @Mock
    private OtpPhoneService otpPhoneService;

    @InjectMocks
    private OptController optController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // -------------------- verifyOtp --------------------
    @Test
    void testVerifyOtp() {
        OtpVerifyDTO request = new OtpVerifyDTO();
        Map<String,Object> mockResponse = Map.of("status","verified");

        when(otpService.verifyOtp(request)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = optController.verifyOtp(request);
        assertEquals(mockResponse, response.getBody());
        verify(otpService).verifyOtp(request);
    }

    // -------------------- EmailIdStatusVerification --------------------
    @Test
    void testEmailIdStatusVerification() {
        OtpVerifyDTO request = new OtpVerifyDTO();
        Map<String,Object> mockResponse = Map.of("status","email_verified");

        when(otpService.EmailVerificationStatus(request)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = optController.EmailIdStatusVerification(request);
        assertEquals(mockResponse, response.getBody());
        verify(otpService).EmailVerificationStatus(request);
    }

    // -------------------- verifyForLoginWithPhone --------------------
    @Test
    void testVerifyForLoginWithPhone() {
        OtpPhoneVerification request = new OtpPhoneVerification();
        Map<String,Object> mockResponse = Map.of("status","otp_verified");

        when(otpPhoneService.verifyOtpFromPhone(request)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = optController.verifyForLoginWithPhone(request);
        assertEquals(mockResponse, response.getBody());
        verify(otpPhoneService).verifyOtpFromPhone(request);
    }

    // -------------------- sendOtpToVerifyPhone --------------------
    @Test
    void testSendOtpToVerifyPhone() {
        OtpSendPhoneDTO request = new OtpSendPhoneDTO();
        Map<String,Object> mockResponse = Map.of("status","otp_sent");

        when(otpPhoneService.sendOtpToPhone(request)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = optController.sendOtpToVerifyPhone(request);
        assertEquals(mockResponse, response.getBody());
        verify(otpPhoneService).sendOtpToPhone(request);
    }

    // -------------------- verifyOtpSentForPhoneVerification --------------------
    @Test
    void testVerifyOtpSentForPhoneVerification() {
        OtpPhoneVerification request = new OtpPhoneVerification();
        Map<String,Object> mockResponse = Map.of("status","phone_verified");

        when(otpPhoneService.verifyPhoneWithOtpSetStatus(request)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = optController.verifyOtpSentForPhoneVerification(request);
        assertEquals(mockResponse, response.getBody());
        verify(otpPhoneService).verifyPhoneWithOtpSetStatus(request);
    }
}