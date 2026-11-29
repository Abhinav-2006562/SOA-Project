package com.klu.controller;
import java.util.List;
import java.util.Map;
import com.klu.dto.StockRequest;
import com.klu.entity.Inventory;
import com.klu.service.InventoryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService service;
    @Value("${server.port}")
    private String port;
    public InventoryController(InventoryService service) { 
    	this.service = service;
    	}
    @GetMapping
    public Map<String, Object> getAllInventory() {
        List<Inventory> inventory = service.getAllInventory();
        return Map.of("service", "Inventory Service", "instancePort", port, "inventory", inventory);
    }
    @GetMapping("/{productId}")
    public ResponseEntity<?> getInventory(@PathVariable Long productId) {
        try {
            return ResponseEntity.ok(Map.of("service", "Inventory Service", "instancePort", port,
                    "inventory", service.getInventory(productId)));
        } catch (org.springframework.web.server.ResponseStatusException exception) {
            return ResponseEntity.status(exception.getStatusCode()).body(Map.of("message", exception.getReason()));
        }
    }
    @PostMapping
    public Inventory addInventory(@RequestBody Inventory inventory) { return service.addInventory(inventory); }
    @PostMapping("/{productId}/reduce")
    public Inventory reduceStock(@PathVariable Long productId, @RequestBody StockRequest request) {
        return service.reduceStock(productId, request.getQuantity());
    }
    @PostMapping("/{productId}/add")
    public Inventory addStock(@PathVariable Long productId, @RequestBody StockRequest request) {
        return service.addStock(productId, request.getQuantity());
    }
}
