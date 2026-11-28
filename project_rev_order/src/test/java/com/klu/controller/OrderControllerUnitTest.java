package com.klu.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.List;

import com.klu.client.ProductClient;
import com.klu.dto.OrderRequest;
import com.klu.dto.ProductResponse;
import com.klu.entity.Order;
import com.klu.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class OrderControllerUnitTest {
    private OrderRepository orderRepository;
    private ProductClient productClient;
    private OrderController controller;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        productClient = mock(ProductClient.class);
        controller = new OrderController(orderRepository, productClient);
    }

    @Test
    void createOrderCalculatesTotalPrice() {
        ProductResponse product = new ProductResponse();
        product.setId(5L);
        product.setProductname("Book");
        product.setPrice(100.0);
        when(productClient.getProduct(5L)).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        OrderRequest request = new OrderRequest();
        request.setProductId(5L);
        request.setQuantity(3);

        ResponseEntity<?> response = controller.createOrder("harika", request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Order saved = (Order) response.getBody();
        assertNotNull(saved);
        assertEquals("harika", saved.getUsername());
        assertEquals("Book", saved.getProduct());
        assertEquals(3, saved.getQuantity());
        assertEquals(300.0, saved.getPrice());
        assertEquals("CREATED", saved.getStatus());
    }

    @Test
    void createOrderReturnsNotFoundWhenProductMissing() {
        when(productClient.getProduct(404L)).thenReturn(null);
        OrderRequest request = new OrderRequest();
        request.setProductId(404L);
        request.setQuantity(1);
        assertEquals(HttpStatus.NOT_FOUND,
                controller.createOrder("harika", request).getStatusCode());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getOrdersReturnsOnlyCurrentUsersOrders() {
        when(orderRepository.findByUsername("harika")).thenReturn(List.of(
                new Order("harika", "Book", 1, 100.0, "CREATED")));
        assertEquals(1, controller.getOrders("harika").getBody().size());
    }

    @Test
    void getOrderDoesNotExposeAnotherUsersOrder() {
        Order otherUserOrder = new Order("other", "Book", 1, 100.0, "CREATED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(otherUserOrder));
        assertEquals(HttpStatus.NOT_FOUND, controller.getOrder("harika", 1L).getStatusCode());
    }

    @Test
    void deleteOrderDeletesOwnedOrder() {
        Order order = new Order("harika", "Book", 1, 100.0, "CREATED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        assertEquals(HttpStatus.OK, controller.deleteOrder("harika", 1L).getStatusCode());
        verify(orderRepository).delete(order);
    }
}
