package com.user_service ;

import com.user_service.DTO.*;
import com.user_service.Security.UserDetail;
import com.user_service.Service.CloudinaryService;
import com.user_service.Service.NotificationService;
import com.user_service.Service.OtpPhoneService;
import com.user_service.Service.OtpService;
import com.user_service.Service.UserService;
import com.user_service.UserRepo.UserJpa;
import com.user_service.UserRepo.UserKycJpa;
import com.user_service.WalletService.WalletRequestInterface;
import com.user_service.AdminService.AdminRequestInterface;
import com.user_service.entity.User;
import com.user_service.entity.UserKyc;
import com.user_service.enums.kycStatus;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.user_service.enums.FileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserJpa userJpa;

    @Mock
    private UserKycJpa userKycJpa;

    @Mock
    private WalletRequestInterface walletRequestInterface;

    @Mock
    private AdminRequestInterface adminRequestInterface;

    @Mock
    private NotificationService notificationService;

    @Mock
    private CloudinaryService cloudinaryService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private OtpService otpService;

    @Mock
    private OtpPhoneService otpPhoneService;

    @Mock
    private MultipartFile multipartFile;

    @Mock
    private Authentication authentication;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAddUser_Success() {
        SignupRequestDTO dto = new SignupRequestDTO();
        dto.setEmail("test@example.com");
        dto.setName("John");
        dto.setPassword("pass123");
        dto.setPhone("1234567890");
        dto.setAddress("Address");

        when(userJpa.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPass");

        ResponseEntity<Map<String, Object>> response = userService.addUser(dto);

        assertEquals("added", response.getBody().get("message"));
        verify(userJpa).save(any(User.class));
        verify(notificationService).sendNotification(any(NotificationDTO.class));
    }

    @Test
    void testAddUser_AlreadyExists() {
        SignupRequestDTO dto = new SignupRequestDTO();
        dto.setEmail("test@example.com");

        when(userJpa.findByEmail(dto.getEmail())).thenReturn(Optional.of(new User()));

        ResponseEntity<Map<String, Object>> response = userService.addUser(dto);

        assertEquals("Already Present", response.getBody().get("message"));
        verify(userJpa, never()).save(any(User.class));
    }

    @Test
    void testGetUserById_Found() {
        User user = new User();
        user.setId(1L);
        when(userJpa.findById(1L)).thenReturn(Optional.of(user));
        Map<String, Object> walletResponse = new HashMap<>();
        walletResponse.put("status", "success");
        walletResponse.put("message", "Wallet created");
        walletResponse.put("data", null);

        when(walletRequestInterface.createWallet(1L))
                .thenReturn(ResponseEntity.ok(walletResponse));

        User result = userService.getUserById(1L);
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void testGetUserById_NotFound() {
        when(userJpa.findById(1L)).thenReturn(Optional.empty());
        User result = userService.getUserById(1L);
        assertNull(result);
    }

    @Test
    void testChangePassword_Success() {
        User user = new User();
        user.setPassword("encodedOldPass");
        UpdatePassword dto = new UpdatePassword();
        dto.setId(1L);
        dto.setOldPassword("oldPass");
        dto.setNewPassword("newPass");

        when(userJpa.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOldPass")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");

        ResponseEntity<Map<String, Object>> response = userService.changePassword(dto);
        assertEquals("Saved", response.getBody().get("message"));
        verify(userJpa).save(user);
    }

    @Test
    void testChangePassword_WrongOldPassword() {
        User user = new User();
        user.setPassword("encodedOldPass");
        UpdatePassword dto = new UpdatePassword();
        dto.setId(1L);
        dto.setOldPassword("wrongPass");
        dto.setNewPassword("newPass");

        when(userJpa.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPass", "encodedOldPass")).thenReturn(false);

        ResponseEntity<Map<String, Object>> response = userService.changePassword(dto);
        assertEquals("Password doesn't match", response.getBody().get("message"));
        verify(userJpa, never()).save(user);
    }

    @Test
    void testChangeEmail_Success() {
        User user = new User();
        user.setEmail("old@example.com");

        UpdateEmail dto = new UpdateEmail();
        dto.setEmail("old@example.com");
        dto.setNewEmail("new@example.com");

        when(userJpa.findByEmail("old@example.com")).thenReturn(Optional.of(user));

        ResponseEntity<Map<String, Object>> response = userService.changeEmail(dto);
        assertEquals("Saved", response.getBody().get("message"));
        verify(userJpa).save(user);
        assertEquals("new@example.com", user.getEmail());
    }

    @Test
    void testChangeEmail_NotFound() {
        UpdateEmail dto = new UpdateEmail();
        dto.setEmail("unknown@example.com");
        dto.setNewEmail("new@example.com");

        when(userJpa.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        ResponseEntity<Map<String, Object>> response = userService.changeEmail(dto);
        assertEquals("The email doesn't exist", response.getBody().get("message"));
        verify(userJpa, never()).save(any());
    }

    @Test
    void testChangeNameAndAddress_Success() {
        User user = new User();
        user.setId(1L);
        when(userJpa.findById(1L)).thenReturn(Optional.of(user));

        UpdateNameAddress dto = new UpdateNameAddress();
        dto.setId(1L);
        dto.setName("NewName");
        dto.setAddress("NewAddress");

        ResponseEntity<Map<String, Object>> response = userService.changeNameAndAddress(dto);
        assertEquals("Updated", response.getBody().get("message"));
        assertEquals("NewName", user.getName());
        assertEquals("NewAddress", user.getAddress());
        verify(userJpa).save(user);
    }

    @Test
    void testChangePhoneNumber_Success() {
        User user = new User();
        user.setPhone("1234567890");
        when(userJpa.findByPhone("1234567890")).thenReturn(Optional.of(user));

        UpdatePhone dto = new UpdatePhone();
        dto.setPhone("1234567890");
        dto.setNewPhoneNumber("0987654321");

        ResponseEntity<Map<String,Object>> response = userService.changePhoneNumber(dto);
        assertEquals("Updated", response.getBody().get("message"));
        assertEquals("0987654321", user.getPhone());
        verify(userJpa).save(user);
    }

    @Test
    void testDeleteById_Success() {
        User user = new User();
        when(userJpa.findById(1L)).thenReturn(Optional.of(user));

        ResponseEntity<Map<String,Object>> response = userService.deleteById(1L);
        assertEquals("deleted", response.getBody().get("message"));
        verify(userJpa).delete(user);
    }

    @Test
    void testDeleteById_NotFound() {
        when(userJpa.findById(1L)).thenReturn(Optional.empty());
        ResponseEntity<Map<String,Object>> response = userService.deleteById(1L);
        assertEquals("not found", response.getBody().get("message"));
        verify(userJpa, never()).delete(any());
    }

    @Test
    void testUploadFile_NewKyc() throws IOException {
        Long userId = 1L;
        User user = new User();
        user.setStatus(kycStatus.NOT_SUBMITTED);
        when(userJpa.findById(userId)).thenReturn(Optional.of(user));
        when(userKycJpa.findByUserId(userId)).thenReturn(Optional.empty());
        when(cloudinaryService.uploadFile(multipartFile)).thenReturn("urlFile");

        ResponseEntity<Map<String,Object>> response = userService.uploadFile(userId, multipartFile, "123", FileType.ADHAAR);
        assertEquals("Uploaded", response.getBody().get("message"));
        verify(userJpa).save(user);
        verify(userKycJpa).save(any(UserKyc.class));
    }

    @Test
    void testGetAllUsers() {
        List<User> users = Arrays.asList(new User(), new User());
        when(userJpa.findAll()).thenReturn(users);
        List<User> result = userService.getAll();
        assertEquals(2, result.size());
    }

    @Test
    void testGetFileLink() {
        UserKyc kyc = new UserKyc();
        kyc.setFileUrl("fileUrl");
        when(userKycJpa.findByUserId(1L)).thenReturn(Optional.of(kyc));

        ResponseEntity<Map<String,Object>> response = userService.getFileLink(1L);
        assertEquals("fileUrl", response.getBody().get("data"));
    }

    // Wallet methods (mocked)
    @Test
    void testTransferMoney() {
        TransferMoneyDTO dto = new TransferMoneyDTO();
        when(walletRequestInterface.transferMoney(dto)).thenReturn(ResponseEntity.ok().build());
        ResponseEntity<Map<String,Object>> response = userService.transferMoeny(dto);
        assertNotNull(response);
    }

    @Test
    void testTopUpMoney() {
        TopUpDTO dto = new TopUpDTO();
        when(walletRequestInterface.topUpTransaction(dto)).thenReturn(ResponseEntity.ok().build());
        ResponseEntity<Map<String,Object>> response = userService.topUpMoeny(dto);
        assertNotNull(response);
    }

    @Test
    void testWithdrawMoney() {
        TopUpDTO dto = new TopUpDTO();
        when(walletRequestInterface.cashbackTransaction(dto)).thenReturn(ResponseEntity.ok().build());
        ResponseEntity<Map<String,Object>> response = userService.withdrawMoney(dto);
        assertNotNull(response);
    }

    @Test
    void testGetCampRequest() {
        CampRequestDTO dto = new CampRequestDTO();
        when(adminRequestInterface.getResponseCampaign(1L)).thenReturn(dto);
        CampRequestDTO result = userService.getCampRequest(1L);
        assertNotNull(result);
    }

    @Test
    void testGetAllCampaign() {
        List<CampRequestDTO> list = Arrays.asList(new CampRequestDTO(), new CampRequestDTO());
        when(adminRequestInterface.getAllCompaign()).thenReturn(list);
        List<CampRequestDTO> result = userService.getAllCampaign();
        assertEquals(2, result.size());
    }
    
    @Test
    void testLoggedIn_Success() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("test@example.com");
        dto.setPassword("pass123");

        User user = new User();
        user.setEmail("test@example.com");

        UserDetail userDetail = mock(UserDetail.class);
        when(userDetail.getUser()).thenReturn(user);

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userDetail);

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(otpService.generateOtp("test@example.com")).thenReturn("123456");

        ResponseEntity<Map<String, Object>> response = userService.loggedIn(dto);
        assertEquals("123456", response.getBody().get("message"));
    }

    @Test
    void testLoggedIn_BadCredentials() {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail("wrong@example.com");
        dto.setPassword("wrong");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        ResponseEntity<Map<String, Object>> response = userService.loggedIn(dto);
        assertEquals("Credentials are not correct", response.getBody().get("message"));
    }

    @Test
    void testLoggedInWithPhone_Success() {
        LoginRequestPhoneDTO dto = new LoginRequestPhoneDTO();
        dto.setPhone("9876543210");
        dto.setPassword("pass123");

        // Mock Authentication and UserDetail
        Authentication authentication = mock(Authentication.class);
        UserDetail userDetail = mock(UserDetail.class);
        when(userDetail.getUser()).thenReturn(new User());
        when(authentication.getPrincipal()).thenReturn(userDetail);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);

        
        Map<String, Object> otpResponse = new HashMap<>();
        otpResponse.put("status", "success");
        otpResponse.put("message", "otp sent");
        otpResponse.put("data", null);

        when(otpPhoneService.sendOtpToPhone(any(OtpSendPhoneDTO.class)))
            .thenReturn(ResponseEntity.ok(otpResponse));

        ResponseEntity<Map<String, Object>> response = userService.loggedInWithPhone(dto);

        assertEquals("otp sent", response.getBody().get("message"));
    }
    
    @Test
    void testLoggedInWithPhone_BadCredentials() {
        LoginRequestPhoneDTO dto = new LoginRequestPhoneDTO();
        dto.setPhone("1234567890");
        dto.setPassword("wrong");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        ResponseEntity<Map<String, Object>> response = userService.loggedInWithPhone(dto);
        assertEquals("Fill the correct credentials", response.getBody().get("message"));
    }

    @Test
    void testGetProfile_Success() {
        User user = new User();
        user.setName("John");

        UserDetail userDetail = mock(UserDetail.class);
        when(userDetail.getUser()).thenReturn(user);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.getPrincipal()).thenReturn(userDetail);

        ResponseEntity<Map<String, Object>> response = userService.getProfile();
        assertEquals("Success", response.getBody().get("message"));
        assertEquals(user, response.getBody().get("data"));
    }
    
    @Test
    void testUpdateReason_Approved() {
        // User
        User user = new User();
        user.setId(1L);
        user.setStatus(kycStatus.PENDING);

        // UserKyc
        UserKyc kyc = new UserKyc();
        kyc.setUserId(1L);
        kyc.setStatus(kycStatus.PENDING);

        // DTO
        AcceptOrRejectDTO dto = new AcceptOrRejectDTO();
        dto.setFlag(true);
        dto.setReason("Approved");

        // Mock userJpa & userKycJpa
        when(userJpa.findById(1L)).thenReturn(Optional.of(user));
        when(userKycJpa.findByUserId(1L)).thenReturn(Optional.of(kyc));

        // Mock walletRequestInterface
        Map<String, Object> walletResponse = new HashMap<>();
        walletResponse.put("status", "success");
        walletResponse.put("message", "Wallet created");
        walletResponse.put("data", null);

        when(walletRequestInterface.createWallet(1L)).thenReturn(ResponseEntity.ok(walletResponse));

        ResponseEntity<Map<String, Object>> response = userService.updateReason(1L, dto);

        assertEquals("Wallet created", response.getBody().get("message"));
        assertEquals(kycStatus.APPROVED, user.getStatus());
        assertEquals(kycStatus.APPROVED, kyc.getStatus());
        verify(userJpa).save(user);
        verify(userKycJpa).save(kyc);
    }

    @Test
    void testUpdateReason_Rejected() {
        User user = new User();
        user.setStatus(kycStatus.PENDING);

        UserKyc kyc = new UserKyc();
        kyc.setStatus(kycStatus.PENDING);

        AcceptOrRejectDTO dto = new AcceptOrRejectDTO();
        dto.setFlag(false);
        dto.setReason("Needs correction");

        when(userJpa.findById(1L)).thenReturn(Optional.of(user));
        when(userKycJpa.findByUserId(1L)).thenReturn(Optional.of(kyc));

        ResponseEntity<Map<String, Object>> response = userService.updateReason(1L, dto);
        assertEquals("Reason updated", response.getBody().get("message"));
        assertEquals(kycStatus.PENDING, user.getStatus());
        assertEquals(kycStatus.PENDING, kyc.getStatus());
        verify(userJpa).save(user);
        verify(userKycJpa).save(kyc);
    }

    @Test
    void testGetAllUserWithPendingKyc() {
        List<UserKyc> pendingList = Arrays.asList(new UserKyc(), new UserKyc());
        when(userKycJpa.findAllPendingKyc(kycStatus.PENDING)).thenReturn(pendingList);

        List<UserKyc> result = userService.getAllUserWithPendingKyc();
        assertEquals(2, result.size());
    }

    // Add more tests for loggedIn, loggedInWithPhone, getProfile, updateReason if needed
}