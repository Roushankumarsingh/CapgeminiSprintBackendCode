package com.wallet_service;

import com.wallet_service.Controller.WalletController;
import com.wallet_service.DTO.*;
import com.wallet_service.Service.WalletService;
import com.wallet_service.Service.WalletServiceCampaign;
import com.wallet_service.entity.Wallet;
import com.wallet_service.enums.WalletStatus;
import com.wallet_service.enums.WalletTier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WalletControllerTest {

    @Mock
    private WalletService walletService;

    @Mock
    private WalletServiceCampaign walletServiceCampaign;

    @InjectMocks
    private WalletController walletController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --------------------- CREATE WALLET ---------------------
    @Test
    void testCreateWallet() {
        Long userId = 1L;
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("success", true);

        when(walletService.createWallet(userId)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = walletController.createWallet(userId);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("success"));
        verify(walletService, times(1)).createWallet(userId);
    }

    // --------------------- SIMPLE GET MAPPINGS ---------------------
    @Test
    void testGetHiiAdmin() {
        String response = walletController.getHiiAdmin();
        assertEquals("Admin Hello", response);
    }

    @Test
    void testGetHi() {
        String response = walletController.getHi();
        assertEquals("Hello from the wallet service", response);
    }

    // --------------------- TRANSFER MONEY ---------------------
    @Test
    void testTransferMoney() {
        TransferMoneyDTO dto = new TransferMoneyDTO();
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("success", true);

        when(walletService.transferMoney(dto)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = walletController.transferMoney(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("success"));
        verify(walletService, times(1)).transferMoney(dto);
    }

    // --------------------- TOPUP TRANSACTION ---------------------
    @Test
    void testTopUpTransaction() {
        TopUpDTO dto = new TopUpDTO();
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("topup", true);

        when(walletService.topUp(dto)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = walletController.topUpTransaction(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("topup"));
        verify(walletService, times(1)).topUp(dto);
    }

    // --------------------- CASHBACK TRANSACTION ---------------------
    @Test
    void testCashbackTransaction() {
        TopUpDTO dto = new TopUpDTO();
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("cashback", true);

        when(walletService.cashbackReedm(dto)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = walletController.cashbackTransaction(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("cashback"));
        verify(walletService, times(1)).cashbackReedm(dto);
    }

    // --------------------- GET WALLET INFO ---------------------
    @Test
    void testGetWalletFromUser() {
        Long userId = 1L;
        WalletInfo walletInfo = new WalletInfo();
        walletInfo.setTotalBalance(100.0);
        walletInfo.setWalletStaus(WalletStatus.ACTIVE);

        when(walletService.getWalletInfo(userId)).thenReturn(walletInfo);

        WalletInfo response = walletController.getWalletFromUser(userId);

        assertEquals(100.0, response.getTotalBalance());
        assertEquals(WalletStatus.ACTIVE, response.getWalletStaus());
        verify(walletService, times(1)).getWalletInfo(userId);
    }

    // --------------------- BLOCK WALLET ---------------------
    @Test
    void testBlackListBlockWallet() {
        Long walletId = 1L;
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("blocked", true);

        when(walletService.blockWalletByAdmin(walletId)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = walletController.blackListBlockWallet(walletId);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("blocked"));
        verify(walletService, times(1)).blockWalletByAdmin(walletId);
    }

    // --------------------- ACTIVATE WALLET ---------------------
    @Test
    void testActiveBackWallet() {
        Long walletId = 1L;
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("active", true);

        when(walletService.activeBackBlockedWallet(walletId)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = walletController.activeBackWallet(walletId);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("active"));
        verify(walletService, times(1)).activeBackBlockedWallet(walletId);
    }

    // --------------------- GET CAMPAIGN ---------------------
    @Test
    void testGetCampaignId() {
        Long campaignId = 10L;
        CampResponseDTO dto = new CampResponseDTO();
        dto.setBonus(5.0);

        when(walletServiceCampaign.getCampaignDetail(campaignId)).thenReturn(dto);

        CampResponseDTO response = walletController.getCampaignId(campaignId);

        assertEquals(5.0, response.getBonus());
        verify(walletServiceCampaign, times(1)).getCampaignDetail(campaignId);
    }

    // --------------------- UTILIZE EVENT ---------------------
    @Test
    void testUseEvent() {
        EventMoneyDTO dto = new EventMoneyDTO();
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("eventUsed", true);

        when(walletServiceCampaign.utilizeEvent(dto)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = walletController.useEvent(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("eventUsed"));
        verify(walletServiceCampaign, times(1)).utilizeEvent(dto);
    }
}