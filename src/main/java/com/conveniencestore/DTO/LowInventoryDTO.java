package com.conveniencestore.DTO;



public record LowInventoryDTO(
        Long productId,
        String productName,
        long quantity
) {}