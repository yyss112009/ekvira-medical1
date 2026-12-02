package com.ekvira.medical.service;

import com.ekvira.medical.model.Attendance;
import com.ekvira.medical.model.Employee;
import com.ekvira.medical.model.SalaryRecord;
import com.ekvira.medical.repository.AttendanceRepository;
import com.ekvira.medical.repository.EmployeeRepository;
import com.ekvira.medical.repository.SalaryRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class SalaryService {

    @Autowired
    private SalaryRecordRepository salaryRecordRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    @Transactional
    public SalaryRecord calculateMonthlySalary(Long employeeId, int year, int month) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));

        YearMonth ym = YearMonth.of(year, month);
        String monthName = ym.format(DateTimeFormatter.ofPattern("MMMM yyyy"));

        int totalDays = ym.lengthOfMonth();
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        long presentCount = attendanceRepository
                .countByEmployeeIdAndAttendanceDateBetweenAndStatus(employeeId, start, end, "PRESENT");

        // If today is in current month and employee hasn't completed month yet, count Sundays/Holidays as not absent
        int absentDays = Math.max(0, totalDays - (int) presentCount);

        double totalSalary = employee.getMonthlySalary();
        double perDaySalary = Math.round((totalSalary / totalDays) * 100.0) / 100.0;
        double salaryCut = Math.round((absentDays * perDaySalary) * 100.0) / 100.0;
        double netSalary = Math.max(0.0, Math.round((totalSalary - salaryCut) * 100.0) / 100.0);

        Optional<SalaryRecord> existing = salaryRecordRepository.findByEmployeeIdAndMonth(employeeId, monthName);
        SalaryRecord record;
        if (existing.isPresent()) {
            record = existing.get();
        } else {
            record = new SalaryRecord();
            record.setEmployee(employee);
            record.setMonth(monthName);
            record.setStatus("Pending");
        }

        record.setWorkingDays(totalDays);
        record.setPresentDays((int) presentCount);
        record.setAbsentDays(absentDays);
        record.setTotalSalary(totalSalary);
        record.setPerDaySalary(perDaySalary);
        record.setSalaryCut(salaryCut);
        record.setNetSalary(netSalary);

        return salaryRecordRepository.save(record);
    }

    @Transactional
    public SalaryRecord markSalaryPaid(Long salaryRecordId, String paymentMode) {
        SalaryRecord record = salaryRecordRepository.findById(salaryRecordId)
                .orElseThrow(() -> new IllegalArgumentException("Salary record not found with ID: " + salaryRecordId));

        record.setStatus("Paid");
        record.setPaymentMode(paymentMode != null ? paymentMode : "Online");
        record.setPaidDate(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        return salaryRecordRepository.save(record);
    }

    public List<SalaryRecord> getAllSalaryRecords() {
        return salaryRecordRepository.findAllByOrderByIdDesc();
    }

    public List<SalaryRecord> getEmployeeSalaryRecords(Long employeeId) {
        return salaryRecordRepository.findByEmployeeIdOrderByIdDesc(employeeId);
    }

    public byte[] getSalarySlipPdf(Long salaryRecordId) {
        SalaryRecord record = salaryRecordRepository.findById(salaryRecordId)
                .orElseThrow(() -> new IllegalArgumentException("Salary record not found with ID: " + salaryRecordId));
        return pdfGeneratorService.generateSalaryReceiptPdf(record);
    }

    @Transactional
    public void ensureEmployeePastMonthsCalculated(Long employeeId) {
        LocalDate now = LocalDate.now();
        // Calculate for last 4 months if not present
        for (int i = 0; i < 4; i++) {
            LocalDate d = now.minusMonths(i);
            try {
                calculateMonthlySalary(employeeId, d.getYear(), d.getMonthValue());
            } catch (Exception ignored) {}
        }
    }

    @Transactional
    public java.util.Map<String, Object> getEmployeeSalaryHistorySummary(Long employeeId) {
        ensureEmployeePastMonthsCalculated(employeeId);
        List<SalaryRecord> records = salaryRecordRepository.findByEmployeeIdOrderByIdDesc(employeeId);

        int pendingCount = 0;
        double pendingAmount = 0.0;
        int paidCount = 0;

        for (SalaryRecord r : records) {
            if ("Pending".equalsIgnoreCase(r.getStatus())) {
                pendingCount++;
                pendingAmount += (r.getNetSalary() != null ? r.getNetSalary() : 0.0);
            } else if ("Paid".equalsIgnoreCase(r.getStatus())) {
                paidCount++;
            }
        }

        java.util.Map<String, Object> res = new java.util.HashMap<>();
        res.put("employeeId", employeeId);
        res.put("records", records);
        res.put("pendingMonthsCount", pendingCount);
        res.put("totalPendingSalaryAmount", pendingAmount);
        res.put("paidMonthsCount", paidCount);
        return res;
    }

    @Transactional
    public java.util.Map<String, Object> getAdminSalaryAlerts() {
        List<Employee> allEmployees = employeeRepository.findAll();
        for (Employee emp : allEmployees) {
            ensureEmployeePastMonthsCalculated(emp.getId());
        }

        List<SalaryRecord> allRecords = salaryRecordRepository.findAllByOrderByIdDesc();
        List<SalaryRecord> pendingList = new java.util.ArrayList<>();
        double totalPending = 0.0;

        for (SalaryRecord r : allRecords) {
            if ("Pending".equalsIgnoreCase(r.getStatus())) {
                pendingList.add(r);
                totalPending += (r.getNetSalary() != null ? r.getNetSalary() : 0.0);
            }
        }

        LocalDate today = LocalDate.now();
        boolean isSecondOrLater = today.getDayOfMonth() >= 2;

        java.util.Map<String, Object> res = new java.util.HashMap<>();
        res.put("dayOfMonth", today.getDayOfMonth());
        res.put("isSecondOfMonth", today.getDayOfMonth() == 2);
        res.put("isSecondOrLater", isSecondOrLater);
        res.put("hasPendingSalaries", !pendingList.isEmpty());
        res.put("pendingCount", pendingList.size());
        res.put("totalPendingAmount", totalPending);
        res.put("pendingRecords", pendingList);
        res.put("shouldNotifyAdmin", isSecondOrLater && !pendingList.isEmpty());
        return res;
    }
}
