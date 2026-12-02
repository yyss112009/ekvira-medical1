package com.ekvira.medical.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "agencies")
public class Agency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String agencyName;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(nullable = false, length = 20)
    private String mobileNumber;

    @Column(length = 100)
    private String emailId;

    @Column(length = 100)
    private String agentName;

    @Column(length = 20)
    private String agentMobile;

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "agency", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<AgencyBill> bills = new ArrayList<>();

    public Agency() {}

    public Agency(String agencyName, String city, String district, String mobileNumber, String emailId, String agentName, String agentMobile) {
        this.agencyName = agencyName;
        this.city = city;
        this.district = district;
        this.mobileNumber = mobileNumber;
        this.emailId = emailId;
        this.agentName = agentName;
        this.agentMobile = agentMobile;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAgencyName() { return agencyName; }
    public void setAgencyName(String agencyName) { this.agencyName = agencyName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getEmailId() { return emailId; }
    public void setEmailId(String emailId) { this.emailId = emailId; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public String getAgentMobile() { return agentMobile; }
    public void setAgentMobile(String agentMobile) { this.agentMobile = agentMobile; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<AgencyBill> getBills() { return bills; }
    public void setBills(List<AgencyBill> bills) { this.bills = bills; }
}
