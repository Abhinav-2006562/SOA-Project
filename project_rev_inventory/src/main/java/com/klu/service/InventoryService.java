package com.klu.service;
import java.util.List;
import com.klu.entity.Inventory;
import com.klu.repo.InventoryRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class InventoryService {
    private final InventoryRepo repository;
    public InventoryService(InventoryRepo repository) { this.repository = repository; }
    public List<Inventory> getAllInventory() { return repository.findAll(); }
    public Inventory getInventory(Long productId) {
        return repository.findByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory not found for product"));
    }
    public Inventory addInventory(Inventory inventory) {
        validateQuantity(inventory.getAvailableStock());
        if (repository.findByProductId(inventory.getProductId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inventory already exists for product");
        }
        return repository.save(inventory);
    }
    @Transactional
    public Inventory reduceStock(Long productId, Integer quantity) {
        validateQuantity(quantity);
        Inventory inventory = findLockedInventory(productId);
        if (inventory.getAvailableStock() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock available");
        }
        inventory.setAvailableStock(inventory.getAvailableStock() - quantity);
        return repository.save(inventory);
    }
    @Transactional
    public Inventory addStock(Long productId, Integer quantity) {
        validateQuantity(quantity);
        Inventory inventory = findLockedInventory(productId);
        inventory.setAvailableStock(inventory.getAvailableStock() + quantity);
        return repository.save(inventory);
    }
    private Inventory findLockedInventory(Long productId) {
        return repository.findByProductIdForUpdate(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory not found for product"));
    }
    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
        }
    }
}
