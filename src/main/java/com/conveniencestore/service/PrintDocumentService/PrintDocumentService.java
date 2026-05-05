package com.conveniencestore.service.PrintDocumentService;

import com.conveniencestore.DTO.ImportResponseDTO;
import com.conveniencestore.DTO.InventoryExportResponseDTO;
import com.conveniencestore.DTO.OrderResponseDTO;
import com.conveniencestore.gui.exportcomponent.ExportDocumentMapper;
import com.conveniencestore.gui.importcomponent.ImportDocumentMapper;
import com.conveniencestore.gui.order.OrderDocumentMapper;
import com.conveniencestore.DTO.InventoryExportItemResponseDTO;
import com.conveniencestore.DTO.ImportItemResponseDTO;
import com.conveniencestore.DTO.OrderItemResponseDTO;
import java.util.List;

public class PrintDocumentService {

    private static final StoreInfo STORE = new StoreInfo(
        "Freshman Convenience",
        "Freshman Convenience Store",
        "Hotline: 1900 9999"
    );

    public void printOrder(
            OrderResponseDTO order,
            List <OrderItemResponseDTO> items
    ) {
        DocumentData doc = new OrderDocumentMapper().map(order, items);
        doc.setStore(STORE);
        DocumentPdfGenerator.generate(doc, "hoa_don_" + doc.getNumber() + ".pdf");
    }

    public void printImport(
            ImportResponseDTO imp,
            List<ImportItemResponseDTO> items
    ) {
        DocumentData doc = new ImportDocumentMapper().map(imp, items);
        doc.setStore(STORE);
        DocumentPdfGenerator.generate(doc, "phieu_nhap_" + doc.getNumber() + ".pdf");
    }

    public void printExport(
            InventoryExportResponseDTO exp,
            List<InventoryExportItemResponseDTO> items
    ) {
        DocumentData doc = new ExportDocumentMapper().map(exp, items);
        doc.setStore(STORE);
        DocumentPdfGenerator.generate(doc, "phieu_xuat_" + doc.getNumber() + ".pdf");
    }
}