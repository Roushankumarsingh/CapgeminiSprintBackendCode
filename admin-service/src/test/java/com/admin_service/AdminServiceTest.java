package com.admin_service;

import com.admin_service.DTO.AcceptOrRejectDTO;
import com.admin_service.DTO.UserDTO;
import com.admin_service.Service.AdminService;
import com.admin_service.UserInfo.UserRequestInterface;
import com.admin_service.UserInfo.WalletRequestInterface;
import com.admin_service.global.GlobalComponent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminServiceTest {

    @Mock
    private UserRequestInterface userRequestInterface;

    @Mock
    private WalletRequestInterface walletRequestInterface;

    @Mock
    private GlobalComponent globalComponent;

    @InjectMocks
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --------------------- getAllUser ---------------------
    @Test
    void testGetAllUser() {
        List<UserDTO> mockUsers = new ArrayList<>();
        UserDTO user1 = new UserDTO();
        user1.setId(1L);
        user1.setRoles("USER");
        mockUsers.add(user1);

        when(globalComponent.getToken()).thenReturn("mock-token");
        when(userRequestInterface.getAllUser()).thenReturn(mockUsers);

        List<UserDTO> result = adminService.getAllUser();

        assertEquals(1, result.size());
        assertEquals("USER", result.get(0).getRoles());
        verify(globalComponent, times(1)).getToken();
        verify(userRequestInterface, times(1)).getAllUser();
    }

    // --------------------- getAllPendingUser ---------------------
    @Test
    void testGetAllPendingUser() {
        List<UserDTO> pendingUsers = new ArrayList<>();
        UserDTO pending1 = new UserDTO();
        pending1.setId(2L);
        pending1.setRoles("USER");
        pendingUsers.add(pending1);

        when(userRequestInterface.getAllPendingUser()).thenReturn(pendingUsers);

        List<UserDTO> result = adminService.getAllPendingUser();

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getId());
        verify(userRequestInterface, times(1)).getAllPendingUser();
    }

    // --------------------- updateReason ---------------------
    @Test
    void testUpdateReason() {
        Long userId = 1L;
        AcceptOrRejectDTO dto = new AcceptOrRejectDTO();
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("updated", true);

        when(userRequestInterface.updateReason(userId, dto))
                .thenReturn(ResponseEntity.ok(responseMap));

        ResponseEntity<Map<String, Object>> response = adminService.updateReason(userId, dto);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("updated"));
        verify(userRequestInterface, times(1)).updateReason(userId, dto);
    }
}