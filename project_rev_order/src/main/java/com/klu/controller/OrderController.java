package com.klu.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.client.ProductClient;
import com.klu.dto.OrderRequest;
import com.klu.dto.ProductResponse;
import com.klu.entity.Order;
import com.klu.repository.OrderRepository;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    public OrderController(
            OrderRepository orderRepository,
            ProductClient productClient) {

        this.orderRepository = orderRepository;
        this.productClient = productClient;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestHeader("X-Authenticated-User") String username,
            @RequestBody OrderRequest request) {

        ProductResponse product =
                productClient.getProduct(request.getProductId());

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        double totalPrice =
                product.getPrice() * request.getQuantity();

        Order order = new Order(
                username,
                product.getProductname(),
                request.getQuantity(),
                totalPrice,
                "CREATED"
        );

        return ResponseEntity.ok(
                orderRepository.save(order)
        );
    }
    @GetMapping
    public ResponseEntity<List<Order>> getOrders(
            @RequestHeader("X-Authenticated-User") String username) {

        return ResponseEntity.ok(
                orderRepository.findByUsername(username)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(
            @RequestHeader("X-Authenticated-User") String username,
            @PathVariable Long id) {

        return orderRepository.findById(id)
                .filter(order ->
                        order.getUsername().equals(username))
                .<ResponseEntity<?>>map(
                        ResponseEntity::ok
                )
                .orElseGet(
                        () -> ResponseEntity.notFound().build()
                );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(
            @RequestHeader("X-Authenticated-User") String username,
            @PathVariable Long id) {

        return orderRepository.findById(id)
                .filter(order ->
                        order.getUsername().equals(username))
                .map(order -> {
                    orderRepository.delete(order);

                    return ResponseEntity.ok(
                            "Order deleted successfully"
                    );
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }
}