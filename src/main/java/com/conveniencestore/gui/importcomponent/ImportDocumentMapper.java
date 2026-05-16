package com.conveniencestore.gui.importcomponent;

import java.util.List;

import com.conveniencestore.DTO.ImportItemResponseDTO;
import com.conveniencestore.DTO.ImportResponseDTO;
import com.conveniencestore.service.PrintDocumentService.BaseDocumentMapper;
import com.conveniencestore.service.PrintDocumentService.DocumentData;
import com.conveniencestore.service.PrintDocumentService.DocumentItem;
import com.conveniencestore.service.PrintDocumentService.MoneySummary;

public class ImportDocumentMapper
        extends BaseDocumentMapper<ImportResponseDTO, ImportItemResponseDTO> {

    @Override
    protected void mapHeader(DocumentData doc, ImportResponseDTO i) {
        doc.setTitle("PHIẾU NHẬP KHO");
        doc.setNumber(i.getImportNumber());
        doc.setCreatedAt(i.getCreatedAt());
    }

    @Override
    protected void mapPeople(DocumentData doc, ImportResponseDTO i) {
        doc.setCreatedBy(i.getStaffName());
        doc.setApprovedBy(i.getApprovedByName());
    }

    @Override
    protected void mapPartner(DocumentData doc, ImportResponseDTO i) {
        doc.setPartnerName(i.getSupplierName());
    }

    @Override
    protected void mapItems(DocumentData doc, List<ImportItemResponseDTO> items) {
        doc.setItems(
            items.stream().map(i -> {
                DocumentItem di = new DocumentItem();
                di.setProductName(i.getProductName());
                di.setQuantity(i.getQuantity());
                di.setUnitPrice(i.getUnitPrice());
                di.setTotalPrice(i.getTotalPrice());
                return di;
            }).toList()
        );
    }

    @Override
    protected void mapSummary(DocumentData doc, ImportResponseDTO i) {
        doc.setSummary(new MoneySummary(null, null, i.getTotalAmount()));
    }

    @Override
    protected void mapNote(DocumentData doc, ImportResponseDTO i) {
        doc.setNote(i.getNote());
    }
}