package com.klu.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.klu.dto.ProductResponse;
import com.klu.dto.ProductServiceResponse;

@Component
public class ProductClient {

    private final RestTemplate restTemplate;

    public ProductClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ProductResponse getProduct(Long productId) {

        ProductServiceResponse response =
                restTemplate.getForObject(
                        "http://localhost:8082/products/" + productId,
                        ProductServiceResponse.class
                );

        if (response == null) {
            return null;
        }

        return response.getProduct();
    }
}