package com.user_service.Service;

import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;

import com.user_service.DTO.EmailVerifyDTO;
import com.user_service.DTO.OtpVerifyDTO;
import com.user_service.UserRepo.OtpRepo;
import com.user_service.UserRepo.UserJpa;
import com.user_service.entity.OtpTable;
import com.user_service.entity.User;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class OtpService {

    private final OpenAPI openAPi;
    private final JwtService jwt ; 
    private final UserJpa ujpa ;
    private final OtpRepo otp ;
    private final EmailService es ;  

    public OtpService(OtpRepo otp , UserJpa ujpa , EmailService es, OpenAPI openAPi , JwtService jwt) {
        this.otp = otp ;
        this.ujpa = ujpa ;
        this.es = es ;
        this.openAPi = openAPi;
        this.jwt = jwt ;
    }

    public Map<String, Object> jsonResponse(String status, String message, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }

    public String generate() {
        return String.valueOf(new Random().nextInt(900000) + 100000) ; 
    }

    public String generateOtp(String email) {
        Optional<User> option = ujpa.findByEmail(email) ; 
        if(option.isEmpty()) {
            return "User email not found" ;  
        }

        // delete old OTP
        otp.findByEmail(email).ifPresent(oldOtp -> otp.delete(oldOtp));

        // generate new OTP
        String generatedOtp = generate() ;
        OtpTable newOtp = new OtpTable() ; 
        newOtp.setEmail(email);
        newOtp.setGeneratedOtp(generatedOtp);
        newOtp.setExpiryTime(LocalDateTime.now().plusMinutes(10));
        otp.save(newOtp) ;

        try {
            String emailResult = es.sendOtpToEmail(email, generatedOtp) ;
            return emailResult ;
        } catch(Exception e) {
            return "There is an error n the code" ;
        }
    }

    
    public ResponseEntity<Map<String,Object>> verifyOtp(OtpVerifyDTO request) {
        String email = request.getEmail() ;
        String otpGenerated = request.getGeneratedOtp() ; 
        Optional<OtpTable> option = otp.findByEmail(email) ; 
        if(option.isEmpty()) {
            return ResponseEntity.badRequest().body(jsonResponse("error", "Otp Verification failed! Try again", null)) ;
        }

        OtpTable otpRecord = option.get() ; 
        if(!otpRecord.getGeneratedOtp().equals(otpGenerated)) {
            return ResponseEntity.badRequest().body(jsonResponse("error", "Otp Not matched", null)) ; 
        }

        if(otpRecord.getExpiryTime().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body(jsonResponse("error", "Time expired. Try again with new OTP", null)) ; 
        }

        // OTP valid
        Optional<User> optionUser = ujpa.findByEmail(email) ; 
        String roles = optionUser.get().getRoles() ; 
        String token = jwt.generateToken(email, roles, optionUser.get().getId()) ; 
        return ResponseEntity.ok(jsonResponse("message", "Verification successful", token)) ; 
    }

    public ResponseEntity<Map<String,Object>> EmailVerificationStatus(OtpVerifyDTO request) {
        ResponseEntity<Map<String,Object>> verificationResult = verifyOtp(request);
        Map<String,Object> body = verificationResult.getBody();
        if(body != null && "Verification successful".equals(body.get("message"))) {
            Optional<User> option = ujpa.findByEmail(request.getEmail()) ; 
            User user = option.get() ;
            ujpa.save(user) ; 
            return ResponseEntity.ok(jsonResponse("message", "Verification done!!", null)) ; 
        }
        return verificationResult;
    }
}