package com.ekvira.medical.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(nullable = false, length = 20)
    private String mobile;

    @Column(length = 100)
    private String email;

    @Column(nullable = false)
    private Double monthlySalary;

    @Column(nullable = false, length = 20)
    private String joiningDate;

    private String photoPath = "/images/default-avatar.svg";

    private LocalDateTime createdAt = LocalDateTime.now();

    public Employee() {}

    public Employee(User user, String name, String address, String mobile, String email, Double monthlySalary, String joiningDate, String photoPath) {
        this.user = user;
        this.name = name;
        this.address = address;
        this.mobile = mobile;
        this.email = email;
        this.monthlySalary = monthlySalary;
        this.joiningDate = joiningDate;
        this.photoPath = (photoPath != null && !photoPath.isBlank()) ? photoPath : "/images/default-avatar.svg";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Double getMonthlySalary() { return monthlySalary; }
    public void setMonthlySalary(Double monthlySalary) { this.monthlySalary = monthlySalary; }

    public String getJoiningDate() { return joiningDate; }
    public void setJoiningDate(String joiningDate) { this.joiningDate = joiningDate; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
