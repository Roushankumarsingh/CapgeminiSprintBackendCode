package com.auth_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import com.auth_service.DifferentServerInterface.UserRequestInterface;
import com.auth_service.Service.AuthService;
import com.auth_service.signup.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class AuthServiceTest {

    @Mock
    private UserRequestInterface uri;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ===================== SIGNUP =====================

    @Test
    void testSignup_Success() {
        SignupRequestDTO dto = new SignupRequestDTO();
        when(uri.addUser(dto)).thenReturn("User Registered");

        String result = authService.Signup(dto);

        assertEquals("User Registered", result);
        verify(uri, times(1)).addUser(dto);
    }

    @Test
    void testSignup_Fallback() {
        SignupRequestDTO dto = new SignupRequestDTO();

        String result = authService.signUpCircuitBreaker(dto, new RuntimeException());

        assertEquals("Server is currently under maintenance !! Please Try again later", result);
    }

    // ===================== GET BY ID =====================

    @Test
    void testGetById() {
        SignupRequestDTO dto = new SignupRequestDTO();
        when(uri.getUser(1L)).thenReturn(dto);

        SignupRequestDTO result = authService.getById(1L);

        assertEquals(dto, result);
        verify(uri).getUser(1L);
    }

    // ===================== LOGIN =====================

    @Test
    void testLoggedIn_Success() {
        LoginRequestDTO dto = new LoginRequestDTO();
        when(uri.getLoggedIn(dto)).thenReturn("Login Success");

        String result = authService.loggedIn(dto);

        assertEquals("Login Success", result);
        verify(uri).getLoggedIn(dto);
    }

    @Test
    void testLoggedIn_Fallback() {
        LoginRequestDTO dto = new LoginRequestDTO();

        String result = authService.LoggedInCircuitBreaker(dto, new RuntimeException());

        assertEquals("Server is not able to fetch the current user credentials !! Please Try after some time.", result);
    }

    // ===================== VERIFY OTP =====================

    @Test
    void testVerifyOtp_Success() {
        OtpVerifyDTO dto = new OtpVerifyDTO();
        when(uri.verifyOtp(dto)).thenReturn("OTP Verified");

        String result = authService.getVerifiyOtp(dto);

        assertEquals("OTP Verified", result);
        verify(uri).verifyOtp(dto);
    }

    @Test
    void testVerifyOtp_Fallback() {
        OtpVerifyDTO dto = new OtpVerifyDTO();

        String result = authService.verifyOtpLoggedIn(dto, new RuntimeException());

        assertEquals("Server is not able to send the otp!! Please Try again later", result);
    }

    // ===================== LOGIN WITH PHONE =====================

    @Test
    void testLoggedInWithPhone() {
        LoginRequestPhoneDTO dto = new LoginRequestPhoneDTO();
        when(uri.loggedInWithPhone(dto)).thenReturn("OTP Sent");

        String result = authService.loggedInWithPhone(dto);

        assertEquals("OTP Sent", result);
        verify(uri).loggedInWithPhone(dto);
    }

    // ===================== VERIFY LOGIN WITH PHONE =====================

    @Test
    void testVerifyLoginWithPhone() {
        OtpPhoneVerification dto = new OtpPhoneVerification();
        when(uri.verifyForLoginWithPhone(dto)).thenReturn("Login Success");

        String result = authService.verifyLoginWithPhone(dto);

        assertEquals("Login Success", result);
        verify(uri).verifyForLoginWithPhone(dto);
    }
}