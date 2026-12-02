package com.ekvira.medical.repository;

import com.ekvira.medical.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByMedicineNameContainingIgnoreCaseOrderByMedicineNameAsc(String name);

    List<Stock> findByQuantityLessThanEqualOrderByQuantityAsc(Integer threshold);

    long countByQuantityLessThanEqual(Integer threshold);

    Optional<Stock> findFirstByMedicineNameAndBatchNumber(String medicineName, String batchNumber);

    List<Stock> findAllByOrderByMedicineNameAsc();

    @Query("SELECT s FROM Stock s WHERE s.quantity > 0 ORDER BY s.medicineName ASC")
    List<Stock> findAvailableStock();
}
