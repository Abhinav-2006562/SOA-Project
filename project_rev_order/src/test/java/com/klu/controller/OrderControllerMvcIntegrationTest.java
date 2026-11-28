package com.klu.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.klu.client.ProductClient;
import com.klu.dto.ProductResponse;
import com.klu.entity.Order;
import com.klu.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class OrderControllerMvcIntegrationTest {
    private OrderRepository orderRepository;
    private ProductClient productClient;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        productClient = mock(ProductClient.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new OrderController(orderRepository, productClient)).build();
    }

    @Test
    void createOrderEndpointCalculatesAndPersistsOrder() throws Exception {
        ProductResponse product = new ProductResponse();
        product.setId(2L);
        product.setProductname("Pen");
        product.setPrice(10.0);
        when(productClient.getProduct(2L)).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/orders")
                .header("X-Authenticated-User", "harika")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":2,\"quantity\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("harika"))
                .andExpect(jsonPath("$.product").value("Pen"))
                .andExpect(jsonPath("$.price").value(40.0));
    }

    @Test
    void createOrderEndpointReturnsNotFoundForUnknownProduct() throws Exception {
        when(productClient.getProduct(404L)).thenReturn(null);
        mockMvc.perform(post("/orders")
                .header("X-Authenticated-User", "harika")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":404,\"quantity\":1}"))
                .andExpect(status().isNotFound());
    }
}
