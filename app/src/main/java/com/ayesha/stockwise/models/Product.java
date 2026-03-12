package com.ayesha.stockwise.models;

public class Product {
    private int id;
    private String name;
    private String sku;
    private String description;
    private int categoryId;
    private String categoryName;
    private double purchasePrice;
    private double sellingPrice;
    private int currentStock;
    private int minimumStock;
    private String unit;
    private String imagePath;
    private String createdAt;
    private String updatedAt;

    public Product() {}

    public Product(int id, String name, String sku, String description, int categoryId,
                   double purchasePrice, double sellingPrice, int currentStock,
                   int minimumStock, String unit) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.description = description;
        this.categoryId = categoryId;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.currentStock = currentStock;
        this.minimumStock = minimumStock;
        this.unit = unit;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getSku() { return sku; }
    public String getDescription() { return description; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public double getPurchasePrice() { return purchasePrice; }
    public double getSellingPrice() { return sellingPrice; }
    public int getCurrentStock() { return currentStock; }
    public int getMinimumStock() { return minimumStock; }
    public String getUnit() { return unit; }
    public String getImagePath() { return imagePath; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }



    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setSku(String sku) { this.sku = sku; }
    public void setDescription(String description) { this.description = description; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    public void setSellingPrice(double sellingPrice) { this.sellingPrice = sellingPrice; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }
    public void setMinimumStock(int minimumStock) { this.minimumStock = minimumStock; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public boolean isLowStock() {
        return currentStock <= minimumStock;
    }

    public double getTotalStockValue() {
        return currentStock * purchasePrice;
    }
}
