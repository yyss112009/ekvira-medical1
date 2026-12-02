package com.ekvira.medical.service;

import com.ekvira.medical.dto.StockBatchDto;
import com.ekvira.medical.model.Stock;
import com.ekvira.medical.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class StockService {

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private com.ekvira.medical.repository.ShortListItemRepository shortListItemRepository;

    public List<Stock> getAllStock() {
        return stockRepository.findAllByOrderByMedicineNameAsc();
    }

    public List<Stock> searchStock(String query) {
        if (query == null || query.trim().isEmpty()) {
            return stockRepository.findAllByOrderByMedicineNameAsc();
        }
        return stockRepository.findByMedicineNameContainingIgnoreCaseOrderByMedicineNameAsc(query.trim());
    }

    public List<Stock> getLowStockItems() {
        return stockRepository.findByQuantityLessThanEqualOrderByQuantityAsc(3);
    }

    public long getLowStockCount() {
        return stockRepository.countByQuantityLessThanEqual(3);
    }

    public void checkAndAutoAddToShortList(Stock stock) {
        if (stock == null || stock.getQuantity() == null) return;
        if (stock.getQuantity() <= 3) {
            String medName = stock.getMedicineName();
            if (medName != null && !medName.isBlank()) {
                boolean alreadyInShortList = shortListItemRepository.existsByItemNameIgnoreCaseAndStatusIn(
                        medName.trim(), java.util.Arrays.asList("Pending", "Accepted"));
                if (!alreadyInShortList) {
                    com.ekvira.medical.model.ShortListItem item = new com.ekvira.medical.model.ShortListItem(
                            medName.trim(),
                            "Tablet",
                            10
                    );
                    shortListItemRepository.save(item);
                }
            }
        }
    }

    @Transactional
    public void syncAllLowStockToShortList() {
        List<Stock> lowList = stockRepository.findByQuantityLessThanEqualOrderByQuantityAsc(3);
        for (Stock s : lowList) {
            checkAndAutoAddToShortList(s);
        }
    }

    public List<Stock> getAvailableStock() {
        return stockRepository.findAvailableStock();
    }

    @Transactional
    public Stock addOrUpdateStock(String medicineName, String batchNumber, String expiryDate, Integer quantity, Double price) {
        Stock stock;
        Optional<Stock> existing = stockRepository.findFirstByMedicineNameAndBatchNumber(medicineName.trim(), batchNumber.trim());
        if (existing.isPresent()) {
            stock = existing.get();
            stock.setQuantity(stock.getQuantity() + quantity);
            stock.setPrice(price);
            stock.setExpiryDate(expiryDate);
            stock = stockRepository.save(stock);
        } else {
            stock = new Stock(medicineName.trim(), batchNumber.trim(), expiryDate.trim(), quantity, price);
            stock = stockRepository.save(stock);
        }
        checkAndAutoAddToShortList(stock);
        return stock;
    }

    @Transactional
    public List<Stock> saveBatchStock(List<StockBatchDto.StockItemDto> items) {
        List<Stock> savedList = new ArrayList<>();
        if (items != null) {
            for (StockBatchDto.StockItemDto item : items) {
                if (item.getMedicineName() != null && !item.getMedicineName().isBlank()) {
                    Stock stock = addOrUpdateStock(
                            item.getMedicineName(),
                            item.getBatchNumber(),
                            item.getExpiryDate(),
                            item.getQuantity() != null ? item.getQuantity() : 0,
                            item.getPrice() != null ? item.getPrice() : 0.0
                    );
                    savedList.add(stock);
                }
            }
        }
        return savedList;
    }

    @Transactional
    public void deleteStock(Long id) {
        stockRepository.deleteById(id);
    }
}
