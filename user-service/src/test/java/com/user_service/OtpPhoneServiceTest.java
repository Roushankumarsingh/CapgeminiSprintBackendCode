package com.user_service;

import com.user_service.DTO.OtpPhoneVerification;
import com.user_service.DTO.OtpSendPhoneDTO;
import com.user_service.Service.JwtService;
import com.user_service.Service.OtpPhoneService;
import com.user_service.UserRepo.UserJpa;
import com.user_service.entity.User;
import com.twilio.rest.verify.v2.service.Verification;
import com.twilio.rest.verify.v2.service.VerificationCheck;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.MockedStatic;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OtpPhoneServiceTest {

    @Mock
    private UserJpa userJpa;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private OtpPhoneService otpPhoneService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // -------------------- sendOtpToPhone --------------------
    @Test
    void testSendOtpToPhone_Success() throws Exception {
        OtpSendPhoneDTO request = new OtpSendPhoneDTO();
        request.setPhone("1234567890");

        Verification verificationMock = mock(Verification.class);
        when(verificationMock.getStatus()).thenReturn("pending");

        try (MockedStatic<Verification> verificationStatic = mockStatic(Verification.class)) {
            verificationStatic.when(() ->
                    Verification.creator(anyString(), anyString(), anyString()).create()
            ).thenReturn(verificationMock);

            ResponseEntity<Map<String, Object>> response = otpPhoneService.sendOtpToPhone(request);
            Map<String, Object> body = response.getBody();

            assertNotNull(body);
            assertEquals("Otp sent successfully: pending", body.get("message"));
        }
    }

    // -------------------- verifyOtpFromPhone --------------------
    @Test
    void testVerifyOtpFromPhone_Success() throws Exception {
        OtpPhoneVerification request = new OtpPhoneVerification();
        request.setPhone("1234567890");
        request.setOptEntered("123456");

        User user = new User();
        user.setEmail("test@example.com");
        user.setRoles("USER");
        user.setId(1L);

        when(userJpa.findByPhone("1234567890")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(anyString(), anyString(), anyLong())).thenReturn("jwt-token");

        VerificationCheck verificationCheckMock = mock(VerificationCheck.class);
        when(verificationCheckMock.getStatus()).thenReturn("approved");

        try (MockedStatic<VerificationCheck> verificationCheckStatic = mockStatic(VerificationCheck.class)) {
            verificationCheckStatic.when(() ->
                    VerificationCheck.creator(anyString())
                            .setTo(anyString())
                            .setCode(anyString())
                            .create()
            ).thenReturn(verificationCheckMock);

            ResponseEntity<Map<String, Object>> response = otpPhoneService.verifyOtpFromPhone(request);
            Map<String, Object> body = response.getBody();

            assertNotNull(body);
            assertEquals("OTP verified successfully", body.get("message"));
            assertEquals("jwt-token", body.get("data"));
        }
    }

    @Test
    void testVerifyOtpFromPhone_UserNotFound() throws Exception {
        OtpPhoneVerification request = new OtpPhoneVerification();
        request.setPhone("1234567890");
        request.setOptEntered("123456");

        when(userJpa.findByPhone("1234567890")).thenReturn(Optional.empty());

        VerificationCheck verificationCheckMock = mock(VerificationCheck.class);
        when(verificationCheckMock.getStatus()).thenReturn("approved");

        try (MockedStatic<VerificationCheck> verificationCheckStatic = mockStatic(VerificationCheck.class)) {
            verificationCheckStatic.when(() ->
                    VerificationCheck.creator(anyString())
                            .setTo(anyString())
                            .setCode(anyString())
                            .create()
            ).thenReturn(verificationCheckMock);

            ResponseEntity<Map<String, Object>> response = otpPhoneService.verifyOtpFromPhone(request);
            Map<String, Object> body = response.getBody();

            assertNotNull(body);
            assertEquals("User not found", body.get("message"));
        }
    }

    // -------------------- verifyPhoneWithOtpSetStatus --------------------
    @Test
    void testVerifyPhoneWithOtpSetStatus_Success() throws Exception {
        OtpPhoneVerification request = new OtpPhoneVerification();
        request.setPhone("1234567890");
        request.setOptEntered("123456");

        User user = new User();
        user.setEmail("test@example.com");

        when(userJpa.findByPhone("1234567890")).thenReturn(Optional.of(user));

        VerificationCheck verificationCheckMock = mock(VerificationCheck.class);
        when(verificationCheckMock.getStatus()).thenReturn("approved");

        try (MockedStatic<VerificationCheck> verificationCheckStatic = mockStatic(VerificationCheck.class)) {
            verificationCheckStatic.when(() ->
                    VerificationCheck.creator(anyString())
                            .setTo(anyString())
                            .setCode(anyString())
                            .create()
            ).thenReturn(verificationCheckMock);

            ResponseEntity<Map<String, Object>> response = otpPhoneService.verifyPhoneWithOtpSetStatus(request);
            Map<String, Object> body = response.getBody();

            assertNotNull(body);
            assertEquals("Phone Number Verified", body.get("message"));
            verify(userJpa, times(1)).save(user);
        }
    }

    @Test
    void testVerifyPhoneWithOtpSetStatus_UserNotFound() throws Exception {
        OtpPhoneVerification request = new OtpPhoneVerification();
        request.setPhone("1234567890");
        request.setOptEntered("123456");

        when(userJpa.findByPhone("1234567890")).thenReturn(Optional.empty());

        VerificationCheck verificationCheckMock = mock(VerificationCheck.class);
        when(verificationCheckMock.getStatus()).thenReturn("approved");

        try (MockedStatic<VerificationCheck> verificationCheckStatic = mockStatic(VerificationCheck.class)) {
            verificationCheckStatic.when(() ->
                    VerificationCheck.creator(anyString())
                            .setTo(anyString())
                            .setCode(anyString())
                            .create()
            ).thenReturn(verificationCheckMock);

            ResponseEntity<Map<String, Object>> response = otpPhoneService.verifyPhoneWithOtpSetStatus(request);
            Map<String, Object> body = response.getBody();

            assertNotNull(body);
            assertEquals("User not found", body.get("message"));
            verify(userJpa, never()).save(any());
        }
    }
}