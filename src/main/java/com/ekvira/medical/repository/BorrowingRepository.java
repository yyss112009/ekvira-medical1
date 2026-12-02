package com.ekvira.medical.repository;

import com.ekvira.medical.model.Borrowing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    List<Borrowing> findAllByOrderByIdDesc();
    List<Borrowing> findByStatusOrderByIdDesc(String status);
    List<Borrowing> findByCustomerNameIgnoreCaseOrderByIdDesc(String customerName);

    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM Borrowing b WHERE b.status <> 'Paid'")
    Double sumTotalUnpaidAmount();
}
