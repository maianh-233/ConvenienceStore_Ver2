package com.conveniencestore.gui.exportcomponent;

import java.util.List;

import com.conveniencestore.DTO.InventoryExportItemResponseDTO;
import com.conveniencestore.DTO.InventoryExportResponseDTO;
import com.conveniencestore.service.PrintDocumentService.BaseDocumentMapper;
import com.conveniencestore.service.PrintDocumentService.DocumentData;
import com.conveniencestore.service.PrintDocumentService.DocumentItem;
import com.conveniencestore.service.PrintDocumentService.MoneySummary;
public class ExportDocumentMapper
        extends BaseDocumentMapper<InventoryExportResponseDTO, InventoryExportItemResponseDTO> {

    @Override
    protected void mapHeader(DocumentData doc, InventoryExportResponseDTO e) {
        doc.setTitle("PHIẾU XUẤT KHO");
        doc.setNumber(e.getCode());
        doc.setCreatedAt(e.getCreatedAt());
    }

    @Override
    protected void mapPeople(DocumentData doc, InventoryExportResponseDTO e) {
        doc.setCreatedBy(e.getCreatedByName());
        doc.setApprovedBy(e.getApprovedByName());
    }

    @Override
    protected void mapPartner(DocumentData doc, InventoryExportResponseDTO e) {
        doc.setPartnerName(null);
    }

    @Override
    protected void mapItems(DocumentData doc, List<InventoryExportItemResponseDTO> items) {
        doc.setItems(
            items.stream().map(i -> {
                DocumentItem di = new DocumentItem();
                di.setProductName(i.getProductName());
                di.setQuantity(i.getQuantity());
                di.setNote(i.getNote());
                return di;
            }).toList()
        );
    }

    @Override
    protected void mapSummary(DocumentData doc, InventoryExportResponseDTO e) {
        doc.setSummary(null); // không có tiền
    }

    @Override
    protected void mapNote(DocumentData doc, InventoryExportResponseDTO e) {
        doc.setNote(e.getNote());
    }
}