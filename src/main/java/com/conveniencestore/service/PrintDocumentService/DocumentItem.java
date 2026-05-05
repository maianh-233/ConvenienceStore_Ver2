package com.conveniencestore.service.PrintDocumentService;

import java.math.BigDecimal;

public class DocumentItem {
    private String productName;
    private int quantity;

    private BigDecimal unitPrice;   // nullable
    private BigDecimal totalPrice;  // nullable
    private String note;            // nullable

    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public String getNote() { return note; }

    public void setProductName(String productName) { this.productName = productName; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public void setNote(String note) { this.note = note; }
}