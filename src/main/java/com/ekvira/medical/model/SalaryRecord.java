package com.ekvira.medical.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "salary_records")
public class SalaryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "salary_month", nullable = false, length = 20)
    private String month; // e.g. "October 2026"

    @Column(nullable = false)
    private Integer workingDays;

    @Column(nullable = false)
    private Integer presentDays;

    @Column(nullable = false)
    private Integer absentDays;

    @Column(nullable = false)
    private Double totalSalary;

    @Column(nullable = false)
    private Double perDaySalary;

    @Column(nullable = false)
    private Double salaryCut;

    @Column(nullable = false)
    private Double netSalary;

    @Column(nullable = false, length = 20)
    private String status = "Pending"; // 'Pending' or 'Paid'

    @Column(length = 20)
    private String paymentMode; // 'Online' or 'Offline'

    @Column(length = 20)
    private String paidDate;

    private String receiptPdfPath;

    private LocalDateTime createdAt = LocalDateTime.now();

    public SalaryRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public Integer getWorkingDays() { return workingDays; }
    public void setWorkingDays(Integer workingDays) { this.workingDays = workingDays; }

    public Integer getPresentDays() { return presentDays; }
    public void setPresentDays(Integer presentDays) { this.presentDays = presentDays; }

    public Integer getAbsentDays() { return absentDays; }
    public void setAbsentDays(Integer absentDays) { this.absentDays = absentDays; }

    public Double getTotalSalary() { return totalSalary; }
    public void setTotalSalary(Double totalSalary) { this.totalSalary = totalSalary; }

    public Double getPerDaySalary() { return perDaySalary; }
    public void setPerDaySalary(Double perDaySalary) { this.perDaySalary = perDaySalary; }

    public Double getSalaryCut() { return salaryCut; }
    public void setSalaryCut(Double salaryCut) { this.salaryCut = salaryCut; }

    public Double getNetSalary() { return netSalary; }
    public void setNetSalary(Double netSalary) { this.netSalary = netSalary; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getPaidDate() { return paidDate; }
    public void setPaidDate(String paidDate) { this.paidDate = paidDate; }

    public String getReceiptPdfPath() { return receiptPdfPath; }
    public void setReceiptPdfPath(String receiptPdfPath) { this.receiptPdfPath = receiptPdfPath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
