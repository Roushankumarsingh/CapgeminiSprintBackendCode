package com.auth_service;

import com.auth_service.Controller.AuthController;
import com.auth_service.Service.AuthService;
import com.auth_service.signup.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    // ===================== SIGNUP =====================

    @Test
    void testSignup() throws Exception {
        SignupRequestDTO dto = new SignupRequestDTO();

        Mockito.when(authService.Signup(Mockito.any()))
                .thenReturn("User Registered");

        mockMvc.perform(post("/signup/email")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("User Registered"));
    }

    // ===================== LOGIN =====================

    @Test
    void testLogin() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO();

        Mockito.when(authService.loggedIn(Mockito.any()))
                .thenReturn("Login Success");

        mockMvc.perform(post("/login/email")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Login Success"));
    }

    // ===================== GET BY ID =====================

    @Test
    void testGetById() throws Exception {
        SignupRequestDTO dto = new SignupRequestDTO();

        Mockito.when(authService.getById(1L)).thenReturn(dto);

        mockMvc.perform(get("/get/1"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(dto)));
    }

    // ===================== VERIFY OTP =====================

    @Test
    void testVerifyOtp() throws Exception {
        OtpVerifyDTO dto = new OtpVerifyDTO();

        Mockito.when(authService.getVerifiyOtp(Mockito.any()))
                .thenReturn("OTP Verified");

        mockMvc.perform(post("/verify-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("OTP Verified"));
    }

    // ===================== LOGIN WITH PHONE =====================

    @Test
    void testLoginWithPhone() throws Exception {
        LoginRequestPhoneDTO dto = new LoginRequestPhoneDTO();

        Mockito.when(authService.loggedInWithPhone(Mockito.any()))
                .thenReturn("OTP Sent");

        mockMvc.perform(post("/login/phone")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("OTP Sent"));
    }

    // ===================== VERIFY LOGIN WITH PHONE =====================

    @Test
    void testVerifyLoginWithPhone() throws Exception {
        OtpPhoneVerification dto = new OtpPhoneVerification();

        Mockito.when(authService.verifyLoginWithPhone(Mockito.any()))
                .thenReturn("Login Success");

        mockMvc.perform(post("/phone/verify/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Login Success"));
    }
}
