package com.ekvira.medical.repository;

import com.ekvira.medical.model.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, Long> {
    List<SalaryRecord> findByEmployeeId(Long employeeId);
    List<SalaryRecord> findByEmployeeIdOrderByIdDesc(Long employeeId);
    Optional<SalaryRecord> findByEmployeeIdAndMonth(Long employeeId, String month);
    List<SalaryRecord> findAllByOrderByIdDesc();
}
