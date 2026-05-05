package com.conveniencestore.service.PrintDocumentService;

import java.math.BigDecimal;

public class MoneySummary {
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal total;

    public MoneySummary(BigDecimal subtotal, BigDecimal discount, BigDecimal total) {
        this.subtotal = subtotal;
        this.discount = discount;
        this.total = total;
    }

    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDiscount() { return discount; }
    public BigDecimal getTotal() { return total; }
}
