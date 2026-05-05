package com.conveniencestore.mapper;

import com.conveniencestore.DTO.InventoryExportItemRequestDTO;
import com.conveniencestore.DTO.InventoryExportItemResponseDTO;
import com.conveniencestore.entity.InventoryExport;
import com.conveniencestore.entity.InventoryExportItem;
import com.conveniencestore.entity.Product;

public class InventoryExportItemMapper {

    /* ================== REQUEST DTO -> ENTITY ================== */
    public static InventoryExportItem toEntity(
            InventoryExportItemRequestDTO dto) {
        InventoryExportItem item = new InventoryExportItem();

        item.setId(dto.getId()); // dùng cho update
        // Export
        // Product
        item.setQuantity(dto.getQuantity());
        item.setNote(dto.getNote());
        return item;
    }

    /* ================== ENTITY -> RESPONSE DTO ================== */
    public static InventoryExportItemResponseDTO toResponseDTO(
            InventoryExportItem entity) {
        InventoryExportItemResponseDTO dto = new InventoryExportItemResponseDTO();

        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());
        dto.setNote(entity.getNote());

        // Export
        if (entity.getExport() != null) {
            dto.setExportId(entity.getExport().getId());
            dto.setExportCode(entity.getExport().getCode());
        }

        // Product
        if (entity.getProduct() != null) {
            dto.setProductId(entity.getProduct().getId());
            dto.setProductName(entity.getProduct().getProductName());
        }

        return dto;
    }

    /* ================== ENTITY -> REQUEST DTO ================== */
    public static InventoryExportItemRequestDTO toRequestDTO(
            InventoryExportItem entity) {
        InventoryExportItemRequestDTO dto = new InventoryExportItemRequestDTO();

        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());
        dto.setNote(entity.getNote());

        // Export
        if (entity.getExport() != null) {
            dto.setExportId(entity.getExport().getId());
        }

        // Product
        if (entity.getProduct() != null) {
            dto.setProductId(entity.getProduct().getId());
        }

        return dto;
    }
}
