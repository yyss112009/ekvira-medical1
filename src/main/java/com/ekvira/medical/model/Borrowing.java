package com.ekvira.medical.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "borrowings")
public class Borrowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false)
    private Double amount;

    private Double originalAmount;

    private Double creditedAmount = 0.0;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(length = 20)
    private String mobileNumber;

    @Column(nullable = false, length = 20)
    private String status = "Unpaid"; // 'Unpaid', 'Partial', or 'Paid'

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime paidDate;

    public Borrowing() {}

    public Borrowing(String customerName, Double amount, String address, String mobileNumber) {
        this.customerName = customerName;
        this.amount = amount;
        this.originalAmount = amount;
        this.creditedAmount = 0.0;
        this.address = address;
        this.mobileNumber = mobileNumber;
        this.status = "Unpaid";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Double getOriginalAmount() { return originalAmount != null ? originalAmount : amount; }
    public void setOriginalAmount(Double originalAmount) { this.originalAmount = originalAmount; }

    public Double getCreditedAmount() { return creditedAmount != null ? creditedAmount : 0.0; }
    public void setCreditedAmount(Double creditedAmount) { this.creditedAmount = creditedAmount; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDateTime paidDate) { this.paidDate = paidDate; }
}
