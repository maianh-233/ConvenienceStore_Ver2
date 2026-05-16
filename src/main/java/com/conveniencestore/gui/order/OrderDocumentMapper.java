package com.conveniencestore.gui.order;

import java.util.List;

import com.conveniencestore.DTO.OrderItemResponseDTO;
import com.conveniencestore.DTO.OrderResponseDTO;
import com.conveniencestore.service.PrintDocumentService.BaseDocumentMapper;
import com.conveniencestore.service.PrintDocumentService.DocumentData;
import com.conveniencestore.service.PrintDocumentService.DocumentItem;
import com.conveniencestore.service.PrintDocumentService.MoneySummary;

public class OrderDocumentMapper
        extends BaseDocumentMapper<OrderResponseDTO, OrderItemResponseDTO> {

    @Override
    protected void mapHeader(DocumentData doc, OrderResponseDTO o) {
        doc.setTitle("HÓA ĐƠN BÁN HÀNG");
        doc.setNumber(o.getOrderNumber());
        doc.setCreatedAt(o.getCreatedAt());
    }

    @Override
    protected void mapPeople(DocumentData doc, OrderResponseDTO o) {
        doc.setCreatedBy(o.getStaffName());
    }

    @Override
    protected void mapPartner(DocumentData doc, OrderResponseDTO o) {
        doc.setPartnerName(o.getCustomerName());
    }

    @Override
    protected void mapItems(DocumentData doc, List<OrderItemResponseDTO> items) {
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
    protected void mapSummary(DocumentData doc, OrderResponseDTO o) {
        doc.setSummary(new MoneySummary(
            o.getSubtotal(),
            o.getDiscount(),
            o.getTotalAmount()
        ));
    }

    @Override
    protected void mapNote(DocumentData doc, OrderResponseDTO o) {
        doc.setNote(o.getNote());
    }
}