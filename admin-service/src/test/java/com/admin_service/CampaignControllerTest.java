package com.admin_service;


import com.admin_service.Controller.CampaignController;
import com.admin_service.DTO.CampDTO;
import com.admin_service.DTO.CampResponseDTO;
import com.admin_service.Service.CampaignService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CampaignControllerTest {

    @Mock
    private CampaignService campaignService;

    @InjectMocks
    private CampaignController campaignController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --------------------- CREATE CAMPAIGN ---------------------
    @Test
    void testCreateCampaign() {
        CampDTO dto = new CampDTO();
        dto.setName("Test Campaign");
        dto.setStartDate(LocalDateTime.now());
        dto.setEndDate(LocalDateTime.now().plusDays(5));

        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("status", "message");
        mockResponse.put("message", "Created");

        when(campaignService.createCampaign(dto))
                .thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = campaignController.createCampaign(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Created", response.getBody().get("message"));
        verify(campaignService, times(1)).createCampaign(dto);
    }

    // --------------------- GET ALL CAMPAIGNS ---------------------
    @Test
    void testGetAllCampaign() {
        CampResponseDTO camp1 = new CampResponseDTO();
        camp1.setId(1L);
        camp1.setName("Campaign1");

        List<CampResponseDTO> mockList = Arrays.asList(camp1);

        when(campaignService.getAllCampaign()).thenReturn(mockList);

        List<CampResponseDTO> response = campaignController.getAllCompaign();

        assertEquals(1, response.size());
        assertEquals("Campaign1", response.get(0).getName());
        verify(campaignService, times(1)).getAllCampaign();
    }

    // --------------------- GET CAMPAIGN BY ID ---------------------
    @Test
    void testGetResponseCampaign() {
        Long id = 1L;
        CampResponseDTO dto = new CampResponseDTO();
        dto.setId(id);
        dto.setName("Campaign1");

        when(campaignService.getCampaginById(id)).thenReturn(dto);

        CampResponseDTO response = campaignController.getResponseCampaign(id);

        assertNotNull(response);
        assertEquals(id, response.getId());
        assertEquals("Campaign1", response.getName());
        verify(campaignService, times(1)).getCampaginById(id);
    }

    // --------------------- DELETE CAMPAIGN ---------------------
    @Test
    void testDeleteCampaign() {
        Long id = 1L;
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("status", "message");
        mockResponse.put("message", "Deleted");

        when(campaignService.deleteCampaign(id)).thenReturn(ResponseEntity.ok(mockResponse));

        ResponseEntity<Map<String, Object>> response = campaignController.deleteCampaign(id);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Deleted", response.getBody().get("message"));
        verify(campaignService, times(1)).deleteCampaign(id);
    }
}
