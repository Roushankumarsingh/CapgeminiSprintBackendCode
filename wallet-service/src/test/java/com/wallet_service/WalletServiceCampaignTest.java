//package com.wallet_service;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//import static org.junit.jupiter.api.Assertions.*;
//
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.Optional;
//
//import com.wallet_service.DTO.CampResponseDTO;
//import com.wallet_service.DTO.EventMoneyDTO;
//import com.wallet_service.DTO.NotificationDTO;
//import com.wallet_service.JPA.EventRecordJpa;
//import com.wallet_service.JPA.LedgerJpa;
//import com.wallet_service.JPA.TransactionJpa;
//import com.wallet_service.JPA.WalletJpa;
//import com.wallet_service.Service.IdempotencyService;
//import com.wallet_service.Service.LedgerService;
//import com.wallet_service.Service.NotificationService;
//import com.wallet_service.Service.TransactionService;
//import com.wallet_service.Service.WalletServiceCampaign;
//import com.wallet_service.UserRequsetInterface.AdminRequestInterface;
//import com.wallet_service.entity.EventRecord;
//import com.wallet_service.entity.Idempotency;
//import com.wallet_service.entity.LedgerEntry;
//import com.wallet_service.entity.Transactions;
//import com.wallet_service.entity.Wallet;
//import com.wallet_service.enums.LedgerType;
//import com.wallet_service.enums.RewardType;
//import com.wallet_service.enums.TransactionType;
//import com.wallet_service.enums.WalletStatus;
//import com.wallet_service.enums.WalletTier;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.*;
//import org.springframework.http.ResponseEntity;
//
//public class WalletServiceCampaignTest {
//
//    @InjectMocks
//    private WalletServiceCampaign walletServiceCampaign;
//
//    @Mock
//    private LedgerJpa ledgerJpa;
//
//    @Mock
//    private TransactionJpa transactionJpa;
//
//    @Mock
//    private WalletJpa walletJpa;
//
//    @Mock
//    private LedgerService ledgerService;
//
//    @Mock
//    private TransactionService transactionService;
//
//    @Mock
//    private IdempotencyService idempotencyService;
//
//    @Mock
//    private NotificationService notificationService;
//
//    @Mock
//    private AdminRequestInterface adminRequestInterface;
//
//    @Mock
//    private EventRecordJpa eventRecordJpa;
//
//    @Mock
//    private com.wallet_service.config.RabbitConfig rabbitConfig;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//    }
//
//    @Test
//    void testGetCampaignDetail() {
//        CampResponseDTO mockCampaign = new CampResponseDTO();
//        mockCampaign.setId(1L);
//
//        when(adminRequestInterface.getResponseCampaign(1L)).thenReturn(mockCampaign);
//
//        CampResponseDTO result = walletServiceCampaign.getCampaignDetail(1L);
//
//        assertNotNull(result);
//        assertEquals(1L, result.getId());
//        verify(adminRequestInterface).getResponseCampaign(1L);
//    }
//
//    @Test
//    void testUtilizeEvent_DateExpired() {
//        EventMoneyDTO dto = new EventMoneyDTO();
//        dto.setId(1L);
//
//        CampResponseDTO camp = new CampResponseDTO();
//        camp.setEndDate(LocalDateTime.now().minusDays(1)); // expired
//        when(adminRequestInterface.getResponseCampaign(1L)).thenReturn(camp);
//
//        ResponseEntity<?> response = walletServiceCampaign.utilizeEvent(dto);
//        assertEquals(400, response.getStatusCodeValue());
//        assertTrue(response.getBody().toString().contains("Date expired"));
//    }
//
//    @Test
//    void testUtilizeEvent_Idempotent() {
//        // Prepare DTO
//        EventMoneyDTO dto = new EventMoneyDTO();
//        dto.setId(1L);
//        dto.setKey("unique-key");
//        dto.setFromUser(1L);
//        dto.setToUser(2L);
//        dto.setAmount(100.0);
//        dto.setEmail("test@example.com");
//
//        // Prepare campaign
//        CampResponseDTO camp = new CampResponseDTO();
//        camp.setEndDate(LocalDateTime.now().plusDays(1)); // Not expired
//        camp.setTimes(1);
//        camp.setRewardType(RewardType.BONUS); // Must set for BONUS branch
//        camp.setBonus(1.0);
//        camp.setMinAmountRule(10.0);
//
//        when(adminRequestInterface.getResponseCampaign(1L)).thenReturn(camp);
//
//        // Mock idempotency to simulate "already exists"
//        Idempotency idempotency = new Idempotency();
//        idempotency.setResponse("Already processed");
//        when(idempotencyService.find("unique-key")).thenReturn(Optional.of(idempotency));
//
//        // Call service
//        ResponseEntity<?> response = walletServiceCampaign.utilizeEvent(dto);
//
//        // Assert 200 and response message
//        assertEquals(200, response.getStatusCodeValue());
//        Map<String, Object> body = (Map<String, Object>) response.getBody();
//        assertEquals("Already processed", body.get("message"));
//    }
//
//    @Test
//    void testUtilizeEvent_SuccessfulBonusTransfer() {
//        // Prepare input DTO
//        EventMoneyDTO dto = new EventMoneyDTO();
//        dto.setId(1L);
//        dto.setFromUser(1L);
//        dto.setToUser(2L);
//        dto.setAmount(100.0);
//        dto.setEmail("test@example.com");
//        dto.setKey("unique-key");
//
//        // Prepare campaign
//        CampResponseDTO camp = new CampResponseDTO();
//        camp.setEndDate(LocalDateTime.now().plusDays(1));
//        camp.setRewardType(RewardType.BONUS);
//        camp.setTimes(1);
//        camp.setBonus(1.0);
//        camp.setMinAmountRule(50.0);
//
//        // Prepare wallets
//        Wallet sender = new Wallet();
//        sender.setId(10L);
//        sender.setWalletStaus(WalletStatus.ACTIVE);
//        sender.setTotalBalance(200.0);
//        sender.setRewardPoints(0.0);
//        sender.setTotalRewardPoint(0.0);
//        sender.setTier(WalletTier.SILVER);
//
//        Wallet receiver = new Wallet();
//        receiver.setId(20L);
//        receiver.setWalletStaus(WalletStatus.ACTIVE);
//        receiver.setTotalBalance(50.0);
//
//        // Mock service calls
//        when(adminRequestInterface.getResponseCampaign(1L)).thenReturn(camp);
//        when(idempotencyService.find("unique-key")).thenReturn(Optional.empty());
//        doNothing().when(idempotencyService).save(any(Idempotency.class));
//
//        when(walletJpa.findByUserId(1L)).thenReturn(Optional.of(sender));
//        when(walletJpa.findByUserId(2L)).thenReturn(Optional.of(receiver));
//
//        when(ledgerService.countAndSumTotalTransaction(1L, 100.0)).thenReturn(true);
//
//        // Transactions and Ledger
//        Transactions savedTransaction = new Transactions();
//        savedTransaction.setId(100L);
//        when(transactionJpa.save(any(Transactions.class))).thenReturn(savedTransaction);
//
//        when(ledgerJpa.save(any(LedgerEntry.class))).thenAnswer(i -> i.getArgument(0));
//
//        // Void methods
//        when(walletJpa.save(any(Wallet.class))).thenAnswer(i -> i.getArgument(0));
//        doNothing().when(notificationService).sendNotification(any(NotificationDTO.class));
//        when(eventRecordJpa.save(any(EventRecord.class))).thenAnswer(i -> i.getArgument(0));
//
//        // Call the service
//        ResponseEntity<?> response = walletServiceCampaign.utilizeEvent(dto);
//
//        // Validate response
//        assertEquals(200, response.getStatusCodeValue());
//        assertTrue(response.getBody().toString().contains("Congrats"));
//
//        // Optional: validate wallet balances updated
//        assertEquals(100.0, sender.getTotalBalance());
//        assertEquals(150.0, receiver.getTotalBalance());
//
//        // Optional: validate reward points
//        assertTrue(sender.getRewardPoints() > 0);
//        assertTrue(sender.getTotalRewardPoint() > 0);
//    }
//}