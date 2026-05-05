package com.conveniencestore.service.PrintDocumentService;

import java.awt.Desktop;
import java.io.File;

public class DocumentPrinter {

    public static void print(File pdfFile) {
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new UnsupportedOperationException("Không hỗ trợ in");
            }
            Desktop.getDesktop().print(pdfFile);
        } catch (Exception e) {
            throw new RuntimeException("Không thể in phiếu", e);
        }
    }
}