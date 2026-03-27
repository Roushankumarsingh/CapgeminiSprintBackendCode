package com.user_service;

import com.user_service.Service.CloudinaryService;
import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CloudinaryServiceTest {

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    @InjectMocks
    private CloudinaryService cloudinaryService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testUploadFile_Success() throws Exception {
        // Mock MultipartFile
        MultipartFile file = mock(MultipartFile.class);
        byte[] fileBytes = "dummy content".getBytes();
        when(file.getBytes()).thenReturn(fileBytes);

        // Mock Cloudinary uploader
        when(cloudinary.uploader()).thenReturn(uploader);

        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("secure_url", "https://cloudinary.com/fakeimage.jpg");

        when(uploader.upload(eq(fileBytes), anyMap())).thenReturn(mockResponse);

        // Call service
        String resultUrl = cloudinaryService.uploadFile(file);

        // Assertions
        assertEquals("https://cloudinary.com/fakeimage.jpg", resultUrl);

        // Verify uploader was called
        verify(uploader, times(1)).upload(eq(fileBytes), anyMap());
    }

    @Test
    void testUploadFile_ThrowsException() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getBytes()).thenThrow(new RuntimeException("I/O error"));

        when(cloudinary.uploader()).thenReturn(uploader);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            cloudinaryService.uploadFile(file);
        });

        assertTrue(exception.getMessage().contains("File upload failed"));
    }
}