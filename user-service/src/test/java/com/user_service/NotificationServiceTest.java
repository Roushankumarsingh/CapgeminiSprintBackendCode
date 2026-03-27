package com.user_service;

import com.user_service.DTO.NotificationDTO;
import com.user_service.Service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSendNotification_CallsRabbitTemplate() {
        // Arrange
        NotificationDTO dto = new NotificationDTO();
        dto.setBody("Test message");
        dto.setEmail("user@example.com");

        // Act
        notificationService.sendNotification(dto);

        // Assert
        ArgumentCaptor<NotificationDTO> captor = ArgumentCaptor.forClass(NotificationDTO.class);
        verify(rabbitTemplate, times(1)).convertAndSend(
                eq("DIRECT_EXCHANGE"),
                eq("routing_key"),
                captor.capture()
        );

        NotificationDTO sentDto = captor.getValue();
        assertEquals("Test message", sentDto.getBody());
        assertEquals("user@example.com", sentDto.getEmail());
    }
}
