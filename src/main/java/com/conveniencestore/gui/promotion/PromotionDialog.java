package com.conveniencestore.gui.promotion;

import com.conveniencestore.DTO.PromotionResponseDTO;
import com.conveniencestore.constant.CustomerTier;
import com.conveniencestore.constant.PromotionType;
import com.conveniencestore.gui.utils.ComboItem;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.DialogSubmitListener;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.util.ValidationUtil;
import java.time.LocalDateTime;
import java.time.ZoneId;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import com.conveniencestore.DTO.PromotionRequestDTO;
import com.conveniencestore.bus.PromotionBUS;

public class PromotionDialog extends JDialog {

    /* ========== MODE ========== */
    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD = 1;
    public static final int MODE_EDIT = 2;

    private final int mode;
    private final PromotionResponseDTO dto;

    /* ========== COMPONENT ========== */
    private JTextField txtId, txtName, txtValue, txtCode;

    private JSpinner spStartAt, spEndAt;
    private JTextField txtMaxUses, txtMinOrderAmount;
    private JTextField txtCreatedAt, txtUpdatedAt;

    private JComboBox<ComboItem<PromotionType>> cbbType;
    private JComboBox<ComboItem<CustomerTier>> cbbCustomerTier;

    private JTextArea txtNote;
    private JLabel lblStatus;

    private CustomButton btnAdd, btnEdit;

    /* ========== THEME ========== */
    private static final Color PRIMARY = new Color(22, 163, 74);
    private static final Color PRIMARY_DARK = new Color(21, 128, 61);
    private static final Color BORDER = new Color(187, 247, 208);
    private static final Color LABEL_COLOR = new Color(22, 101, 52);

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /* ========== ROW MAP ========== */
    private final Map<String, JPanel> rows = new LinkedHashMap<>();
    private DialogSubmitListener<PromotionResponseDTO> listener;
    private PromotionBUS bus = new PromotionBUS();

    /* ========== CONSTRUCTOR ========== */
    public PromotionDialog(
            JFrame parent,
            int mode,
            PromotionResponseDTO dto,
            DialogSubmitListener<PromotionResponseDTO> listener) {
        super(parent, true);
        this.mode = mode;
        this.dto = dto;
        this.listener = listener;

        setTitle(getTitleByMode());
        setSize(620, 680);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(Color.WHITE);

        add(createHeader(), BorderLayout.NORTH);
        add(createFormScroll(), BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);

        if (dto != null)
            bindDTO(dto);
        applyMode();
        initEvent();
        setVisible(true);
    }

    /* ================= HEADER ================= */
    private JPanel createHeader() {
        JLabel title = new JLabel(getTitleByMode());
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_DARK);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY));
        panel.add(title);

        return panel;
    }

    /* ================= FORM + SCROLL ================= */
    private JScrollPane createFormScroll() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        txtId = createTextField();
        txtCode = createTextField();
        txtName = createTextField();
        txtValue = createTextField();
        cbbType = createPromotionCombo();

        spStartAt = new JSpinner(new SpinnerDateModel(
                new Date(),
                null,
                null,
                Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor1 = new JSpinner.DateEditor(spStartAt, "dd/MM/yyyy");
        spStartAt.setEditor(editor1);
        spStartAt.setFont(FIELD_FONT);
        spStartAt.setPreferredSize(new Dimension(200, 36));

        spEndAt = new JSpinner(new SpinnerDateModel(
                new Date(),
                null,
                null,
                Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor2 = new JSpinner.DateEditor(spEndAt, "dd/MM/yyyy");
        spEndAt.setEditor(editor2);
        spEndAt.setFont(FIELD_FONT);
        spEndAt.setPreferredSize(new Dimension(200, 36));

        lblStatus = createStatusLabel();
        cbbCustomerTier = createCustomerTierCombo();
        txtMaxUses = createTextField();
        txtMinOrderAmount = createTextField();
        txtNote = createTextArea();
        txtCreatedAt = createTextField();
        txtUpdatedAt = createTextField();

        addRow(form, "ID", txtId);
        addRow(form, "Code", txtCode);
        addRow(form, "Tên khuyến mãi", txtName);
        addRow(form, "Loại", cbbType);
        addRow(form, "Giá trị", txtValue);
        addRow(form, "Bắt đầu", spStartAt);
        addRow(form, "Kết thúc", spEndAt);
        addRow(form, "Trạng thái", lblStatus);
        addRow(form, "Hạng KH áp dụng", cbbCustomerTier);
        addRow(form, "Số lượt tối đa", txtMaxUses);
        addRow(form, "Đơn tối thiểu", txtMinOrderAmount);
        addRow(form, "Ghi chú", new JScrollPane(txtNote));
        addRow(form, "Ngày tạo", txtCreatedAt);
        addRow(form, "Ngày cập nhật", txtUpdatedAt);

        form.add(Box.createVerticalStrut(10));

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        return scroll;
    }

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

        btnAdd = new CustomButton("Thêm",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/plus.png")), 18, 18));

        btnEdit = new CustomButton("Sửa",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/edit.png")), 18, 18));

        btnAdd.setBackgroundColor(PRIMARY);
        btnEdit.setBackgroundColor(PRIMARY_DARK);

        panel.add(btnEdit);
        panel.add(btnAdd);
        return panel;
    }

    /* ================= MODE ================= */
    private void applyMode() {
        switch (mode) {
            case MODE_VIEW -> {
                setViewOnly();
                btnAdd.setVisible(false);
                btnEdit.setVisible(false);
            }
            case MODE_ADD -> {
                hideRow("Trạng thái");
                hideRow("ID");
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                txtId.setEnabled(false);
                btnEdit.setVisible(false);
            }
            case MODE_EDIT -> {
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                txtId.setEnabled(false);
                txtCode.setEnabled(false);
                btnAdd.setVisible(false);
            }
        }
    }

    private void setViewOnly() {
        for (Component c : rows.values()) {
            c.setEnabled(false);
        }
        txtNote.setEditable(false);
    }

    private void hideRow(String key) {
        JPanel row = rows.get(key);
        if (row != null)
            row.setVisible(false);
    }

    private <T> void selectComboByValue(JComboBox<ComboItem<T>> combo, T value) {
        if (value == null) {
            combo.setSelectedIndex(0); // thường là "Tất cả"
            return;
        }

        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboItem<T> item = combo.getItemAt(i);
            if (item != null && value.equals(item.getValue())) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    /* ================= DTO ================= */
    private void bindDTO(PromotionResponseDTO dto) {
        txtId.setText(dto.getId() == null ? "" : dto.getId().toString());
        txtCode.setText(dto.getCode());
        txtName.setText(dto.getName());

        // FIX ComboBox
        selectComboByValue(cbbType, dto.getType());
        selectComboByValue(cbbCustomerTier, dto.getCustomerTier());

        txtValue.setText(dto.getValue() == null ? "" : dto.getValue().toString());

        if (dto.getStartAt() != null) {
            Date startDate = Date.from(
                    dto.getStartAt()
                            .atZone(ZoneId.systemDefault())
                            .toInstant());
            spStartAt.setValue(startDate);
        }

        if (dto.getEndAt() != null) {
            Date endDate = Date.from(
                    dto.getEndAt()
                            .atZone(ZoneId.systemDefault())
                            .toInstant());
            spEndAt.setValue(endDate);
        }

        txtMaxUses.setText(dto.getMaxUses() == null ? "" : dto.getMaxUses().toString());
        txtMinOrderAmount.setText(dto.getMinOrderAmount() == null ? "" : dto.getMinOrderAmount().toString());
        txtNote.setText(dto.getNote());
        txtCreatedAt.setText(dto.getCreatedAt() == null ? "" : dto.getCreatedAt().format(UI_DATE));
        txtUpdatedAt.setText(dto.getUpdatedAt() == null ? "" : dto.getUpdatedAt().format(UI_DATE));

        setStatus(dto);
    }

    private void setStatus(PromotionResponseDTO dto) {
        boolean active = dto.getIsActive() == 1
                && (dto.getEndAt() == null || dto.getEndAt().isAfter(java.time.LocalDateTime.now()));

        lblStatus.setText(active ? "Hoạt động" : "Ngưng hoạt động");
        lblStatus.setForeground(active ? new Color(22, 101, 52) : new Color(153, 27, 27));
        lblStatus.setBackground(active ? new Color(220, 252, 231) : new Color(254, 226, 226));
    }

    private String getTitleByMode() {
        return switch (mode) {
            case MODE_ADD -> "Thêm khuyến mãi";
            case MODE_EDIT -> "Sửa khuyến mãi";
            default -> "Xem khuyến mãi";
        };
    }

    private JComboBox<ComboItem<CustomerTier>> createCustomerTierCombo() {
        JComboBox<ComboItem<CustomerTier>> combo = new JComboBox<>();

        combo.addItem(new ComboItem<>(null, "Chọn hạng khách hàng"));

        for (CustomerTier status : CustomerTier.values()) {
            combo.addItem(
                    new ComboItem<>(status, status.getDisplayName()));
        }

        return combo;
    }

    private JComboBox<ComboItem<PromotionType>> createPromotionCombo() {
        JComboBox<ComboItem<PromotionType>> combo = new JComboBox<>();

        combo.addItem(new ComboItem<>(null, "Chọn loại khuyến mãi"));

        for (PromotionType status : PromotionType.values()) {
            combo.addItem(
                    new ComboItem<>(status, status.getDisplayName()));
        }

        return combo;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void initEvent() {
        btnAdd.addActionListener(e -> {
            btnAdd.setEnabled(false);
            // Lưu vô database
            try {
                // Lấy thông tin cần thiết
                String code = txtCode.getText().trim();
                String name = txtName.getText().trim();
                String valueStr = txtValue.getText().trim();
                String maxUsesStr = txtMaxUses.getText().trim();
                String minOrderStr = txtMinOrderAmount.getText().trim();
                String note = txtNote.getText().trim();

                // Type
                PromotionType type = null;
                Object selectedType = cbbType.getSelectedItem();
                if (selectedType instanceof ComboItem<?>) {
                    @SuppressWarnings("unchecked")
                    ComboItem<PromotionType> item = (ComboItem<PromotionType>) selectedType;
                    type = item.getValue();
                }

                if (type == null) {
                    showError("Loại khuyến mãi phải được chọn");
                    return;
                }

                // Customer tier
                CustomerTier tier = null;
                Object selectedTier = cbbCustomerTier.getSelectedItem();
                if (selectedTier instanceof ComboItem<?>) {
                    @SuppressWarnings("unchecked")
                    ComboItem<CustomerTier> item = (ComboItem<CustomerTier>) selectedTier;
                    tier = item.getValue();
                }

                if (tier == null) {
                    showError("Hạng khách phải được chọn");
                    return;
                }

                Date startDate = (Date) spStartAt.getValue();
                Date endDate = (Date) spEndAt.getValue();

                // ===== CODE =====
                if (code.isEmpty()) {
                    showError("Mã khuyến mãi không được để trống");
                    return;
                }

                if (code.length() < 5 || code.length() > 100) {
                    showError("Mã khuyến mãi phải từ 5 đến 100 ký tự");
                    return;
                }

                // ===== NAME =====
                if (name.isEmpty()) {
                    showError("Tên khuyến mãi không được để trống");
                    return;
                }

                if (name.length() < 5 || name.length() > 100) {
                    showError("Tên khuyến mãi phải từ 5 đến 100 ký tự");
                    return;
                }

                // ===== NOTE =====
                if (!note.isEmpty() && note.length() > 255) {
                    showError("Ghi chú không được vượt quá 255 ký tự");
                    txtNote.requestFocus();
                    return;
                }

                if (ValidationUtil.isValidDateRange(startDate, endDate) == false) {
                    showError("Vui lòng chọn ngày bắt đầu và ngày kết thúc phù hợp");
                    return;
                }

                Integer maxUses = null;
                if (!maxUsesStr.isEmpty()) {
                    try {
                        maxUses = Integer.parseInt(maxUsesStr);
                        if (maxUses < 0) {
                            showError("Số lượt tối đa phải ≥ 0");
                            return;
                        }
                    } catch (NumberFormatException ex) {
                        showError("Số lượt tối đa không hợp lệ");
                        return;
                    }
                }

                BigDecimal minOrderAmount = null;
                if (!minOrderStr.isEmpty()) {
                    try {
                        minOrderAmount = new BigDecimal(minOrderStr);

                        if (minOrderAmount.compareTo(BigDecimal.ZERO) < 0) {
                            showError("Đơn tối thiểu phải ≥ 0");
                            return;
                        }
                    } catch (NumberFormatException ex) {
                        showError("Đơn tối thiểu không hợp lệ");
                        return;
                    }
                }

                BigDecimal value;
                try {
                    value = new BigDecimal(valueStr);

                    // > 0 (áp dụng cho mọi loại)
                    if (value.compareTo(BigDecimal.ZERO) <= 0) {
                        showError("Giá trị khuyến mãi phải > 0");
                        return;
                    }
                    // ===== THEO LOẠI KHUYẾN MÃI =====
                    if (type == PromotionType.PERCENT) {
                        if (value.compareTo(BigDecimal.valueOf(100)) > 0) {
                            showError("Giảm theo phần trăm không được vượt quá 100%");
                            return;
                        }
                    }
                    if (minOrderAmount != null &&
                            value.compareTo(minOrderAmount) > 0) {
                        showError("Giảm tiền không được lớn hơn đơn tối thiểu");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    showError("Giá trị khuyến mãi không hợp lệ");
                    return;
                }

                // ===== 3. TẠO REQUEST DTO =====
                PromotionRequestDTO requestDTO = new PromotionRequestDTO();
                requestDTO.setCode(code);
                requestDTO.setName(name);
                requestDTO.setType(type);
                requestDTO.setValue(value);
                requestDTO.setCustomerTier(tier);
                requestDTO.setMaxUses(maxUses);
                requestDTO.setMinOrderAmount(minOrderAmount);
                requestDTO.setNote(note);
                // Convert Date -> LocalDate
                // ===== START AT =====
                LocalDateTime startAt = startDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .atStartOfDay(); // 00:00:00
                requestDTO.setStartAt(startAt);
                // ===== END AT =====
                LocalDateTime endAt = endDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .atTime(23, 59, 59); // 23:59:59
                requestDTO.setEndAt(endAt);
                // ===== 4. GỌI BUS =====
                PromotionResponseDTO createdDTO = bus.create(requestDTO);
                // ===== 5. TRẢ DTO RA NGOÀI =====
                if (listener != null) {
                    listener.onSubmit(createdDTO);
                }
                // ===== 6. THÀNH CÔNG =====
                JOptionPane.showMessageDialog(
                        this,
                        "Thêm khuyến mãi thành công",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (RuntimeException ex) {
                // BUS trả lỗi
                showError(ex.getMessage());
            } finally {
                btnAdd.setEnabled(true);
            }
        });

        btnEdit.addActionListener(e -> {
            btnEdit.setEnabled(false);
            // Lưu vô database
            try {
                // Lấy thông tin cần thiết
                String name = txtName.getText().trim();
                String valueStr = txtValue.getText().trim();
                String maxUsesStr = txtMaxUses.getText().trim();
                String minOrderStr = txtMinOrderAmount.getText().trim();
                String note = txtNote.getText().trim();

                // Type
                PromotionType type = dto.getType();
                Object selectedType = cbbType.getSelectedItem();
                if (selectedType instanceof ComboItem<?>) {
                    @SuppressWarnings("unchecked")
                    ComboItem<PromotionType> item = (ComboItem<PromotionType>) selectedType;
                    type = item.getValue();
                }

                // Customer tier
                CustomerTier tier = dto.getCustomerTier();
                Object selectedTier = cbbCustomerTier.getSelectedItem();
                if (selectedTier instanceof ComboItem<?>) {
                    @SuppressWarnings("unchecked")
                    ComboItem<CustomerTier> item = (ComboItem<CustomerTier>) selectedTier;
                    tier = item.getValue();
                }

                Date startDate = (Date) spStartAt.getValue();
                Date endDate = (Date) spEndAt.getValue();

                // ===== NAME =====
                if (name.isEmpty()) {
                    showError("Tên khuyến mãi không được để trống");
                    txtName.requestFocus();
                    return;
                }

                if (name.length() < 5 || name.length() > 100) {
                    showError("Tên khuyến mãi phải từ 5 đến 100 ký tự");
                    txtName.requestFocus();
                    return;
                }

                // ===== TYPE =====
                if (type == null) {
                    showError("Vui lòng chọn loại khuyến mãi");
                    return;
                }

                if (tier == null) {
                    showError("Hạng khách phải được chọn");
                    return;
                }

                // ===== NOTE =====
                if (!note.isEmpty() && note.length() > 255) {
                    showError("Ghi chú không được vượt quá 255 ký tự");
                    txtNote.requestFocus();
                    return;
                }

                if (ValidationUtil.isValidDateRange(startDate, endDate) == false) {
                    showError("Vui lòng chọn ngày bắt đầu và ngày kết thúc phù hợp");
                    return;
                }

                Integer maxUses = null;
                if (!maxUsesStr.isEmpty()) {
                    try {
                        maxUses = Integer.parseInt(maxUsesStr);
                        if (maxUses < 0) {
                            showError("Số lượt tối đa phải ≥ 0");
                            txtMaxUses.requestFocus();
                            return;
                        }
                    } catch (NumberFormatException ex) {
                        showError("Số lượt tối đa không hợp lệ");
                        txtMaxUses.requestFocus();
                        return;
                    }
                }

                BigDecimal minOrderAmount = null;
                if (!minOrderStr.isEmpty()) {
                    try {
                        minOrderAmount = new BigDecimal(minOrderStr);

                        if (minOrderAmount.compareTo(BigDecimal.ZERO) < 0) {
                            showError("Đơn tối thiểu phải ≥ 0");
                            txtMinOrderAmount.requestFocus();
                            return;
                        }

                    } catch (NumberFormatException ex) {
                        showError("Đơn tối thiểu không hợp lệ");
                        txtMinOrderAmount.requestFocus();
                        return;
                    }
                }

                BigDecimal value;
                try {
                    value = new BigDecimal(valueStr);

                    // > 0 (áp dụng cho mọi loại)
                    if (value.compareTo(BigDecimal.ZERO) <= 0) {
                        showError("Giá trị khuyến mãi phải > 0");
                        txtValue.requestFocus();
                        return;
                    }

                    // ===== THEO LOẠI KHUYẾN MÃI =====
                    if (type == PromotionType.PERCENT) {
                        if (value.compareTo(BigDecimal.valueOf(100)) > 0) {
                            showError("Giảm theo phần trăm không được vượt quá 100%");
                            txtValue.requestFocus();
                            return;
                        }
                    }

                    if (minOrderAmount != null &&
                            value.compareTo(minOrderAmount) > 0) {
                        showError("Giảm tiền không được lớn hơn đơn tối thiểu");
                        return;
                    }

                } catch (NumberFormatException ex) {
                    showError("Giá trị khuyến mãi không hợp lệ");
                    txtValue.requestFocus();
                    return;
                }
                // ===== 3. TẠO REQUEST DTO =====
                PromotionRequestDTO requestDTO = new PromotionRequestDTO();
                requestDTO.setId(dto.getId());
                requestDTO.setName(name);
                requestDTO.setType(type);
                requestDTO.setValue(value);
                requestDTO.setCustomerTier(tier);
                requestDTO.setMaxUses(maxUses);
                requestDTO.setMinOrderAmount(minOrderAmount);
                requestDTO.setNote(note);
                // Convert Date -> LocalDate
                // ===== START AT =====

                LocalDateTime startAt = startDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .atStartOfDay(); // 00:00:00

                requestDTO.setStartAt(startAt);

                // ===== END AT =====

                LocalDateTime endAt = endDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .atTime(23, 59, 59); // 23:59:59

                requestDTO.setEndAt(endAt);

                // ===== 4. GỌI BUS =====
                PromotionResponseDTO updatedDTO = bus.update(requestDTO);

                // ===== 5. TRẢ DTO RA NGOÀI =====
                if (listener != null) {
                    listener.onSubmit(updatedDTO);
                }

                // ===== 6. THÀNH CÔNG =====
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật thông tin thành công",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();

            } catch (RuntimeException ex) {
                // BUS trả lỗi
                showError(ex.getMessage());
            }finally{
                btnEdit.setEnabled(true);
            }

        });
    }
}

