package com.conveniencestore.gui.supplier;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.conveniencestore.bus.SupplierImportValidator.ImportResult;
import com.conveniencestore.bus.SupplierImportValidator.ImportRowResult;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.TableUtil;

/**
 * SupplierImportResultDialog
 * ---------------------------
 * Dialog hiển thị kết quả import Supplier từ Excel
 * 
 * Hiển thị:
 * 1. Tóm tắt kết quả (tổng dòng, dòng thành công, dòng lỗi)
 * 2. Tab 1: Dòng import thành công (Dòng | Tên Supplier)
 * 3. Tab 2: Dòng import lỗi (Dòng | Tên Supplier | Lỗi)
 * 
 * Cho phép người dùng:
 * - Xem chi tiết từng dòng
 * - Đóng dialog
 */
public class SupplierImportResultDialog extends JDialog {

    /* ========== THEME ========== */
    private static final Color PRIMARY = new Color(22, 163, 74);
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94);      // Xanh lá
    private static final Color ERROR_COLOR = new Color(239, 68, 68);        // Đỏ

    private static final Font SUMMARY_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    /* ========== CONSTRUCTOR ========== */
    /**
     * Tạo dialog hiển thị kết quả import
     * 
     * @param owner - Frame chứa dialog
     * @param result - Kết quả import từ SupplierImportValidator
     */
    public SupplierImportResultDialog(Frame owner, ImportResult result) {
        super(owner, true);

        setTitle("Kết Quả Import Supplier");
        setSize(900, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        // Header - Tóm tắt kết quả
        add(createSummaryPanel(result), BorderLayout.NORTH);

        // Content - Các tab hiển thị chi tiết
        add(createTabbedPane(result), BorderLayout.CENTER);

        // Footer - Nút đóng
        add(createButtonPanel(), BorderLayout.SOUTH);

        setVisible(true);
    }

    /* ========== SUMMARY PANEL ========== */
    /**
     * Panel hiển thị tóm tắt kết quả
     * Ví dụ: "Tổng: 50 | Thành công: 45 | Thất bại: 5"
     */
    private JPanel createSummaryPanel(ImportResult result) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(187, 247, 208)));

        // Tổng dòng
        JLabel lblTotal = new JLabel("Tổng: " + result.getTotalRows());
        lblTotal.setFont(SUMMARY_FONT);
        lblTotal.setForeground(new Color(51, 65, 85));

        // Dòng thành công
        JLabel lblSuccess = new JLabel("✓ Thành công: " + result.getSuccessCount());
        lblSuccess.setFont(SUMMARY_FONT);
        lblSuccess.setForeground(SUCCESS_COLOR);

        // Dòng lỗi
        JLabel lblError = new JLabel("✗ Lỗi: " + result.getErrorCount());
        lblError.setFont(SUMMARY_FONT);
        lblError.setForeground(ERROR_COLOR);

        panel.add(lblTotal);
        panel.add(lblSuccess);
        panel.add(lblError);

        return panel;
    }

    /* ========== TABBED PANE ========== */
    /**
     * Tạo JTabbedPane với 2 tab:
     * 1. Tab thành công (luôn hiển thị)
     * 2. Tab lỗi (chỉ hiển thị nếu có lỗi)
     */
    private JTabbedPane createTabbedPane(ImportResult result) {
        JTabbedPane tabbedPane = new JTabbedPane();

        // Tab 1: Dòng thành công
        JScrollPane successScroll = new JScrollPane(createSuccessTable(result.successRows));
        successScroll.setBorder(null);
        tabbedPane.addTab("Thành Công (" + result.getSuccessCount() + ")", successScroll);

        // Tab 2: Dòng lỗi (nếu có lỗi)
        if (!result.errorRows.isEmpty()) {
            JScrollPane errorScroll = new JScrollPane(createErrorTable(result.errorRows));
            errorScroll.setBorder(null);
            tabbedPane.addTab("Lỗi (" + result.getErrorCount() + ")", errorScroll);
        }

        return tabbedPane;
    }

    /* ========== SUCCESS TABLE ========== */
    /**
     * Tạo bảng hiển thị dòng import thành công
     * Cột: Dòng | Tên Supplier | Email | Phone
     */
    private JTable createSuccessTable(List<ImportRowResult> successRows) {
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Dòng", "Tên Supplier", "Email", "Số Điện Thoại"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Thêm dữ liệu
        for (ImportRowResult row : successRows) {
            model.addRow(new Object[]{
                row.rowNumber,
                row.supplierName,
                row.savedSupplier.getEmail() != null ? row.savedSupplier.getEmail() : "",
                row.savedSupplier.getPhone() != null ? row.savedSupplier.getPhone() : ""
            });
        }

        JTable table = new JTable(model);
        TableUtil.style(table);

        // Set độ rộng cột
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);

        return table;
    }

    /* ========== ERROR TABLE ========== */
    /**
     * Tạo bảng hiển thị dòng import thất bại
     * Cột: Dòng | Tên Supplier | Lỗi
     */
    private JTable createErrorTable(List<ImportRowResult> errorRows) {
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Dòng", "Tên Supplier", "Lỗi"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Thêm dữ liệu
        for (ImportRowResult row : errorRows) {
            model.addRow(new Object[]{
                row.rowNumber,
                row.supplierName.isEmpty() ? "(trống)" : row.supplierName,
                row.errorMessage
            });
        }

        JTable table = new JTable(model);
        TableUtil.style(table);

        // Set độ rộng cột
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(400);

        return table;
    }

    /* ========== BUTTON PANEL ========== */
    /**
     * Panel chứa nút đóng
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(187, 247, 208)));

        CustomButton btnClose = new CustomButton("Đóng");
        btnClose.setBackgroundColor(PRIMARY);
        btnClose.addActionListener(e -> dispose());

        panel.add(btnClose);
        return panel;
    }
}
