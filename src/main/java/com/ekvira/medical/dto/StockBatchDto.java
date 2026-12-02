package com.ekvira.medical.dto;

import java.util.List;

public class StockBatchDto {
    private List<StockItemDto> items;

    public StockBatchDto() {}

    public List<StockItemDto> getItems() { return items; }
    public void setItems(List<StockItemDto> items) { this.items = items; }

    public static class StockItemDto {
        private String medicineName;
        private String batchNumber;
        private String expiryDate;
        private Integer quantity;
        private Double price;

        public StockItemDto() {}

        public String getMedicineName() { return medicineName; }
        public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

        public String getBatchNumber() { return batchNumber; }
        public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

        public String getExpiryDate() { return expiryDate; }
        public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }
    }
}
