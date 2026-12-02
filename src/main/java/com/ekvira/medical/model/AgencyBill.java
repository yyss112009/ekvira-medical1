package com.ekvira.medical.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "agency_bills")
public class AgencyBill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "agency_id", nullable = false)
    private Agency agency;

    @Column(nullable = false, length = 50)
    private String billNumber;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false, length = 20)
    private String billDate;

    @Column(nullable = false, length = 20)
    private String dueDate;

    @Column(nullable = false, length = 30)
    private String status = "Pending"; // 'Pending' or 'Paid DD/MM/YYYY'

    @Column(length = 20)
    private String paidDate;

    private LocalDateTime createdAt = LocalDateTime.now();

    public AgencyBill() {}

    public AgencyBill(Agency agency, String billNumber, Double amount, String billDate, String dueDate) {
        this.agency = agency;
        this.billNumber = billNumber;
        this.amount = amount;
        this.billDate = billDate;
        this.dueDate = dueDate;
        this.status = "Pending";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Agency getAgency() { return agency; }
    public void setAgency(Agency agency) { this.agency = agency; }

    public String getBillNumber() { return billNumber; }
    public void setBillNumber(String billNumber) { this.billNumber = billNumber; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getBillDate() { return billDate; }
    public void setBillDate(String billDate) { this.billDate = billDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaidDate() { return paidDate; }
    public void setPaidDate(String paidDate) { this.paidDate = paidDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
