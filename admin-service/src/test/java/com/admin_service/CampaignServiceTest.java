package com.admin_service;

import com.admin_service.DTO.CampDTO;
import com.admin_service.DTO.CampResponseDTO;
import com.admin_service.JPA.CampainJpa;
import com.admin_service.Service.CampaignService;
import com.admin_service.entity.Campaign;
import com.admin_service.enums.RewardType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CampaignServiceTest {

    @Mock
    private CampainJpa campainJpa;

    @InjectMocks
    private CampaignService campaignService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --------------------- CREATE CAMPAIGN ---------------------
    @Test
    void testCreateCampaign() {
        CampDTO dto = new CampDTO();
        dto.setName("Test Campaign");
        dto.setDescription("Description");
        dto.setStartDate(LocalDateTime.now());
        dto.setEndDate(LocalDateTime.now().plusDays(5));
        dto.setTimes(2);
        dto.setReward(RewardType.CASHBACK);
        dto.setCashback(100);
        dto.setBonus(50.0);
        dto.setMinAmount(200.0);

        ResponseEntity<Map<String,Object>> response = campaignService.createCampaign(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Created", response.getBody().get("message"));
        verify(campainJpa, times(1)).save(any(Campaign.class));
    }

    // --------------------- GET ALL CAMPAIGN ---------------------
    @Test
    void testGetAllCampaign() {
        Campaign c1 = new Campaign();
        c1.setId(1L);
        c1.setName("Campaign1");
        c1.setTimes(2);
        c1.setRewardType(RewardType.CASHBACK);
        c1.setCashback(50);
        c1.setBonus(10.0);
        c1.setStartDate(LocalDateTime.now());
        c1.setEnd(LocalDateTime.now().plusDays(2));
        c1.setMinAmountRule(100.0);

        List<Campaign> mockList = Arrays.asList(c1);
        when(campainJpa.findAll()).thenReturn(mockList);

        List<CampResponseDTO> result = campaignService.getAllCampaign();

        assertEquals(1, result.size());
        assertEquals("Campaign1", result.get(0).getName());
        assertEquals(RewardType.CASHBACK, result.get(0).getRewardType());
        verify(campainJpa, times(1)).findAll();
    }

    // --------------------- GET CAMPAIGN BY ID ---------------------
    @Test
    void testGetCampaignById_Found() {
        Long id = 1L;
        Campaign c = new Campaign();
        c.setId(id);
        c.setName("Campaign1");
        c.setTimes(3);
        c.setRewardType(RewardType.CASHBACK);

        when(campainJpa.findById(id)).thenReturn(Optional.of(c));

        CampResponseDTO result = campaignService.getCampaginById(id);

        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Campaign1", result.getName());
        verify(campainJpa, times(1)).findById(id);
    }

    @Test
    void testGetCampaignById_NotFound() {
        Long id = 1L;
        when(campainJpa.findById(id)).thenReturn(Optional.empty());

        CampResponseDTO result = campaignService.getCampaginById(id);

        assertNull(result);
        verify(campainJpa, times(1)).findById(id);
    }

    // --------------------- DELETE CAMPAIGN ---------------------
    @Test
    void testDeleteCampaign_Found() {
        Long id = 1L;
        Campaign c = new Campaign();
        c.setId(id);

        when(campainJpa.findById(id)).thenReturn(Optional.of(c));

        ResponseEntity<Map<String,Object>> response = campaignService.deleteCampaign(id);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Deleted", response.getBody().get("message"));
        verify(campainJpa, times(1)).delete(c);
    }

    @Test
    void testDeleteCampaign_NotFound() {
        Long id = 1L;
        when(campainJpa.findById(id)).thenReturn(Optional.empty());

        ResponseEntity<Map<String,Object>> response = campaignService.deleteCampaign(id);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Campaign not found", response.getBody().get("message"));
        verify(campainJpa, never()).delete(any());
    }
}