package com.conveniencestore.gui.importcomponent;

import javax.swing.*;

import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

import com.conveniencestore.DTO.ImportItemRequestDTO;
import com.conveniencestore.DTO.ImportItemResponseDTO;
import com.conveniencestore.DTO.ImportRequestDTO;
import com.conveniencestore.DTO.ImportResponseDTO;
import com.conveniencestore.DTO.SupplierResponseDTO;
import com.conveniencestore.DTO.UserDTO;
import com.conveniencestore.bus.ImportBUS;
import com.conveniencestore.bus.SupplierBUS;
import com.conveniencestore.constant.ImportStatus;
import com.conveniencestore.gui.utils.ComboItem;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.DialogSubmitListener;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.security.AuthContext;

public class ImportDialog extends JDialog {
    
    
    /* ================= MODE ================= */
    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD = 1;
    private final int mode;
 
    /* ================= FORMAT ================= */
    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /* ================= COMPONENTS ================= */
    private JTextField txtId;
    private JTextField txtImportNumber;
    private JComboBox<ComboItem<Long>> cbbSupplier;
    private JTextField txtSupplier;
    private JTextField txtStaff;
    private JTextField txtStaffApprove;
    private JTextField txtTotalAmount;
    private JTextArea txtNote;
    private JLabel lblIsDeleted;
    private JTextField txtCreatedAt;
    private JTextField txtUpdatedAt;
    private JLabel lblImportStatus;
    private ImportItemPanel importItemPanel;
    private CustomButton btnSave;
    private CustomButton btnEdit;
    private CustomButton btnClose;

    /* ================= THEME ================= */
    private static final Color PRIMARY = new Color(22, 163, 74);
    private static final Color PRIMARY_DARK = new Color(21, 128, 61);
    private static final Color BORDER = new Color(187, 247, 208);
    private static final Color LABEL_COLOR = new Color(22, 101, 52);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private Map<String, JPanel> rows = new LinkedHashMap<>();
    private ImportResponseDTO dto;
    private List<ImportItemResponseDTO> importItems;
    private List <ImportItemRequestDTO> listImportItem = new ArrayList<>();
    private UserDTO employee; 
    private ImportBUS importBUS = new ImportBUS();
    private DialogSubmitListener<ImportResponseDTO> listener;
    private Long selectedSupplierId = null;
    private BigDecimal total = BigDecimal.ZERO;



    /* ================= CONSTRUCTOR ================= */
    public ImportDialog(
            JFrame parent,
            int mode,
            ImportResponseDTO dto,
            List<ImportItemResponseDTO> importItems,
            DialogSubmitListener<ImportResponseDTO> listener) {
        super(parent, true);
        this.mode = mode;
        this.dto = dto;
        this.importItems = importItems;
        this.listener = listener;

        setTitle(getTitleByMode());
        setSize(760, 720);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(Color.WHITE);

        add(createHeader(), BorderLayout.NORTH);
        add(createScrollableForm(), BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);

        if (dto != null)
            bindDTO(dto);
        applyMode();
        initEvents() ;
        setVisible(true);
    }

    /* ================= HEADER ================= */
    private JPanel createHeader() {
        JLabel title = new JLabel(getTitleByMode());
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_DARK);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        panel.setBackground(Color.WHITE);
        panel.add(title);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY));
        return panel;
    }

    /* ================= SCROLL FORM ================= */
    private JScrollPane createScrollableForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // ===== Fields =====
        txtId = createTextField();
        txtImportNumber = createTextField();
        cbbSupplier = createSupplierCombo();
        txtStaff = createTextField();
        txtStaffApprove = createTextField();
        lblImportStatus = createStatusLabel();
        lblIsDeleted = createStatusLabel();
        txtCreatedAt = createTextField();
        txtUpdatedAt = createTextField();
        txtNote = createTextArea();
        txtTotalAmount = createTextField();
        txtSupplier = createTextField();

        // ===== Rows =====
        addRow(form, "ID", txtId);
        addRow(form, "Mã đơn", txtImportNumber);
        addRow(form, "Nhà cung cấp", txtSupplier);
        addRow(form, "Chọn nhà cung cấp", cbbSupplier);
        addRow(form, "Người tạo", txtStaff);
        addRow(form, "Người duyệt", txtStaffApprove);
        addRow(form, "Trạng thái đơn", lblImportStatus);
        addRow(form, "Xóa", lblIsDeleted);
        addRow(form, "Ngày tạo", txtCreatedAt);
        addRow(form, "Ngày cập nhật", txtUpdatedAt);
        addRow(form, "Ghi chú", new JScrollPane(txtNote));
        addSectionTitle(form, "Danh sách sản phẩm");

        importItemPanel = new ImportItemPanel();
        
        importItemPanel.setImportItemListener(items -> {
            listImportItem = items;
            recalculateTotal();
        });


        form.add(importItemPanel);
        form.add(Box.createVerticalStrut(12));

        addSectionTitle(form, "Thanh toán");
        form.add(Box.createVerticalStrut(12));
        addRow(form, "Tổng tiền", txtTotalAmount);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, Integer.MAX_VALUE));

        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));

        return scroll;
    }

    /* ================= ROW UTILS ================= */
    private void addRow(JPanel parent, String label, Component field) {
        JPanel row = new JPanel(new BorderLayout(10, 6));
        row.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(LABEL_COLOR);
        lbl.setPreferredSize(new Dimension(150, 36));

        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);

        parent.add(row);
        parent.add(Box.createVerticalStrut(6));

        rows.put(label, row);
    }

    private void addSectionTitle(JPanel parent, String title) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JLabel lbl = new JLabel("\t << " + title + " >>");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lbl.setForeground(PRIMARY_DARK);
        lbl.setBorder(BorderFactory.createEmptyBorder(12, 0, 6, 0));

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 1));
        accent.setBackground(PRIMARY);
        accent.setOpaque(true);

        wrapper.add(accent, BorderLayout.WEST);
        wrapper.add(lbl, BorderLayout.CENTER);
        wrapper.setBackground(new Color(240, 253, 244));
        wrapper.setOpaque(true);
        wrapper.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        parent.add(wrapper);
    }

    /* ================= FIELD FACTORY ================= */
    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(FIELD_FONT);
        txt.setPreferredSize(new Dimension(200, 36));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        return txt;
    }

    private JComboBox<ComboItem<Long>> createSupplierCombo() {
        JComboBox<ComboItem<Long>> cb = new JComboBox<>();
        if(mode == MODE_VIEW){
            cb.setEnabled(false);
            return cb;
        }
        

        cb.addItem(new ComboItem<>(null, "Chọn nhà cung cấp"));
        cb.setSelectedIndex(0);

        new SwingWorker<List<SupplierResponseDTO>, Void>() {
            @Override
            protected List<SupplierResponseDTO> doInBackground() {
                return new SupplierBUS().getAll(); 
            }

            @Override
            protected void done() {
                try {
                    for (SupplierResponseDTO s : get()) {
                        cb.addItem(new ComboItem<>(s.getId(), s.getName()));
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "Không tải được nhà cung cấp");
                }
            }
        }.execute();

        return cb;
    }

    private JTextArea createTextArea() {
        JTextArea area = new JTextArea(4, 20);
        area.setFont(FIELD_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(new Color(240, 253, 244));
        area.setBorder(BorderFactory.createLineBorder(BORDER));
        return area;
    }

    private JLabel createStatusLabel() {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setFont(FIELD_FONT);
        lbl.setOpaque(true);
        lbl.setPreferredSize(new Dimension(120, 36));
        lbl.setBorder(BorderFactory.createLineBorder(BORDER));
        return lbl;
    }

    /* ================= BUTTONS ================= */
    private JPanel createButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        btnSave = new CustomButton("Lưu",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/save.png")), 18, 18));
        btnEdit = new CustomButton("Sửa",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/edit.png")), 18, 18));
        btnClose = new CustomButton("Đóng", null);

        btnSave.setBackgroundColor(PRIMARY);
        btnEdit.setBackgroundColor(PRIMARY_DARK);

        panel.add(btnEdit);
        panel.add(btnSave);
        panel.add(btnClose);
        return panel;
    }

    /* ================= MODE ================= */
    private void applyMode() {
        switch (mode) {
            case MODE_VIEW -> {
                importItemPanel.setViewData(importItems);
                hideRow("Chọn nhà sản xuất");
                setViewOnly();
                btnSave.setVisible(false);
                btnEdit.setVisible(false);
            }
            case MODE_ADD -> {
                importItemPanel.setAddMode();
                hideRow("ID");
                hideRow("Trạng thái đơn");
                hideRow("Xóa");
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                hideRow("Người duyệt");
                txtSupplier.setEnabled(false);
                txtStaff.setEnabled(false);
                btnEdit.setVisible(false);
                employee = AuthContext.get();
                txtImportNumber.setText(importBUS.generateImportNumber());
                txtImportNumber.setEnabled(false);
                txtStaff.setText(
                        employee != null ? employee.getFullName() + " (" + employee.getUsername() + ")" : "N/A");
                txtStaff.setEnabled(false);
                txtTotalAmount.setEnabled(false);

                
            }
     
        }
    }

    private void setViewOnly() {
        for (Component c : rows.values()) {
            c.setEnabled(false);
        }
        txtNote.setEnabled(false);
    }

    private void hideRow(String key) {
        JPanel row = rows.get(key);
        if (row != null)
            row.setVisible(false);
    }

    /* ================= STATUS CUSTOM ================= */
    private void setImportStatus(ImportStatus status) {
        lblImportStatus.setText(status.getDisplayName());
        lblImportStatus.setForeground(new Color(22, 101, 52));
        lblImportStatus.setBackground(new Color(220, 252, 231));
    }

    private void setIsDeleted(int value) {
        boolean active = value == 0;
        lblIsDeleted.setText(active ? "Tồn tại" : "Đã xóa");
        lblIsDeleted.setBackground(
                active ? new Color(220, 252, 231) : new Color(254, 226, 226));
    }

    private void selectComboById(JComboBox<ComboItem<Long>> combo, Long id) {
        if (id == null)
            return;

        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboItem<Long> item = combo.getItemAt(i);
            if (item != null && id.equals(item.getValue())) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    /* ================= BIND DTO ================= */
    private void bindDTO(ImportResponseDTO dto) {

        // ===== ID & NUMBER =====
        txtId.setText(dto.getId() != null ? dto.getId().toString() : "");
        txtImportNumber.setText(dto.getImportNumber() != null ? dto.getImportNumber() : "");
        txtSupplier.setText(dto.getSupplierName());

        // ===== SUPPLIER & STAFF =====
        selectComboById(cbbSupplier, dto.getSupplierId());
        txtStaff.setText(dto.getStaffName() != null ? dto.getStaffName() : "");
        txtStaffApprove.setText(dto.getApprovedByName() != null ? dto.getApprovedByName(): "");
        // ===== TOTAL AMOUNT =====
        txtTotalAmount.setText(
                dto.getTotalAmount() != null
                        ? dto.getTotalAmount().toString()
                        : "0");

        // ===== NOTE =====
        txtNote.setText(dto.getNote() != null ? dto.getNote() : "");

        // ===== STATUS =====
        setImportStatus(dto.getStatus());
        setIsDeleted(dto.getIsDeleted());

        // ===== TIME =====
        if (dto.getCreatedAt() != null) {
            txtCreatedAt.setText(dto.getCreatedAt().format(UI_DATE));
        } else {
            txtCreatedAt.setText("");
        }

        if (dto.getUpdatedAt() != null) {
            txtUpdatedAt.setText(dto.getUpdatedAt().format(UI_DATE));
        } else {
            txtUpdatedAt.setText("");
        }
    }

    private String getTitleByMode() {
        return switch (mode) {
            case MODE_ADD -> "Tạo hóa đơn";
            default -> "Xem hóa đơn";
        };
    }

        // Tính toán Tổng tiền
    private void recalculateTotal() {

        if (listImportItem != null) {
            for (ImportItemRequestDTO item : listImportItem) {
                if (item.getTotalPrice() != null) {
                    total = total.add(item.getTotalPrice());
                }
            }
        }


        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        txtTotalAmount.setText(total.toPlainString());
    }

    
    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void initEvents() {
        cbbSupplier.addActionListener(e -> {
            ComboItem<Long> item = (ComboItem<Long>) cbbSupplier.getSelectedItem();

     
            if (item == null || item.getValue() == null) {
                return;
            }

            importItemPanel.setSupplier(item.getValue()); // chỉ truyền ID
            selectedSupplierId = item.getValue();
            txtSupplier.setText(item.toString());
        });

        btnSave.addActionListener(e -> {
            btnSave.setEnabled(false);
            try {
                String importNumber = txtImportNumber.getText().trim();
                String note = txtNote.getText().trim();
                
                if(selectedSupplierId == null){
                    showError("Vui lòng chọn nhà sản xuất");
                    return ;
                }
                                
                if (note!=null && note.length() > 200) {
                    showError("Mô tả không được vượt quá 200 ký tự");
                    return;
                }

                if(listImportItem == null || listImportItem.isEmpty()){
                    showError("Hãy chọn sản phẩm");
                    return;
                }

                ImportRequestDTO importrequest = new ImportRequestDTO();
                importrequest.setImportNumber(importNumber);
                importrequest.setSupplierId(selectedSupplierId);
                importrequest.setStaffId(employee.getId());
                importrequest.setTotalAmount(total);
                importrequest.setNote(note);

                ImportResponseDTO created = importBUS.createImport(importrequest, listImportItem);

                if (listener != null)
                    listener.onSubmit(created);

                dispose();

                
            } catch(RuntimeException  ex) {
                showError(ex.getMessage());
            } finally {
                 btnSave.setEnabled(true);
            }

        });
        

    }


}
