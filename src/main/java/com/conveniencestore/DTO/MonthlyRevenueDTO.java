package com.conveniencestore.DTO;
import java.math.BigDecimal;

public record MonthlyRevenueDTO(
        int year,
        int month,
        BigDecimal revenue
) {}