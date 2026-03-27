package com.wallet_service;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.wallet_service.JPA.LedgerJpa;
import com.wallet_service.JPA.TransactionJpa;
import com.wallet_service.Service.LedgerService;
import com.wallet_service.enums.LedgerType;
import com.wallet_service.enums.TransactionLimit;
import com.wallet_service.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class LedgerServiceTest {

    @Mock
    private LedgerJpa ledgerJpa;

    @Mock
    private TransactionJpa transactionJpa;

    @InjectMocks
    private LedgerService ledgerService;

    private final Long walletId = 1L;
    private final Long fromUser = 2L;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCountAndSumTotalTransaction_ExceedsTransactionCount() {
        // Mock the total transaction count to exceed the limit
        when(ledgerJpa.countTodayTotalTransaction(eq(walletId), any(LocalDateTime.class), any(LocalDateTime.class), eq(LedgerType.DEBIT)))
        .thenReturn((long) TransactionLimit.MAX_TRANSACTION.getValue() + 1);

        boolean result = ledgerService.countAndSumTotalTransaction(walletId, 100);

        assertFalse(result);
        verify(ledgerJpa, times(1)).countTodayTotalTransaction(anyLong(), any(), any(), any());
        verify(ledgerJpa, never()).sumTodayTotalAmount(anyLong(), any(), any(), any());
    }

    @Test
    void testCountAndSumTotalTransaction_ExceedsDailyAmount() {
        // Mock the transaction count to be below the limit
        when(ledgerJpa.countTodayTotalTransaction(eq(walletId), any(LocalDateTime.class), any(LocalDateTime.class), eq(LedgerType.DEBIT)))
        .thenReturn((long) TransactionLimit.MAX_TRANSACTION.getValue() - 1);

        // Mock the total amount to exceed the daily limit when adding new amount
        when(ledgerJpa.sumTodayTotalAmount(eq(walletId), any(LocalDateTime.class), any(LocalDateTime.class), eq(LedgerType.DEBIT)))
                .thenReturn(TransactionLimit.DAILY_TRANSACTION.getValue() - 50);

        boolean result = ledgerService.countAndSumTotalTransaction(walletId, 100);

        assertFalse(result);
        verify(ledgerJpa, times(1)).countTodayTotalTransaction(anyLong(), any(), any(), any());
        verify(ledgerJpa, times(1)).sumTodayTotalAmount(anyLong(), any(), any(), any());
    }

    @Test
    void testCountAndSumTotalTransaction_WithinLimits() {
        when(ledgerJpa.countTodayTotalTransaction(eq(walletId), any(LocalDateTime.class), any(LocalDateTime.class), eq(LedgerType.DEBIT)))
        .thenReturn((long) TransactionLimit.MAX_TRANSACTION.getValue() - 1);

        when(ledgerJpa.sumTodayTotalAmount(eq(walletId), any(LocalDateTime.class), any(LocalDateTime.class), eq(LedgerType.DEBIT)))
                .thenReturn(TransactionLimit.DAILY_TRANSACTION.getValue() - 200);

        boolean result = ledgerService.countAndSumTotalTransaction(walletId, 100);

        assertTrue(result);
        verify(ledgerJpa, times(1)).countTodayTotalTransaction(anyLong(), any(), any(), any());
        verify(ledgerJpa, times(1)).sumTodayTotalAmount(anyLong(), any(), any(), any());
    }

    @Test
    void testCheckFirstTopUpForPoints_FirstTime() {
        when(transactionJpa.countTotalTopUpFromAccount(fromUser, TransactionType.TOPUP)).thenReturn(0L);

        boolean result = ledgerService.checkFirstTopUpForPoints(fromUser);

        assertTrue(result);
        verify(transactionJpa, times(1)).countTotalTopUpFromAccount(fromUser, TransactionType.TOPUP);
    }

    @Test
    void testCheckFirstTopUpForPoints_NotFirstTime() {
        when(transactionJpa.countTotalTopUpFromAccount(fromUser, TransactionType.TOPUP)).thenReturn(5L);

        boolean result = ledgerService.checkFirstTopUpForPoints(fromUser);

        assertFalse(result);
        verify(transactionJpa, times(1)).countTotalTopUpFromAccount(fromUser, TransactionType.TOPUP);
    }
}