package com.ekvira.medical.controller;

import com.ekvira.medical.dto.StockBatchDto;
import com.ekvira.medical.model.Stock;
import com.ekvira.medical.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock")
public class StockApiController {

    @Autowired
    private StockService stockService;

    @GetMapping
    public ResponseEntity<List<Stock>> getStock(@RequestParam(value = "search", required = false) String search) {
        return ResponseEntity.ok(stockService.searchStock(search));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Stock>> getAvailableStock() {
        return ResponseEntity.ok(stockService.getAvailableStock());
    }

    @GetMapping("/low")
    public ResponseEntity<List<Stock>> getLowStock() {
        return ResponseEntity.ok(stockService.getLowStockItems());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addSingleStock(@RequestBody StockBatchDto.StockItemDto item) {
        if (item.getMedicineName() == null || item.getMedicineName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Medicine name is required"));
        }
        Stock saved = stockService.addOrUpdateStock(
                item.getMedicineName(),
                item.getBatchNumber() != null ? item.getBatchNumber() : "B-101",
                item.getExpiryDate() != null ? item.getExpiryDate() : "12/2027",
                item.getQuantity() != null ? item.getQuantity() : 0,
                item.getPrice() != null ? item.getPrice() : 0.0
        );
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("message", "Medicine added to stock successfully!");
        resp.put("stock", saved);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/batch")
    public ResponseEntity<?> addBatchStock(@RequestBody StockBatchDto batch) {
        if (batch.getItems() == null || batch.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "No items provided in batch"));
        }
        List<Stock> saved = stockService.saveBatchStock(batch.getItems());
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("message", "All " + saved.size() + " medicines saved to stock successfully!");
        resp.put("savedCount", saved.size());
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStock(@PathVariable Long id) {
        stockService.deleteStock(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Stock item deleted successfully"));
    }
}
