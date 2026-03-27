package com.user_service;


import com.user_service.Service.CloudinaryService;
import com.user_service.Service.UserKycService;
import com.user_service.UserRepo.UserJpa;
import com.user_service.UserRepo.UserKycJpa;
import com.user_service.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserKycServiceTest {

    @Mock
    private UserJpa userJpa;

    @Mock
    private CloudinaryService cloudService;

    @Mock
    private UserKycJpa userKycJpa;

    @InjectMocks
    private UserKycService userKycService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testChangeProfilePicture_Success() {
        Long userId = 1L;
        MultipartFile file = mock(MultipartFile.class);

        User user = new User();
        user.setId(userId);

        // Mock repository and cloud upload
        when(userJpa.findById(userId)).thenReturn(Optional.of(user));
        when(cloudService.uploadFile(file)).thenReturn("https://cloudinary.com/fakeprofile.jpg");

        ResponseEntity<Map<String, Object>> response = userKycService.changeProfilePicture(userId, file);

        // Cast body for assertions
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("saved", body.get("message"));

        // Verify that profile URL was updated and user saved
        assertEquals("https://cloudinary.com/fakeprofile.jpg", user.getProfilePhoto());
        verify(userJpa, times(1)).save(user);
        verify(cloudService, times(1)).uploadFile(file);
    }

    @Test
    void testChangeProfilePicture_UserNotFound() {
        Long userId = 99L;
        MultipartFile file = mock(MultipartFile.class);

        // User not found scenario
        when(userJpa.findById(userId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userKycService.changeProfilePicture(userId, file)
        );

        assertEquals("User not found", exception.getMessage());

        // Verify cloudService.uploadFile and save were never called
        verify(cloudService, never()).uploadFile(any());
        verify(userJpa, never()).save(any());
    }
}
