package com.conveniencestore.service.PrintDocumentService;

import java.io.File;
import java.nio.file.Files;

import javax.swing.JOptionPane;

public class PrintWorkflowService {

    public void previewConfirmAndPrint(DocumentData doc) {

        File tempPdf = null;

        try {
            // Tạo PDF tạm
            tempPdf = Files.createTempFile(
                    "print_", ".pdf").toFile();

            DocumentPdfGenerator.generate(doc, tempPdf.getAbsolutePath());

            // Xem trước
            DocumentPreviewer.preview(tempPdf);

            // Hỏi người dùng
            int choice = JOptionPane.showConfirmDialog(
                    null,
                    "Bạn có muốn in phiếu này không?",
                    "Xác nhận in",
                    JOptionPane.YES_NO_OPTION
            );

            // In nếu đồng ý
            if (choice == JOptionPane.YES_OPTION) {
                DocumentPrinter.print(tempPdf);
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi in phiếu", e);
        } finally {
            // XOÁ FILE DÙ IN HAY KHÔNG
            if (tempPdf != null && tempPdf.exists()) {
                tempPdf.delete();
            }
        }
    }
}
