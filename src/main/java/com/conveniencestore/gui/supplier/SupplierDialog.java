package com.conveniencestore.gui.supplier;

import com.conveniencestore.DTO.SupplierRequestDTO;
import com.conveniencestore.DTO.SupplierResponseDTO;
import com.conveniencestore.bus.SupplierBUS;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.DialogSubmitListener;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.util.ValidationUtil;
import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class SupplierDialog extends JDialog {

    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD = 1;
    public static final int MODE_EDIT = 2;

    private final int mode;
    private final SupplierResponseDTO dto;

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JTextArea txtAddress;
    private JLabel lblStatus;
    private JTextField txtCreatedAt;
    private JTextField txtUpdatedAt;
    private JTextArea txtNote;
    private CustomButton btnAdd;
    private CustomButton btnEdit;

    // ===== GREEN THEME =====
    private static final Color PRIMARY = new Color(22, 163, 74);
    private static final Color PRIMARY_DARK = new Color(21, 128, 61);
    private static final Color BORDER = new Color(187, 247, 208);
    private static final Color LABEL_COLOR = new Color(22, 101, 52);

    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ===== STYLE =====
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private final Map<String, JPanel> rows = new LinkedHashMap<>();
    private DialogSubmitListener<SupplierResponseDTO> listener;
    private SupplierBUS bus = new SupplierBUS();

    public SupplierDialog(
            JFrame parent,
            int mode,
            SupplierResponseDTO dto,
            DialogSubmitListener<SupplierResponseDTO> listener) {
        super(parent, true);
        this.mode = mode;
        this.dto = dto;
        this.listener = listener;

        getContentPane().setBackground(Color.WHITE);

        setTitle(getTitleByMode());
        setSize(540, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(12, 12));

        add(createHeader(), BorderLayout.NORTH);
        add(createForm(), BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);

        if (dto != null)
            bindDTO(dto);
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
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY));

        return panel;
    }

    // ================= FORM =================
    private JPanel createForm() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        wrapper.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);

        txtId = createTextField();
        txtName = createTextField();
        txtEmail = createTextField();
        txtPhone = createTextField();
        txtAddress = createTextArea();
        txtNote = createTextArea();
        lblStatus = createStatusLabel();
        txtCreatedAt = createTextField();
        txtUpdatedAt = createTextField();

        addRow(form, "ID", txtId);
        addRow(form, "Tên nhà cung cấp", txtName);
        addRow(form, "Email", txtEmail);
        addRow(form, "Số điện thoại", txtPhone);
        addRow(form, "Địa chỉ", new JScrollPane(txtAddress));
        addRow(form, "Ghi chú", new JScrollPane(txtNote));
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
        lbl.setPreferredSize(new Dimension(140, 36));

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
        JTextArea area = new JTextArea(3, 20);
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

    // ================= BUTTONS =================
    private JPanel createButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));
        panel.setBackground(Color.WHITE);

        btnAdd = new CustomButton(
                "Thêm",
                ImageUtil.scaleIcon(new ImageIcon(getClass().getResource("/icon/plus.png")), 18, 18));
        btnEdit = new CustomButton(
                "Sửa",
                ImageUtil.scaleIcon(new ImageIcon(getClass().getResource("/icon/edit.png")), 18, 18));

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
                txtName.setText("");
                txtEmail.setText("");
                txtPhone.setText("");
                txtAddress.setText("");
                txtNote.setText("");

                hideRow("Trạng thái");
                hideRow("ID");
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");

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
        txtId.setEditable(false);
        txtName.setEditable(false);
        txtEmail.setEditable(false);
        txtPhone.setEditable(false);
        txtAddress.setEditable(false);
        txtCreatedAt.setEditable(false);
        txtUpdatedAt.setEditable(false);

        txtId.setFocusable(false);
        txtName.setFocusable(false);
        txtEmail.setFocusable(false);
        txtPhone.setFocusable(false);
        txtAddress.setFocusable(false);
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

        lblStatus.setText(active ? "Đang hoạt động" : "Ngưng hoạt động");
        lblStatus.setForeground(active ? new Color(22, 101, 52) : new Color(153, 27, 27));
        lblStatus.setBackground(active ? new Color(220, 252, 231) : new Color(254, 226, 226));
    }

    private String getTitleByMode() {
        return switch (mode) {
            case MODE_ADD -> "Thêm nhà cung cấp";
            case MODE_EDIT -> "Sửa nhà cung cấp";
            default -> "Xem nhà cung cấp";
        };
    }

    private void bindDTO(SupplierResponseDTO dto) {
        txtId.setText(dto.getId() == null ? "" : dto.getId().toString());
        txtName.setText(dto.getName());
        txtEmail.setText(dto.getEmail());
        txtPhone.setText(dto.getPhone());
        txtAddress.setText(dto.getAddress());
        txtNote.setText(dto.getNote());
        txtCreatedAt.setText(dto.getCreatedAt() == null ? "" : dto.getCreatedAt().format(UI_DATE));
        txtUpdatedAt.setText(dto.getUpdatedAt() == null ? "" : dto.getUpdatedAt().format(UI_DATE));
        setIsDeleted(dto.getIsDeleted());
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
                // Lấy dữ liệu

                String name = txtName.getText().trim();
                String mail = txtEmail.getText().trim();
                String phone = txtPhone.getText().trim();
                String address = txtAddress.getText().trim();
                String note = txtNote.getText().trim();

                // Kiểm tra dữ liệu
                if (name.isEmpty() || mail.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                    showError("Không được để trống");
                    return;
                }

                if (address.length() > 200) {
                    showError("Địa chỉ không được vượt quá 200 ký tự");
                    return;
                }

                if (note.isEmpty() == false && note.length() > 200) {
                    showError("Mô tả không được vượt quá 200 ký tự ");
                    return;
                }

                if (ValidationUtil.isValidEmail(mail) == false) {
                    JOptionPane.showMessageDialog(this,
                            "Hãy nhập đúng định dạng mail!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (ValidationUtil.isValidPhoneVN(phone) == false) {
                    JOptionPane.showMessageDialog(this,
                            "Hãy nhập đúng số điện thoại!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                // ===== 3. TẠO REQUEST DTO =====
                SupplierRequestDTO requestDTO = new SupplierRequestDTO();
                requestDTO.setName(name);
                requestDTO.setEmail(mail);
                requestDTO.setPhone(phone);
                requestDTO.setAddress(address);
                requestDTO.setIsDeleted(0);

                if (note.isEmpty()) {
                    requestDTO.setNote(null);
                } else {
                    requestDTO.setNote(note);
                }

                // ===== 4. GỌI BUS =====
                SupplierResponseDTO createdDTO = bus.create(requestDTO);

                // ===== 5. TRẢ DTO RA NGOÀI =====
                if (listener != null) {
                    listener.onSubmit(createdDTO);
                }

                // ===== 6. THÀNH CÔNG =====
                JOptionPane.showMessageDialog(
                        this,
                        "Thêm nhà cung cấp thành công",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();

            } catch (RuntimeException ex) {
                // BUS trả lỗi
                showError(ex.getMessage());
            } finally{
                btnAdd.setEnabled(true);
            }
        });

        btnEdit.addActionListener(e -> {
            btnEdit.setEnabled(false);
            // Lưu vô database
            try {
                // Lấy dữ liệu

                String name = txtName.getText().trim();
                String mail = txtEmail.getText().trim();
                String phone = txtPhone.getText().trim();
                String address = txtAddress.getText().trim();
                String note = txtNote.getText().trim();

                // Kiểm tra dữ liệu
                if (name.isEmpty() || mail.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                    showError("Không được để trống");
                    return;
                }

                if (address.length() > 200) {
                    showError("Địa chỉ không được vượt quá 200 ký tự");
                    return;
                }

                if (note.isEmpty() == false && note.length() > 200) {
                    showError("Mô tả không được vượt quá 200 ký tự ");
                    return;
                }

                if (ValidationUtil.isValidEmail(mail) == false) {
                    JOptionPane.showMessageDialog(this,
                            "Hãy nhập đúng định dạng mail!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (ValidationUtil.isValidPhoneVN(phone) == false) {
                    JOptionPane.showMessageDialog(this,
                            "Hãy nhập đúng số điện thoại!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                // ===== 3. TẠO REQUEST DTO =====
                SupplierRequestDTO requestDTO = new SupplierRequestDTO();
                requestDTO.setId(dto.getId());
                requestDTO.setName(name);
                requestDTO.setEmail(mail);
                requestDTO.setPhone(phone);
                requestDTO.setAddress(address);

                if (note.isEmpty()) {
                    requestDTO.setNote(null);
                } else {
                    requestDTO.setNote(note);
                }

                // ===== 4. GỌI BUS =====
                SupplierResponseDTO updatedDTO = bus.update(requestDTO);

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
            } finally{
                btnEdit.setEnabled(true);
            }

        });
    }

}
