package com.ekvira.medical.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "short_list")
public class ShortListItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String itemName;

    @Column(nullable = false, length = 50)
    private String typeOption; // Tablet, Syrup, General item, Generic medicine

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, length = 20)
    private String status = "Pending"; // Pending, Accepted, Ordered

    private LocalDateTime createdAt = LocalDateTime.now();

    public ShortListItem() {}

    public ShortListItem(String itemName, String typeOption, Integer quantity) {
        this.itemName = itemName;
        this.typeOption = typeOption;
        this.quantity = quantity;
        this.status = "Pending";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getTypeOption() { return typeOption; }
    public void setTypeOption(String typeOption) { this.typeOption = typeOption; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
