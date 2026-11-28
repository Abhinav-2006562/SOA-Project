package com.klu.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.klu.entity.Product;
import com.klu.repo.ProductRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ProductControllerMvcIntegrationTest {
    private ProductRepo repository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        repository = mock(ProductRepo.class);
        ProductController controller = new ProductController(repository);
        ReflectionTestUtils.setField(controller, "port", "8082");
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void postProductsEndpointSavesProduct() throws Exception {
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productname\":\"Book\",\"price\":120.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productname").value("Book"))
                .andExpect(jsonPath("$.price").value(120.0));
    }

    @Test
    void getProductEndpointReturnsNotFound() throws Exception {
        when(repository.findById(404L)).thenReturn(java.util.Optional.empty());
        mockMvc.perform(get("/products/404")).andExpect(status().isNotFound());
    }
}
