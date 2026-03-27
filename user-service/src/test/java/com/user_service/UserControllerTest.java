package com.user_service;

import com.user_service.Controller.UserController;
import com.user_service.DTO.*;
import com.user_service.Service.UserKycService;
import com.user_service.Service.UserService;
import com.user_service.entity.User;
import com.user_service.entity.UserKyc;
import com.user_service.enums.FileType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserKycService userKycService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // -------------------- addUser --------------------
    @Test
    void testAddUser() {
        SignupRequestDTO signupDTO = new SignupRequestDTO();
        Map<String,Object> mockResponse = Map.of("status","success");

        when(userService.addUser(signupDTO)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = userController.addUser(signupDTO);
        assertEquals(mockResponse, response.getBody());
        verify(userService).addUser(signupDTO);
    }

    // -------------------- updateEmail --------------------
    @Test
    void testUpdateEmail() {
        UpdateEmail dto = new UpdateEmail();
        Map<String,Object> mockResponse = Map.of("status","success");

        when(userService.changeEmail(dto)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = userController.updateEmail(dto);
        assertEquals(mockResponse, response.getBody());
        verify(userService).changeEmail(dto);
    }

    // -------------------- getUser --------------------
    @Test
    void testGetUser() {
        User user = new User();
        user.setId(1L);

        when(userService.getUserById(1L)).thenReturn(user);

        User response = userController.getUser(1L);
        assertEquals(user, response);
        verify(userService).getUserById(1L);
    }

    // -------------------- getAllUser --------------------
    @Test
    void testGetAllUser() {
        List<User> users = List.of(new User(), new User());
        when(userService.getAll()).thenReturn(users);

        List<User> response = userController.getAllUser();
        assertEquals(users, response);
        verify(userService).getAll();
    }

    // -------------------- deleteById --------------------
    @Test
    void testDeleteById() {
        Map<String,Object> mockResponse = Map.of("status","deleted");
        when(userService.deleteById(1L)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = userController.deleteById(1L);
        assertEquals(mockResponse, response.getBody());
        verify(userService).deleteById(1L);
    }

    // -------------------- changeProfilePicture --------------------
    @Test
    void testChangeProfilePicture() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        Map<String,Object> mockResponse = Map.of("status","saved");
        when(userKycService.changeProfilePicture(1L, file)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = userController.changeProfilePicture(1L, file);
        assertEquals(mockResponse, response.getBody());
        verify(userKycService).changeProfilePicture(1L, file);
    }

    // -------------------- uploadFile --------------------
    @Test
    void testUploadFile() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        Map<String,Object> mockResponse = Map.of("status","uploaded");

        when(userService.uploadFile(1L, file, "1", FileType.ADHAAR)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = userController.uploadFile(1L, file, "1", FileType.ADHAAR);
        assertEquals(mockResponse, response.getBody());
        verify(userService).uploadFile(1L, file, "1", FileType.ADHAAR);
    }

    // -------------------- getFileLink --------------------
    @Test
    void testGetFileLink() {
        Map<String,Object> mockResponse = Map.of("link","url");
        when(userService.getFileLink(1L)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = userController.getFileLink(1L);
        assertEquals(mockResponse, response.getBody());
        verify(userService).getFileLink(1L);
    }

    // -------------------- getAllUserWithPendingKYC --------------------
    @Test
    void testGetAllUserWithPendingKYC() {
        List<UserKyc> mockList = List.of(new UserKyc(), new UserKyc());
        when(userService.getAllUserWithPendingKyc()).thenReturn(mockList);

        List<UserKyc> response = userController.getAllUserWithPendingKYC();
        assertEquals(mockList, response);
        verify(userService).getAllUserWithPendingKyc();
    }

    // -------------------- updateReasonFromAdmin --------------------
    @Test
    void testUpdateReasonFromAdmin() {
        AcceptOrRejectDTO dto = new AcceptOrRejectDTO();
        Map<String,Object> mockResponse = Map.of("status","updated");

        when(userService.updateReason(1L, dto)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String,Object>> response = userController.updateReasonFromAdmin(1L, dto);
        assertEquals(mockResponse, response.getBody());
        verify(userService).updateReason(1L, dto);
    }

    // -------------------- logout --------------------
    @Test
    void testLogout() {
        String response = userController.logout();
        assertEquals("Logged out successfully", response);
    }

    // -------------------- wallet related methods can be similarly tested --------------------
}