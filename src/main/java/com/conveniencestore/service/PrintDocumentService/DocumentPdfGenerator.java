package com.conveniencestore.service.PrintDocumentService;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public class DocumentPdfGenerator {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Font TITLE_FONT =
            new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);

    private static final Font HEADER_FONT =
            new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);

    private static final Font BODY_FONT =
            new Font(Font.FontFamily.HELVETICA, 11);

    // =====================================================
    // ENTRY POINT
    // =====================================================
    public static void generate(DocumentData data, String filePath) {

        try {
            Document pdf = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(pdf, new FileOutputStream(filePath));
            pdf.open();

            renderStoreInfo(pdf, data);
            renderTitle(pdf, data);
            renderMetadata(pdf, data);
            renderPartner(pdf, data);
            renderItemsTable(pdf, data);
            renderSummary(pdf, data);
            renderNote(pdf, data);

            pdf.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF document", e);
        }
    }

    // =====================================================
    // STORE INFO
    // =====================================================
    private static void renderStoreInfo(Document pdf, DocumentData data)
            throws DocumentException {

        StoreInfo store = data.getStore();
        if (store == null) return;

        Paragraph name = new Paragraph(
                ascii(store.getName()),
                TITLE_FONT
        );
        name.setAlignment(Element.ALIGN_CENTER);
        pdf.add(name);

        Paragraph info = new Paragraph(
                ascii(store.getAddress() + " | " + store.getPhone()),
                BODY_FONT
        );
        info.setAlignment(Element.ALIGN_CENTER);
        info.setSpacingAfter(20);
        pdf.add(info);
    }

    // =====================================================
    // TITLE
    // =====================================================
    private static void renderTitle(Document pdf, DocumentData data)
            throws DocumentException {

        Paragraph title = new Paragraph(
                ascii(data.getTitle()),
                TITLE_FONT
        );
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(15);
        pdf.add(title);
    }

    // =====================================================
    // METADATA
    // =====================================================
    private static void renderMetadata(Document pdf, DocumentData data)
            throws DocumentException {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingAfter(10);

        addMetaRow(table, "Document No", data.getNumber());
        addMetaRow(
                table,
                "Created At",
                data.getCreatedAt() != null
                        ? data.getCreatedAt().format(DATE_TIME_FORMAT)
                        : ""
        );
        addMetaRow(table, "Created By", data.getCreatedBy());

        if (data.getApprovedBy() != null) {
            addMetaRow(table, "Approved By", data.getApprovedBy());
        }

        pdf.add(table);
    }

    private static void addMetaRow(PdfPTable table, String label, String value) {
        table.addCell(metaCell(label, HEADER_FONT));
        table.addCell(metaCell(value, BODY_FONT));
    }

    private static PdfPCell metaCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(
                new Phrase(ascii(text), font)
        );
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    // =====================================================
    // PARTNER
    // =====================================================
    private static void renderPartner(Document pdf, DocumentData data)
            throws DocumentException {

        if (data.getPartnerName() == null) return;

        Paragraph p = new Paragraph(
                "Partner: " + ascii(data.getPartnerName()),
                HEADER_FONT
        );
        p.setSpacingAfter(10);
        pdf.add(p);
    }

    // =====================================================
    // ITEMS TABLE
    // =====================================================
    private static void renderItemsTable(Document pdf, DocumentData data)
            throws DocumentException {

        boolean hasPrice = data.getItems().stream()
                .allMatch(i -> i.getUnitPrice() != null);

        PdfPTable table = hasPrice
                ? new PdfPTable(new float[]{4, 1, 2, 2})
                : new PdfPTable(new float[]{4, 1, 3});

        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);

        addHeaderCell(table, "Product");
        addHeaderCell(table, "Qty");

        if (hasPrice) {
            addHeaderCell(table, "Unit Price");
            addHeaderCell(table, "Total");
        } else {
            addHeaderCell(table, "Note");
        }

        for (DocumentItem item : data.getItems()) {
            table.addCell(bodyCell(item.getProductName()));
            table.addCell(bodyCell(String.valueOf(item.getQuantity())));

            if (hasPrice) {
                table.addCell(bodyCell(formatMoney(item.getUnitPrice())));
                table.addCell(bodyCell(formatMoney(item.getTotalPrice())));
            } else {
                table.addCell(bodyCell(item.getNote()));
            }
        }

        pdf.add(table);
    }

    private static void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(
                new Phrase(ascii(text), HEADER_FONT)
        );
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private static PdfPCell bodyCell(String text) {
        return new PdfPCell(
                new Phrase(ascii(text), BODY_FONT)
        );
    }

    // =====================================================
    // SUMMARY
    // =====================================================
    private static void renderSummary(Document pdf, DocumentData data)
            throws DocumentException {

        MoneySummary s = data.getSummary();
        if (s == null) return;

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(40);
        table.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.setSpacingBefore(10);

        if (s.getSubtotal() != null) {
            addSummaryRow(table, "Subtotal", s.getSubtotal(), false);
        }

        if (s.getDiscount() != null) {
            addSummaryRow(table, "Discount", s.getDiscount(), false);
        }

        addSummaryRow(table, "TOTAL", s.getTotal(), true);

        pdf.add(table);
    }

    private static void addSummaryRow(
            PdfPTable table,
            String label,
            BigDecimal value,
            boolean bold) {

        Font font = bold ? HEADER_FONT : BODY_FONT;

        table.addCell(summaryCell(label, font));
        table.addCell(summaryCell(formatMoney(value), font));
    }

    private static PdfPCell summaryCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(
                new Phrase(ascii(text), font)
        );
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return cell;
    }

    // =====================================================
    // NOTE
    // =====================================================
    private static void renderNote(Document pdf, DocumentData data)
            throws DocumentException {

        if (data.getNote() == null || data.getNote().isBlank()) return;

        Paragraph p = new Paragraph(
                "Note: " + ascii(data.getNote()),
                BODY_FONT
        );
        p.setSpacingBefore(15);
        pdf.add(p);
    }

    // =====================================================
    // UTIL
    // =====================================================
    private static String formatMoney(BigDecimal value) {
        if (value == null) return "";
        return String.format("%,.0f", value);
    }

    private static String ascii(String text) {
        return TextNormalizer.toAscii(text);
    }
}