package com.ekvira.medical.repository;

import com.ekvira.medical.model.AgencyBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgencyBillRepository extends JpaRepository<AgencyBill, Long> {
    List<AgencyBill> findByAgencyIdOrderByIdDesc(Long agencyId);

    List<AgencyBill> findByStatusOrderByIdDesc(String status);

    long countByStatus(String status);

    long countByAgencyIdAndStatus(Long agencyId, String status);

    @Query("SELECT COUNT(b) FROM AgencyBill b WHERE b.status = 'Pending'")
    long countUpcomingAgencyPayments();

    @Query("SELECT COALESCE(SUM(b.amount), 0.0) FROM AgencyBill b WHERE b.status = 'Pending'")
    Double sumPendingAmount();
}
