package com.klu.service;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import com.klu.entity.Inventory;
import com.klu.repo.InventoryRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
class InventoryServiceTest {
    private InventoryRepo repository;
    private InventoryService service;
    @BeforeEach void setUp() { repository = mock(InventoryRepo.class); service = new InventoryService(repository); }
    @Test void reduceStockDecreasesAvailableStock() {
        Inventory inventory = new Inventory(5L, 10);
        when(repository.findByProductIdForUpdate(5L)).thenReturn(Optional.of(inventory));
        when(repository.save(inventory)).thenReturn(inventory);
        assertEquals(7, service.reduceStock(5L, 3).getAvailableStock());
    }
    @Test void addStockIncreasesAvailableStock() {
        Inventory inventory = new Inventory(5L, 7);
        when(repository.findByProductIdForUpdate(5L)).thenReturn(Optional.of(inventory));
        when(repository.save(inventory)).thenReturn(inventory);
        assertEquals(12, service.addStock(5L, 5).getAvailableStock());
    }
    @Test void reduceStockRejectsInsufficientStock() {
        Inventory inventory = new Inventory(5L, 2);
        when(repository.findByProductIdForUpdate(5L)).thenReturn(Optional.of(inventory));
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> service.reduceStock(5L, 3));
        verify(repository, never()).save(any());
    }
}
