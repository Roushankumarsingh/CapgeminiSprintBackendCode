package com.wallet_service;

import static org.mockito.Mockito.*;

import com.wallet_service.DTO.NotificationDTO;
import com.wallet_service.Service.NotificationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

class NotificationServiceTest {

    private NotificationService notificationService;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        notificationService = new NotificationService(rabbitTemplate);
    }

    @Test
    void testSendNotification() {
        // Prepare a sample NotificationDTO
        NotificationDTO dto = new NotificationDTO();
        dto.setEmail("test@example.com");
        dto.setSubject("Test Subject");
        dto.setBody("Test Body");

        // Call the service
        notificationService.sendNotification(dto);

        // Verify that convertAndSend was called exactly once with expected parameters
        verify(rabbitTemplate, times(1)).convertAndSend(
                "DIRECT_EXCHANGE",
                "routing_key",
                dto
        );
    }
}
