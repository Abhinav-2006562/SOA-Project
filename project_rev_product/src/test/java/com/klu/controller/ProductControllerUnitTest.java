package com.klu.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import com.klu.entity.Product;
import com.klu.repo.ProductRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

class ProductControllerUnitTest {
    private ProductRepo repository;
    private ProductController controller;

    @BeforeEach
    void setUp() {
        repository = mock(ProductRepo.class);
        controller = new ProductController(repository);
        ReflectionTestUtils.setField(controller, "port", "8082");
    }

    @Test
    void getAllProductsReturnsServiceDetails() {
        when(repository.findAll()).thenReturn(List.of(new Product("Book", 120.0)));
        var result = controller.getAllProducts();
        assertEquals("Product Service", result.get("service"));
        assertEquals("8082", result.get("instancePort"));
        assertEquals(1, ((List<?>) result.get("products")).size());
    }

    @Test
    void getProductReturnsProductWhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Product("Book", 120.0)));
        ResponseEntity<?> response = controller.getProduct(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getProductReturnsNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, controller.getProduct(99L).getStatusCode());
    }

    @Test
    void addProductSavesProduct() {
        Product product = new Product("Book", 120.0);
        when(repository.save(product)).thenReturn(product);
        assertSame(product, controller.addProduct(product));
        verify(repository).save(product);
    }

    @Test
    void updateProductChangesExistingProduct() {
        Product existing = new Product("Old", 10.0);
        Product update = new Product("New", 25.0);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        ResponseEntity<?> response = controller.updateProduct(1L, update);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("New", existing.getProductname());
        assertEquals(25.0, existing.getPrice());
    }

    @Test
    void deleteProductReturnsNotFoundWhenMissing() {
        when(repository.existsById(7L)).thenReturn(false);
        assertEquals(HttpStatus.NOT_FOUND, controller.deleteProduct(7L).getStatusCode());
        verify(repository, never()).deleteById(anyLong());
    }
}
