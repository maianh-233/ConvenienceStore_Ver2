package com.conveniencestore.mapper;

import java.math.BigDecimal;

import com.conveniencestore.DTO.ImportItemRequestDTO;
import com.conveniencestore.DTO.ImportItemResponseDTO;
import com.conveniencestore.entity.Import;
import com.conveniencestore.entity.ImportItem;
import com.conveniencestore.entity.Product;

public class ImportItemMapper {

    /* ================== REQUEST DTO -> ENTITY ================== */
    public static ImportItem toEntity(
            ImportItemRequestDTO dto) {
        ImportItem item = new ImportItem();

        item.setId(dto.getId());
        // Import
        // Product
        item.setQuantity(dto.getQuantity());
        item.setUnitPrice(dto.getUnitPrice());
        item.setTotalPrice(dto.getTotalPrice());
        return item;
    }

    /* ================== ENTITY -> RESPONSE DTO ================== */
    public static ImportItemResponseDTO toResponseDTO(
            ImportItem entity) {
        ImportItemResponseDTO dto = new ImportItemResponseDTO();

        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());
        dto.setUnitPrice(entity.getUnitPrice());
        dto.setTotalPrice(entity.getTotalPrice());

        if (entity.getImportRecord() != null) {
            dto.setImportId(entity.getImportRecord().getId());
        }

        if (entity.getProduct() != null) {
            dto.setProductId(entity.getProduct().getId());
            dto.setProductName(entity.getProduct().getProductName());
        }

        return dto;
    }

    /* ================== ENTITY -> REQUEST DTO ================== */
    public static ImportItemRequestDTO toRequestDTO(
            ImportItem entity) {
        ImportItemRequestDTO dto = new ImportItemRequestDTO();

        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());
        dto.setUnitPrice(entity.getUnitPrice());
        dto.setTotalPrice(entity.getTotalPrice());

        if (entity.getImportRecord() != null) {
            dto.setImportId(entity.getImportRecord().getId());
        }

        if (entity.getProduct() != null) {
            dto.setProductId(entity.getProduct().getId());
        }

        return dto;
    }

}
