package com.klu.controller;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.klu.entity.Inventory;
import com.klu.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
class InventoryControllerMvcIntegrationTest {
    private InventoryService service;
    private MockMvc mockMvc;
    @BeforeEach void setUp() { service = mock(InventoryService.class); InventoryController controller = new InventoryController(service); ReflectionTestUtils.setField(controller, "port", "8086"); mockMvc = MockMvcBuilders.standaloneSetup(controller).build(); }
    @Test void reduceStockEndpointReturnsUpdatedInventory() throws Exception {
        when(service.reduceStock(2L, 3)).thenReturn(new Inventory(2L, 7));
        mockMvc.perform(post("/inventory/2/reduce").contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":3}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.productId").value(2)).andExpect(jsonPath("$.availableStock").value(7));
    }
}
