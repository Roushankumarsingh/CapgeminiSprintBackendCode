package com.wallet_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

import com.wallet_service.JPA.TransactionJpa;
import com.wallet_service.Service.TransactionService;
import com.wallet_service.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class TransactionServiceTest {

    @Mock
    private TransactionJpa transactionJpa;

    @InjectMocks
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckDailyTopUpLimit_UnderLimit() {
        Long userId = 1L;
        double amount = 1000.0;

        LocalDateTime start = java.time.LocalDate.now().atStartOfDay();
        LocalDateTime end = java.time.LocalDate.now().atTime(23, 59, 59);

        // Mocking totalTopUpAmount to return less than daily limit
        when(transactionJpa.totalTopUpAmount(userId, start, end, TransactionType.TOPUP))
                .thenReturn(2000.0);

        boolean result = transactionService.checkDailyTopUpLimit(userId, amount);

        assertTrue(result);  // total 2000 + 1000 < DAILY_TOPUP (3000)
    }

    @Test
    void testCheckDailyTopUpLimit_ExceedsLimit() {
        Long userId = 1L;
        double amount = 2000.0;

        // total already 4000, adding 2000 exceeds limit 5000
        when(transactionJpa.totalTopUpAmount(
                eq(userId),
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                eq(TransactionType.TOPUP)
        )).thenReturn(4000.0);

        boolean result = transactionService.checkDailyTopUpLimit(userId, amount);

        assertFalse(result);  // now it will pass
    }
}