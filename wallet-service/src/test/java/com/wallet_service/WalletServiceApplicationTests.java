package com.wallet_service;

import java.util.*;

import com.wallet_service.DTO.CampResponseDTO;
import static org.mockito.Mockito.any; // correct
import com.wallet_service.DTO.EventMoneyDTO;
import com.wallet_service.JPA.*;
import com.wallet_service.Service.IdempotencyService;
import com.wallet_service.Service.LedgerService;
import com.wallet_service.Service.NotificationService;
import com.wallet_service.Service.TransactionService;
import com.wallet_service.Service.WalletServiceCampaign;
import com.wallet_service.UserRequsetInterface.AdminRequestInterface;
import com.wallet_service.UserRequsetInterface.UserRequestInterface;
import com.wallet_service.config.RabbitConfig;
import com.wallet_service.entity.*;
import com.wallet_service.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WalletServiceCampaignTest {

    @InjectMocks
    WalletServiceCampaign walletServiceCampaign;

    @Mock
    LedgerJpa ledgerJpa;
    @Mock
    TransactionJpa transactionJpa;
    @Mock
    WalletJpa walletJpa;
    @Mock
    LedgerService ledgerService;
    @Mock
    TransactionService transactionService;
    @Mock
    NotificationService notificationService;
    @Mock
    AdminRequestInterface adminRequestInterface;
    @Mock
    UserRequestInterface userRequestInterface;
    @Mock
    EventRecordJpa eventRecordJpa;
    @Mock
    IdempotencyService idempotencyService;
    @Mock
    RabbitConfig rabbitConfig;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testUtilizeEvent_Bonus_Success() {
        EventMoneyDTO dto = new EventMoneyDTO();
        dto.setId(1L);
        dto.setFromUser("123");
        dto.setToUser("456");
        dto.setAmount(100.0);
        dto.setEmail("email@test.com");
        dto.setKey("event1");

        CampResponseDTO camp = new CampResponseDTO();
        camp.setEndDate(LocalDateTime.now().plusDays(1));
        camp.setRewardType(RewardType.BONUS);
        camp.setBonus(2.0);
        camp.setMinAmountRule(50.0);

        Wallet sender = new Wallet();
        sender.setId(10L);
        sender.setTotalBalance(500.0);
        sender.setWalletStaus(WalletStatus.ACTIVE);

        Wallet receiver = new Wallet();
        receiver.setId(20L);
        receiver.setTotalBalance(200.0);
        receiver.setWalletStaus(WalletStatus.ACTIVE);

        when(adminRequestInterface.getResponseCampaign(1L)).thenReturn(camp);
        when(userRequestInterface.getIdByPhoneNumber("123")).thenReturn(1L);
        when(userRequestInterface.getIdByPhoneNumber("456")).thenReturn(2L);
        when(walletJpa.findByUserId(anyLong())).thenReturn(Optional.of(sender));
        when(walletJpa.findByUserId(2L)).thenReturn(Optional.of(receiver));
        when(idempotencyService.find("event1")).thenReturn(Optional.empty());
        doNothing().when(idempotencyService).save(any(Idempotency.class));
        when(ledgerService.countAndSumTotalTransaction(1L, 100.0)).thenReturn(true);
        when(transactionJpa.save(any())).thenAnswer(i -> i.getArgument(0));
        when(ledgerJpa.save(any())).thenAnswer(i -> i.getArgument(0));
        when(walletJpa.save(any())).thenAnswer(i -> i.getArgument(0));
        when(eventRecordJpa.findByUserIdAndCampId(1L, 1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = walletServiceCampaign.utilizeEvent(dto);

        assertEquals("message", ((java.util.Map<?, ?>) response.getBody()).get("status"));
        verify(notificationService, times(1)).sendNotification(any());
    }

}