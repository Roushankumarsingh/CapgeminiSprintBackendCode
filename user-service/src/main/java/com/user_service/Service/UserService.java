package com.user_service.Service;

import org.springframework.security.core.Authentication ;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import com.cloudinary.Cloudinary;
import com.user_service.AdminService.AdminRequestInterface;
import com.user_service.DTO.AcceptOrRejectDTO;
import com.user_service.DTO.CampRequestDTO;
import com.user_service.DTO.CampTransactionWallet;
import com.user_service.DTO.EmailVerifyDTO;
import com.user_service.DTO.LoginRequestDTO;
import com.user_service.DTO.LoginRequestPhoneDTO;
import com.user_service.DTO.NotificationDTO;
import com.user_service.DTO.OtpSendPhoneDTO;
import com.user_service.DTO.SignupRequestDTO;
import com.user_service.DTO.TopUpDTO;
import com.user_service.DTO.TransferMoneyDTO;
import com.user_service.DTO.UpdateEmail;
import com.user_service.DTO.UpdateNameAddress;
import com.user_service.DTO.UpdatePassword;
import com.user_service.DTO.UpdatePhone;
import com.user_service.DTO.WalletInfo;
import com.user_service.Security.UserDetail;
import com.user_service.UserRepo.UserJpa;
import com.user_service.UserRepo.UserKycJpa;
import com.user_service.WalletService.WalletRequestInterface;
import com.user_service.entity.User;
import com.user_service.entity.UserKyc;
import com.user_service.enums.FileType;
import com.user_service.enums.kycStatus;

import java.io.IOException;
import java.util.*;

@Service
public class UserService {

    private final Cloudinary cloudinaryConf;
    private final UserKycJpa ukj ; 
    private final WalletRequestInterface wri ; 
    private final AdminRequestInterface ari ; 
    private final NotificationService ns;
    private final UserJpa ujpa ;
    private final CloudinaryService cloudService;
    private final AuthenticationManager authenticationManager ;
    private final PasswordEncoder passwordEncoder;
    private final OtpService os ;
    public OtpPhoneService phoneService ; 

    public UserService(UserJpa ujpa , OtpService os , OtpPhoneService phoneService , PasswordEncoder passwordEncoder 
            , AuthenticationManager authenticationManager , CloudinaryService cloudService , WalletRequestInterface wri
            , Cloudinary cloudinaryConf , NotificationService ns , AdminRequestInterface ari , UserKycJpa ukj ) {
        this.ujpa = ujpa ; 
        this.ari = ari;
        this.ukj = ukj ;
        this.ns = ns ;
        this.os = os ;
        this.phoneService = phoneService ;
        this.passwordEncoder = passwordEncoder ;
        this.authenticationManager = authenticationManager;
        this.wri = wri ;
        this.cloudService = cloudService ;
        this.cloudinaryConf = cloudinaryConf;
    }
    
    public ResponseEntity<Map<String,Object>> addUser(SignupRequestDTO sign) {
        Optional<User> option = ujpa.findByEmail(sign.getEmail()) ; 
        if(option.isPresent()) {
            return ResponseEntity.badRequest().body(jsonResponse("error", "Already Present", null)) ; 
        }
        User user = new User() ; 
        user.setAddress(sign.getAddress());
        user.setEmail(sign.getEmail());
        user.setStatus(kycStatus.NOT_SUBMITTED);
        user.setName(sign.getName()); 
        String userPassword = passwordEncoder.encode(sign.getPassword()) ; 
        user.setPassword(userPassword);
        user.setPhone(sign.getPhone());
        user.setRoles("USER");  // by default it will be the user 
        ujpa.save(user) ;
        NotificationDTO dto = new NotificationDTO() ; 
        dto.setEmail(sign.getEmail());
        dto.setBody("Signup Successful! Please Login with the credentials");
        dto.setSubject("Signup Alert");
        ns.sendNotification(dto); 
        return ResponseEntity.ok(jsonResponse("message", "added", null)) ; 
    }

    public Map<String, Object> jsonResponse(String status, String message, Object data) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }

    // get user 
    @Cacheable(value = "getUserById" , key = "#id")
    public User getUserById(Long id) {
        Optional<User> option = ujpa.findById(id) ; 
        if(option.isPresent()) {
            return option.get() ; 
        }
        return null ;  // user is not there 
    }

    // update password
    public ResponseEntity<Map<String,Object>> changePassword(UpdatePassword pass) {
        Long id = pass.getId() ; 
        Optional<User> option  = ujpa.findById(id) ; 
        if(option.isEmpty()) {
            return ResponseEntity.badRequest().body(jsonResponse("error" , "data not found" , null)) ; 
        }
        User user = option.get() ; 
        if(passwordEncoder.matches(pass.getOldPassword(), user.getPassword())  ) {
            user.setPassword(passwordEncoder.encode(pass.getNewPassword()));
            ujpa.save(user) ; 
            return ResponseEntity.ok(jsonResponse("message" , "Saved" , null)) ; 
        }
        else {
            return ResponseEntity.badRequest().body(jsonResponse("error" , "Password doesn't match" , null)) ; 
        }
    }

    public ResponseEntity<Map<String,Object>> changeEmail(UpdateEmail dto) {
        Optional<User> option  = ujpa.findByEmail(dto.getEmail()) ; 
        if(option.isEmpty()) {
            return ResponseEntity.badRequest().body(jsonResponse("error", "The email doesn't exist", null)) ; 
        }
        else {
            User user = option.get() ; 
            user.setEmail(dto.getNewEmail());
            ujpa.save(user) ;
            return ResponseEntity.ok(jsonResponse("message", "Saved", null)) ; 
        }
    }

    public ResponseEntity<Map<String,Object>> changeNameAndAddress(UpdateNameAddress dto) {
        Long id = dto.getId() ; 
        User user = ujpa.findById(id).orElseThrow(() -> new RuntimeException("USer not found with this id " + id)) ;
        user.setAddress(dto.getAddress());
        user.setName(dto.getName());
        ujpa.save(user) ; 
        return ResponseEntity.ok(jsonResponse("message", "Updated", null)) ; 
    }

   
    public ResponseEntity<Map<String,Object>> changePhoneNumber(UpdatePhone dto) {
        String phone = dto.getPhone() ; 
        User user = ujpa.findByPhone(phone).orElseThrow(() -> new RuntimeException("User not found with this phone number" + phone)) ;
        user.setPhone(dto.getNewPhoneNumber());
        ujpa.save(user) ; 
        return ResponseEntity.ok(jsonResponse("message", "Updated", null)) ; 
    }

    @Cacheable(value = "get_all_user")
    public List<User> getAll(){
    	System.out.println("Fetchign the data from the database");
        return ujpa.findAll() ; 
    }

    
    @CacheEvict(value = "user_delete" , key = "#id")
    public ResponseEntity<Map<String,Object>> deleteById(Long id) {
        Optional<User> option = ujpa.findById(id) ; 
        if(option.isPresent()) {
            ujpa.delete(option.get()) ;
            return ResponseEntity.ok(jsonResponse("message", "deleted", null)) ; 
        }
        return ResponseEntity.badRequest().body(jsonResponse("error", "not found", null)) ; 
    }

    // login with email
    public ResponseEntity<Map<String,Object>> loggedIn(LoginRequestDTO request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
                        ) ; 
            UserDetail userDetail = (UserDetail) authentication.getPrincipal() ;
            User user = userDetail.getUser() ; 
            String otp = os.generateOtp(user.getEmail()) ; 
            return ResponseEntity.ok(jsonResponse("message", otp, null)) ; 
        }
        catch(BadCredentialsException e) { 
            return ResponseEntity.badRequest().body(jsonResponse("error", "Credentials are not correct", null)) ; 
        }
        catch(Exception e) {
            return ResponseEntity.status(500).body(jsonResponse("error", "There is an error in the code", null)) ; 
        }
    }

    // login with phone
    public ResponseEntity<Map<String,Object>> loggedInWithPhone(LoginRequestPhoneDTO request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getPhone(), request.getPassword()) 
                    ) ; 
            UserDetail userDetail = (UserDetail) authentication.getPrincipal() ; 
            OtpSendPhoneDTO objects = new OtpSendPhoneDTO() ; 
            objects.setPhone(request.getPhone());
            return phoneService.sendOtpToPhone(objects) ; 
        }
        catch(BadCredentialsException e) {
            return ResponseEntity.badRequest().body(jsonResponse("error", "Fill the correct credentials", null)) ; 
        }
        catch(Exception e) {
            return ResponseEntity.status(500).body(jsonResponse("error", "There is an error in the code", null)) ; 
        }
    }
    
    @Cacheable(value = "user_profile" ) 
    public ResponseEntity<Map<String,Object>> getProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication() ; 
        UserDetail userDetail = (UserDetail)auth.getPrincipal() ; 
        User user = userDetail.getUser() ; 
        System.out.println(user);
        return ResponseEntity.ok(jsonResponse("message", "Success", user)) ; 
    }

    @Transactional
    public ResponseEntity<Map<String,Object>> uploadFile(Long id , MultipartFile file , String fileNumber , FileType type) throws IOException {
        Optional<UserKyc> option = ukj.findByUserId(id) ; 
        String urlFile = cloudService.uploadFile(file) ;
        User user = ujpa.findById(id).orElseThrow(() -> new RuntimeException("User not found")) ;
        user.setStatus(kycStatus.PENDING); // it will be pending
        if(option.isPresent()) {
            UserKyc kyc = option.get() ;
            kyc.setFileUrl(urlFile) ; 
            ukj.save(kyc) ;  // update the user kyc also
            ujpa.save(user) ; // update user also
        }
        else {
            UserKyc kyc = new UserKyc() ; 
            kyc.setUserId(id);
            kyc.setStatus(kycStatus.PENDING);
            kyc.setFileUrl(urlFile);
            kyc.setFileNumber(fileNumber);
            kyc.setUpload(type);
            ukj.save(kyc) ; 
            ujpa.save(user) ;
        }
        return ResponseEntity.ok(jsonResponse("message", "Uploaded", null)) ; 
    }

    @Cacheable(value = "getProfile_Link" , key = "#id")
    public ResponseEntity<Map<String,Object>> getFileLink(Long id) {
        UserKyc kyc = ukj.findByUserId(id).orElseThrow(() -> new RuntimeException("This user has no kyc")) ;
        return ResponseEntity.ok(jsonResponse("message", "Success", kyc.getFileUrl())) ; 
    }

    
    @Transactional
    public List<UserKyc> getAllUserWithPendingKyc(){
        return ukj.findAllPendingKyc(kycStatus.PENDING) ;
    }
    
    @Cacheable(value = "getidbyphone" ,  key = "#userPhone")
    public Long getIdByPhone(String userPhone) {
    	Optional<User> option = ujpa.findByPhone(userPhone) ; 
    	if(option.isPresent()) {
    		return option.get().getId() ; 
    	}
    	throw new RuntimeException("User phone is not found") ; 
    }
    
    public ResponseEntity<Map<String,Object>> updateReason(Long id , AcceptOrRejectDTO dto) {
        User user = ujpa.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        UserKyc kyc = ukj.findByUserId(id).orElseThrow(() -> new RuntimeException("Kyc not found")) ;
        if(dto.isFlag()) {
            user.setStatus(kycStatus.APPROVED);
            kyc.setStatus(kycStatus.APPROVED);
            kyc.setReason(dto.getReason());
            ukj.save(kyc) ; 
            ujpa.save(user) ; 
           return wri.createWallet(id) ; 
        }
        else {
            kyc.setStatus(kycStatus.PENDING);
            kyc.setReason(dto.getReason());
            user.setStatus(kycStatus.PENDING);
            ukj.save(kyc) ; 
            ujpa.save(user) ; 
            return ResponseEntity.ok(jsonResponse("message", "Reason updated", null)) ; 
        }
    }

    public ResponseEntity<Map<String,Object>> getHiiFromWallet() {
        String message = wri.getHelloFromWallet() ; 
        return ResponseEntity.ok(jsonResponse("message", message, null)) ; 
    }

    @Cacheable(value = "get_wallet_from_id" , key = "#id" )
    public WalletInfo getWalletInfoFromWallet(Long id) {
        return wri.getWalletFromWallet(id) ; 
    }

    public ResponseEntity<Map<String,Object>> transferMoeny(TransferMoneyDTO dto) {
       return wri.transferMoney(dto) ; 
    }

    public ResponseEntity<Map<String,Object>> topUpMoeny(TopUpDTO dto) {
        return  wri.topUpTransaction(dto) ; 
    }

    public ResponseEntity<Map<String,Object>> withdrawMoney(TopUpDTO dto) {
        return  wri.cashbackTransaction(dto) ; 
    }

    public CampRequestDTO getCampRequest(Long id){
        return ari.getResponseCampaign(id) ;
    }

    public List<CampRequestDTO> getAllCampaign(){
        return ari.getAllCompaign() ;
    }

}