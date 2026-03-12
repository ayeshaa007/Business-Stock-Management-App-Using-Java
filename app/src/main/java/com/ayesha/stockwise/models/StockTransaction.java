package com.ayesha.stockwise.models;

public class StockTransaction {
    private int id;
    private int productId;
    private String productName;
    private String productSku;
    private String transactionType; // "IN" or "OUT"
    private int quantity;
    private double pricePerUnit;
    private String notes;
    private String transactionDate;
    private int stockBefore;
    private int stockAfter;
    private double purchasePrice;  // product's purchase price at time of transaction
    private double sellingPrice;   // product's selling price at time of transaction

    public StockTransaction() {}

    public StockTransaction(int productId, String transactionType, int quantity,
                            double pricePerUnit, String notes, int stockBefore, int stockAfter) {
        this.productId = productId;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.notes = notes;
        this.stockBefore = stockBefore;
        this.stockAfter = stockAfter;
    }

    // Getters
    public int getId() { return id; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductSku() { return productSku; }
    public String getTransactionType() { return transactionType; }
    public int getQuantity() { return quantity; }
    public double getPricePerUnit() { return pricePerUnit; }
    public String getNotes() { return notes; }
    public String getTransactionDate() { return transactionDate; }
    public int getStockBefore() { return stockBefore; }
    public int getStockAfter() { return stockAfter; }
    public double getTotalValue() { return quantity * pricePerUnit; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setProductId(int productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setProductSku(String productSku) { this.productSku = productSku; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPricePerUnit(double pricePerUnit) { this.pricePerUnit = pricePerUnit; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setTransactionDate(String transactionDate) { this.transactionDate = transactionDate; }
    public void setStockBefore(int stockBefore) { this.stockBefore = stockBefore; }
    public void setStockAfter(int stockAfter) { this.stockAfter = stockAfter; }

    public boolean isStockIn() {
        return "IN".equals(transactionType);
    }

    // Purchase and selling prices (joined from products table)
    public double getPurchasePrice() { return purchasePrice; }
    public double getSellingPrice()  { return sellingPrice; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    public void setSellingPrice(double sellingPrice)   { this.sellingPrice = sellingPrice; }

    // ── Business calculations ──

    // For Stock OUT: revenue = qty * selling price
    // Revenue = actual price charged × qty (what customer paid)
    public double getRevenue() {
        return isStockIn() ? 0 : quantity * pricePerUnit;
    }

    // For Stock OUT: profit = qty * (selling - purchase)
    // Profit = (actual sale price - purchase cost) × qty
    public double getProfit() {
        if (isStockIn()) return 0;
        return quantity * (pricePerUnit - purchasePrice);
    }

    // For Stock IN: cost = qty * purchase price (money spent)
    public double getCost() {
        return isStockIn() ? quantity * purchasePrice : 0;
    }

    // Label: "Profit" or "Loss" for Stock OUT
    public boolean isProfitable() {
        return getProfit() >= 0;
    }
}