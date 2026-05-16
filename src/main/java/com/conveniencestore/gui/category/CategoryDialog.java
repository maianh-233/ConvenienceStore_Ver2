package com.conveniencestore.gui.category;

import com.conveniencestore.DTO.CategoryResponseDTO;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.DialogSubmitListener;
import com.conveniencestore.gui.utils.ImageUtil;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import com.conveniencestore.DTO.CategoryRequestDTO;
import com.conveniencestore.bus.CategoryBUS;

public class CategoryDialog extends JDialog {

    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD = 1;
    public static final int MODE_EDIT = 2;

    private final int mode;
    private CategoryResponseDTO dto; 
    private DialogSubmitListener<CategoryResponseDTO> listener;
    private CategoryBUS bus= new CategoryBUS();

    private JTextField txtId;
    private JTextField txtName;
    private JTextArea txtDescription;
    private JLabel lblStatus;
    private JTextField txtCreatedAt;
    private JTextField txtUpdatedAt;

    private CustomButton btnAdd;
    private CustomButton btnEdit;

    // ===== GREEN THEME =====
    private static final Color PRIMARY = new Color(22, 163, 74); // emerald-600
    private static final Color PRIMARY_DARK = new Color(21, 128, 61); // emerald-700

    private static final Color BORDER = new Color(187, 247, 208); // emerald-200
    private static final Color LABEL_COLOR = new Color(22, 101, 52); // emerald-800

    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ===== STYLE =====
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private final Map<String, JPanel> rows = new LinkedHashMap<>();

    public CategoryDialog(
            JFrame parent,
            int mode,
            CategoryResponseDTO dto,
            DialogSubmitListener<CategoryResponseDTO> listener) {
        super(parent, true);
        this.mode = mode;
        this.listener = listener;
        this.dto = dto;

        getContentPane().setBackground(Color.WHITE);

        setTitle(getTitleByMode());
        setSize(540, 540);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(12, 12));

        add(createHeader(), BorderLayout.NORTH);
        add(createForm(), BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);

        if (dto != null) {
            bindDTO(dto);
            
        }

        applyMode();
        initEvent();
        setVisible(true);

    }

    // ================= HEADER =================
    private JPanel createHeader() {
        JLabel title = new JLabel(getTitleByMode());
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_DARK);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);

        panel.add(title);
        panel.setBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY));

        return panel;
    }

    // ================= FORM =================
    private JPanel createForm() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        wrapper.setBackground(Color.WHITE);
        wrapper.setOpaque(true);
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);

        txtId = createTextField();
        txtName = createTextField();
        txtDescription = createTextArea();
        lblStatus = createStatusLabel();
        txtCreatedAt = createTextField();
        txtUpdatedAt = createTextField();

        addRow(form, "ID", txtId);
        addRow(form, "Tên danh mục", txtName);
        addRow(form, "Mô tả", new JScrollPane(txtDescription));
        addRow(form, "Trạng thái", lblStatus);
        addRow(form, "Ngày tạo", txtCreatedAt);
        addRow(form, "Ngày cập nhật", txtUpdatedAt);

        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    private void addRow(JPanel parent, String label, Component field) {
        JPanel row = new JPanel(new BorderLayout(10, 6));
        row.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(LABEL_COLOR);
        lbl.setPreferredSize(new Dimension(120, 36));

        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);

        parent.add(row);
        parent.add(Box.createVerticalStrut(6));

        rows.put(label, row);
    }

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
        area.setBorder(
                BorderFactory.createLineBorder(BORDER));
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

    // ================= BUTTONS =================
    private JPanel createButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));
        panel.setBackground(Color.WHITE);
        panel.setOpaque(true);
        btnAdd = new CustomButton(
                "Thêm",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/plus.png")),
                        18, 18));

        btnEdit = new CustomButton(
                "Sửa",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/edit.png")),
                        18, 18));
        btnAdd.setBackgroundColor(PRIMARY);
        btnEdit.setBackgroundColor(PRIMARY_DARK);

        panel.add(btnEdit);
        panel.add(btnAdd);
        return panel;
    }

    // ================= MODE =================
    private void applyMode() {
        switch (mode) {
            case MODE_VIEW -> {
                setViewOnly();
                btnAdd.setVisible(false);
                btnEdit.setVisible(false);
            }

            case MODE_ADD -> {
                txtId.setText("");
                txtName.setText("");
                txtDescription.setText("");

                hideRow("Trạng thái");
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                hideRow("ID");

                txtId.setEnabled(false);
                btnEdit.setVisible(false);
            }

            case MODE_EDIT -> {
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                txtId.setEnabled(false);
                btnAdd.setVisible(false);
            }
        }
    }

    private void setViewOnly() {
        // TextField
        txtId.setEditable(false);
        txtName.setEditable(false);
        txtCreatedAt.setEditable(false);
        txtUpdatedAt.setEditable(false);

        // TextArea
        txtDescription.setEditable(false);

        // Tắt focus (tránh click vào)
        txtId.setFocusable(false);
        txtName.setFocusable(false);
        txtDescription.setFocusable(false);
        txtCreatedAt.setFocusable(false);
        txtUpdatedAt.setFocusable(false);
    }

    private void hideRow(String key) {
        JPanel row = rows.get(key);
        if (row != null)
            row.setVisible(false);
    }

    // ================= BUSINESS =================
    public void setIsDeleted(int value) {
        boolean active = value == 0;

        lblStatus.setText(active ? "Tồn tại" : "Đã xóa");
        lblStatus.setForeground(
                active ? new Color(22, 101, 52) : new Color(153, 27, 27));
        lblStatus.setBackground(
                active ? new Color(220, 252, 231) : new Color(254, 226, 226));
    }

    private String getTitleByMode() {
        return switch (mode) {
            case MODE_ADD -> "Thêm danh mục";
            case MODE_EDIT -> "Sửa danh mục";
            default -> "Xem danh mục";
        };
    }

    private void bindDTO(CategoryResponseDTO dto) {
        txtId.setText(dto.getId() == null ? "" : dto.getId().toString());
        txtName.setText(dto.getName());
        txtDescription.setText(dto.getDescription());

        txtCreatedAt.setText(
                dto.getCreatedAt() == null
                        ? ""
                        : dto.getCreatedAt().format(UI_DATE));

        txtUpdatedAt.setText(
                dto.getUpdatedAt() == null
                        ? ""
                        : dto.getUpdatedAt().format(UI_DATE));

        setIsDeleted(dto.getIsDeleted());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    // ACTION EVENT
    private void initEvent() {
        btnAdd.addActionListener(e -> {
            btnAdd.setEnabled(false);

            // Lưu vô database
            try {
                            // Lấy dữ liệu
                String name = txtName.getText().trim();
                String description = txtDescription.getText().trim();

                // Kiểm tra
                if (name.isEmpty()) {
                    showError("Tên không được để trống");
                    txtName.requestFocus();
                    return;
                }

                if (name.length() > 50) {
                    showError("Tên không được vượt quá 50 ký tự");
                    txtName.requestFocus();
                    return;
                }

                if (description.length() > 200) {
                    showError("Mô tả không được vượt quá 200 ký tự");
                    txtDescription.requestFocus();
                    return;
                }
                // ===== 3. TẠO REQUEST DTO =====
                CategoryRequestDTO requestDTO = new CategoryRequestDTO();
                requestDTO.setName(name);
                requestDTO.setDescription(description);
                requestDTO.setIsDeleted(0);

                // ===== 4. GỌI BUS =====
                CategoryResponseDTO createdDTO = bus.create(requestDTO);

                // ===== 5. TRẢ DTO RA NGOÀI =====
                if (listener != null) {
                    listener.onSubmit(createdDTO);
                }

                // ===== 6. THÀNH CÔNG =====
                JOptionPane.showMessageDialog(
                        this,
                        "Thêm mới thành công",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();

            } catch (RuntimeException ex) {
                // BUS trả lỗi 
                showError(ex.getMessage());
            }finally{
                btnAdd.setEnabled(true);
            }

        });
        btnEdit.addActionListener(e -> {
            btnEdit.setEnabled(false);


            // Lưu vô database
            try {
                            // Lấy dữ liệu
                String name = txtName.getText().trim();
                String description = txtDescription.getText().trim();

                // Kiểm tra
                if (name.isEmpty()) {
                    showError("Tên không được để trống");
                    txtName.requestFocus();
                    return;
                }

                if (name.length() > 50) {
                    showError("Tên không được vượt quá 50 ký tự");
                    txtName.requestFocus();
                    return;
                }

                if (description.length() > 200) {
                    showError("Mô tả không được vượt quá 200 ký tự");
                    txtDescription.requestFocus();
                    return;
                }
                // ===== 3. TẠO REQUEST DTO =====
                CategoryRequestDTO requestDTO = new CategoryRequestDTO();
                requestDTO.setId(dto.getId());
                requestDTO.setName(name);
                requestDTO.setDescription(description);

                // ===== 4. GỌI BUS =====
                CategoryResponseDTO updatedDTO = bus.update(requestDTO);

                // ===== 5. TRẢ DTO RA NGOÀI =====
                if (listener != null) {
                    listener.onSubmit(updatedDTO);
                }

                // ===== 6. THÀNH CÔNG =====
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật thành công",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();

            } catch (RuntimeException ex) {
                // BUS trả lỗi 
                showError(ex.getMessage());
            } finally {
                // ===== 7. ENABLE LẠI NÚT =====
                btnEdit.setEnabled(true);
            }

        });
    }

}
