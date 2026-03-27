package com.user_service.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;

import com.twilio.rest.verify.v2.service.Verification;
import com.twilio.rest.verify.v2.service.VerificationCheck;
import com.user_service.DTO.OtpPhoneVerification;
import com.user_service.DTO.OtpSendPhoneDTO;
import com.user_service.UserRepo.UserJpa;
import com.user_service.entity.User;

import java.util.*;

@Service
public class OtpPhoneService {

    @Value("${twilio.account.service.sid}")
    private String serviceSid ;

    private final JwtService jwt;
    private final UserJpa ujpa ;

    public OtpPhoneService(UserJpa ujpa , JwtService jwt) {
        this.ujpa = ujpa ;
        this.jwt = jwt ;
    }

    public Map<String, Object> jsonResponse(String status, String message, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }

    public ResponseEntity<Map<String,Object>> sendOtpToPhone(OtpSendPhoneDTO request) {
        String phoneNumber = "+91" + request.getPhone();
        try {
            Verification verification = Verification.creator(serviceSid, phoneNumber, "sms").create();
            return ResponseEntity.ok(jsonResponse("message", "Otp sent successfully: " + verification.getStatus(), null));
        } catch(Exception e) {
            return ResponseEntity.status(500).body(jsonResponse("error", "There is an error: " + e.getMessage(), null));
        }
    }

    public ResponseEntity<Map<String,Object>> verifyOtpFromPhone(OtpPhoneVerification request) {
        String phone = "+91" + request.getPhone();
        String otpEntered = request.getOptEntered();
        try {
            VerificationCheck verificationCheck = VerificationCheck.creator(serviceSid)
                                                .setTo(phone)
                                                .setCode(otpEntered)
                                                .create();

            if("approved".equals(verificationCheck.getStatus())) {
                System.out.println("Successfully logged in with the verified otp");
            }

            Optional<User> option = ujpa.findByPhone(request.getPhone());
            if(option.isEmpty()) {
                return ResponseEntity.badRequest().body(jsonResponse("error", "User not found", null));
            }
            User user = option.get();
            String token = jwt.generateToken(user.getEmail(), user.getRoles(), user.getId());

            return ResponseEntity.ok(jsonResponse("message", "OTP verified successfully", token));
        } catch(Exception e) {
            return ResponseEntity.status(500).body(jsonResponse("error", "There is an error: " + e.getMessage(), null));
        }
    }

    public ResponseEntity<Map<String,Object>> verifyPhoneWithOtpSetStatus(OtpPhoneVerification request) {
        String phone = "+91" + request.getPhone();
        String otpEntered = request.getOptEntered();
        try {
            VerificationCheck verificationCheck = VerificationCheck.creator(serviceSid)
                                                .setTo(phone)
                                                .setCode(otpEntered)
                                                .create();

            if("approved".equals(verificationCheck.getStatus())) {
                System.out.println("Successfully logged in with the verified otp");
            }

            Optional<User> option = ujpa.findByPhone(request.getPhone());
            if(option.isEmpty()) {
                return ResponseEntity.badRequest().body(jsonResponse("error", "User not found", null));
            }
            User user = option.get();
            ujpa.save(user);

            return ResponseEntity.ok(jsonResponse("message", "Phone Number Verified", null));
        } catch(Exception e) {
            return ResponseEntity.status(500).body(jsonResponse("error", "There is an error: " + e.getMessage(), null));
        }
    }
}