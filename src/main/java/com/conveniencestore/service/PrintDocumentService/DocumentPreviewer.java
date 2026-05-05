package com.conveniencestore.service.PrintDocumentService;

import java.awt.Desktop;
import java.io.File;

public class DocumentPreviewer {

    public static void preview(File pdfFile) {
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new UnsupportedOperationException("Không hỗ trợ preview PDF");
            }
            Desktop.getDesktop().open(pdfFile);
        } catch (Exception e) {
            throw new RuntimeException("Không thể xem trước phiếu", e);
        }
    }
}