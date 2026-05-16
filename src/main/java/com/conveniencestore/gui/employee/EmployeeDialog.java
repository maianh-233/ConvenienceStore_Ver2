package com.conveniencestore.gui.employee;

import com.conveniencestore.DTO.UserResponseDTO;
import com.conveniencestore.gui.utils.ComboItem;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.DialogSubmitListener;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.util.ValidationUtil;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import com.conveniencestore.DTO.RoleResponseDTO;
import com.conveniencestore.DTO.UserRequestDTO;
import com.conveniencestore.bus.RoleBUS;
import com.conveniencestore.bus.UserBUS;

public class EmployeeDialog extends JDialog {

    /* ========== MODE ========== */
    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD = 1;
    public static final int MODE_EDIT = 2;

    private final int mode;
    private final UserResponseDTO dto;
    private UserBUS bus = new UserBUS();

    private DialogSubmitListener<UserResponseDTO> listener;

    /* ========== COMPONENT ========== */
    private JLabel lblImg;
    private CustomButton btnChonAnh;
    private JTextField txtId, txtUsername, txtFullName;
    private JTextField txtEmail, txtPhone;
    private JSpinner spDob;
    private JTextField txtCreatedAt, txtUpdatedAt;
    private JComboBox<ComboItem<Integer>> cbbGender;
    private JComboBox<ComboItem<Long>> cbbRole;
    private JLabel lblActive;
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
    private File selectedImageFile;
    private boolean isImageChanged = false;

    /* ========== CONSTRUCTOR ========== */
    public EmployeeDialog(
            JFrame parent,
            int mode,
            UserResponseDTO dto,
            DialogSubmitListener<UserResponseDTO> listener) {
        super(parent, true);
        this.mode = mode;
        this.dto = dto;
        this.listener = listener;

        setTitle(getTitleByMode());
        setSize(650, 720);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(Color.WHITE);

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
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

    /* ================= CONTENT ================= */
    private JScrollPane createContent() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(Color.WHITE);

        root.add(createImagePanel());
        root.add(Box.createVerticalStrut(10));
        root.add(createFormPanel());

        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        return scroll;
    }

    /* ================= IMAGE PANEL ================= */
    private void setEmployeeImage(String imgPath) {
        ImageIcon icon;

        if (imgPath != null) {
            icon = new ImageIcon(getClass().getResource(imgPath));
        } else {
            icon = new ImageIcon(getClass().getResource("/icon/imguser.jpg"));
        }

        lblImg.setIcon(
                ImageUtil.scaleIcon(icon, 150, 150));
    }

    private JPanel createImagePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        lblImg = new JLabel();
        lblImg.setPreferredSize(new Dimension(170, 170));
        lblImg.setMaximumSize(new Dimension(170, 170));
        lblImg.setBorder(BorderFactory.createLineBorder(BORDER));
        lblImg.setHorizontalAlignment(SwingConstants.CENTER);
        lblImg.setAlignmentX(Component.CENTER_ALIGNMENT);

        // set ảnh mặc định
        setEmployeeImage(null);

        btnChonAnh = new CustomButton(
                "Chọn ảnh",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/image.png")),
                        16, 16));
        btnChonAnh.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblImg);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnChonAnh);

        return panel;
    }

    /* ================= FORM ================= */
    private JPanel createFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(0, 16, 10, 16));

        txtId = createTextField();
        txtUsername = createTextField();
        txtFullName = createTextField();
        spDob = new JSpinner(new SpinnerDateModel(
                new Date(),
                null,
                null,
                Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spDob, "dd/MM/yyyy");
        spDob.setEditor(editor);
        spDob.setFont(FIELD_FONT);
        spDob.setPreferredSize(new Dimension(200, 36));
        txtEmail = createTextField();
        txtPhone = createTextField();
        txtCreatedAt = createTextField();
        txtUpdatedAt = createTextField();
        cbbGender = createGenderCombo();
        cbbRole = createRoleCombo();
        lblActive = createStatusLabel();

        addRow(form, "ID", txtId);
        addRow(form, "Mã nhân viên", txtUsername);
        addRow(form, "Họ tên", txtFullName);
        addRow(form, "Ngày sinh", spDob);
        addRow(form, "Email", txtEmail);
        addRow(form, "SĐT", txtPhone);
        addRow(form, "Giới tính", cbbGender);
        addRow(form, "Chức vụ", cbbRole);
        addRow(form, "Trạng thái", lblActive);
        addRow(form, "Ngày tạo", txtCreatedAt);
        addRow(form, "Ngày cập nhật", txtUpdatedAt);

        return form;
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

    private JLabel createStatusLabel() {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setFont(FIELD_FONT);
        lbl.setOpaque(true);
        lbl.setBorder(BorderFactory.createLineBorder(BORDER));
        return lbl;
    }

    private JComboBox<ComboItem<Integer>> createGenderCombo() {

        JComboBox<ComboItem<Integer>> combo = new JComboBox<>();
        combo.addItem(new ComboItem<>(0, "Nam"));
        combo.addItem(new ComboItem<>(1, "Nữ"));

        return combo;
    }

    private JComboBox<ComboItem<Long>> createRoleCombo() {
        RoleBUS rolebus = new RoleBUS();
        List<RoleResponseDTO> list = rolebus.getAll();

        JComboBox<ComboItem<Long>> combo = new JComboBox<>();

        for (RoleResponseDTO role : list) {
            combo.addItem(new ComboItem<>(
                    role.getId(),
                    role.getName()));
        }

        return combo;
    }

    private <T> void selectComboByValue(JComboBox<ComboItem<T>> combo, T value) {
        if (value == null) {
            combo.setSelectedIndex(0);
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
    private void bindDTO(UserResponseDTO dto) {
        txtId.setText(String.valueOf(dto.getId()));
        txtUsername.setText(dto.getUsername());
        txtFullName.setText(dto.getFullName());
        // Set date of birth
        if (dto.getDateOfBirth() != null) {
            Date dob = java.sql.Date.valueOf(dto.getDateOfBirth());
            spDob.setValue(dob);
        }
        txtEmail.setText(dto.getEmail());
        txtPhone.setText(dto.getPhone());
        selectComboByValue(cbbGender, dto.getGender());
        selectComboByValue(cbbRole, dto.getRoleId());

        // Set avatar image
        if (dto.getImgUrl() != null && !dto.getImgUrl().isEmpty()) {
            try {
                URL imageUrl = new URL(dto.getImgUrl());
                Image image = ImageIO.read(imageUrl);

                if (image != null) {
                    Image scaled = image.getScaledInstance(
                            150, 150, Image.SCALE_SMOOTH);
                    lblImg.setIcon(new ImageIcon(scaled));
                } else {
                    System.out.println("ImageIO đọc ảnh = null");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

        lblActive.setText(dto.getActive() == 1 ? "Hoạt động" : "Ngưng hoạt động");
        lblActive.setBackground(dto.getActive() == 1
                ? new Color(220, 252, 231)
                : new Color(254, 226, 226));

        txtCreatedAt.setText(dto.getCreatedAt() == null ? "" : dto.getCreatedAt().format(UI_DATE));
        txtUpdatedAt.setText(dto.getUpdatedAt() == null ? "" : dto.getUpdatedAt().format(UI_DATE));
    }

    /* ================= MODE ================= */
    private void applyMode() {
        switch (mode) {
            case MODE_VIEW -> {
                rows.values().forEach(r -> r.setEnabled(false));
                btnAdd.setVisible(false);
                btnEdit.setVisible(false);
                btnChonAnh.setVisible(false);
            }
            case MODE_ADD -> {
                hideRow("Trạng thái");
                hideRow("ID");
                hideRow("Mã nhân viên");
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                txtId.setEnabled(false);
                btnEdit.setVisible(false);
            }
            case MODE_EDIT -> {
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                txtUsername.setEnabled(false);
                txtId.setEnabled(false);
                btnAdd.setVisible(false);
            }
        }
    }

    private void hideRow(String key) {
        JPanel row = rows.get(key);
        if (row != null)
            row.setVisible(false);
    }

    private String getTitleByMode() {
        return switch (mode) {
            case MODE_ADD -> "Thêm nhân viên";
            case MODE_EDIT -> "Sửa nhân viên";
            default -> "Xem nhân viên";
        };
    }

    /* ================= BUTTON ================= */
    private JPanel createButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(Color.WHITE);

        btnAdd = new CustomButton("Thêm",
                ImageUtil.scaleIcon(new ImageIcon(getClass().getResource("/icon/plus.png")), 18, 18));

        btnEdit = new CustomButton("Sửa",
                ImageUtil.scaleIcon(new ImageIcon(getClass().getResource("/icon/edit.png")), 18, 18));

        panel.add(btnEdit);
        panel.add(btnAdd);
        return panel;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void initEvent() {
        btnChonAnh.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Chọn ảnh đại diện");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Image files (*.jpg, *.jpeg, *.png)",
                    "jpg", "jpeg", "png"));

            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
                return;

            File file = chooser.getSelectedFile();
            if (file == null || !file.exists()) {
                showError("File không hợp lệ");
                return;
            }

            // Giới hạn 5MB
            if (file.length() > 5 * 1024 * 1024) {
                showError("Ảnh không được vượt quá 5MB");
                return;
            }

            try {
                ImageIcon preview = new ImageIcon(file.getAbsolutePath());
                Image scaled = preview.getImage()
                        .getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                lblImg.setIcon(new ImageIcon(scaled));

                selectedImageFile = file;
                isImageChanged = true;

            } catch (Exception ex) {
                showError("Không thể hiển thị ảnh");
            }
        });

        btnAdd.addActionListener(e -> {
            btnAdd.setEnabled(false);
            try {
                String fullName = txtFullName.getText().trim();
                Date dob = (Date) spDob.getValue();
                String email = txtEmail.getText().trim();
                String phone = txtPhone.getText().trim();

                if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    showError("Không được để trống thông tin");
                    return;
                }

                if (ValidationUtil.isValidEmail(email) == false) {
                    JOptionPane.showMessageDialog(this,
                            "Hãy nhập đúng định dạng mail!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    txtEmail.requestFocus();
                    return;
                }

                if (ValidationUtil.isValidPhoneVN(phone) == false) {
                    JOptionPane.showMessageDialog(this,
                            "Hãy nhập đúng số điện thoại!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    txtPhone.requestFocus();
                    return;
                }

                int gender = ((ComboItem<Integer>) cbbGender.getSelectedItem()).getValue();
                Long roleId = ((ComboItem<Long>) cbbRole.getSelectedItem()).getValue();

                UserRequestDTO requestDTO = new UserRequestDTO();
                requestDTO.setFullName(fullName);
                requestDTO.setEmail(email);
                requestDTO.setPhone(phone);
                requestDTO.setGender(gender);
                requestDTO.setDateOfBirth(
                        dob.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
                
                

                UserResponseDTO createdDTO = bus.create(requestDTO,roleId);

                // Upload avatar nếu có
                if (selectedImageFile != null) {
                    createdDTO = bus.updateUserAvatar(
                            selectedImageFile,
                            createdDTO.getId(),
                            null);
                }

                if (listener != null) {
                    listener.onSubmit(createdDTO);
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Thêm nhân viên thành công",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();

            } catch (RuntimeException ex) {
                showError(ex.getMessage());
            }finally{
                btnAdd.setEnabled(true);
            }
        });

        btnEdit.addActionListener(e -> {
            btnEdit.setEnabled(false);
            // Lưu vô database
            try {
                String fullName = txtFullName.getText().trim();
                Date dob = (Date) spDob.getValue();
                String email = txtEmail.getText().trim();
                String phone = txtPhone.getText().trim();
                int gender = dto.getGender();
                Long role = dto.getRoleId();

                Object selectedGender = cbbGender.getSelectedItem();
                if (selectedGender instanceof ComboItem<?>) {
                    @SuppressWarnings("unchecked")
                    ComboItem<Integer> item = (ComboItem<Integer>) selectedGender;
                    gender = item.getValue();
                }

                Object selectedRole = cbbRole.getSelectedItem();

                if (selectedRole instanceof ComboItem<?>) {
                    @SuppressWarnings("unchecked")
                    ComboItem<Long> item = (ComboItem<Long>) selectedRole;
                    role = item.getValue();
                }

                // ===== VALIDATE CƠ BẢN =====
                if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Không được để trống thông tin!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (!ValidationUtil.validateDob(dob)) {
                    JOptionPane.showMessageDialog(this,
                            "Ngày sinh không hợp lệ!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (fullName.length() > 50) {
                    showError("Tên không được vượt quá 50 ký tự");
                    txtFullName.requestFocus();
                    return;
                }

                if (ValidationUtil.isValidEmail(email) == false) {
                    JOptionPane.showMessageDialog(this,
                            "Hãy nhập đúng định dạng mail!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    txtEmail.requestFocus();
                    return;
                }

                if (ValidationUtil.isValidPhoneVN(phone) == false) {
                    JOptionPane.showMessageDialog(this,
                            "Hãy nhập đúng số điện thoại!",
                            "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    txtPhone.requestFocus();
                    return;
                }

                // ===== 3. TẠO REQUEST DTO =====
                UserRequestDTO requestDTO = new UserRequestDTO();
                requestDTO.setId(dto.getId());
                requestDTO.setFullName(fullName);
                requestDTO.setEmail(email);
                requestDTO.setPhone(phone);
                LocalDate localDob = dob.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
                requestDTO.setDateOfBirth(localDob);
                requestDTO.setGender(gender);
                requestDTO.setRoleId(role);

                // ===== 4. GỌI BUS =====
                UserResponseDTO updatedDTO = bus.updateInfor(requestDTO);

                // ===== UPDATE AVATAR (NẾU CÓ) =====
                if (isImageChanged && selectedImageFile != null) {
                    updatedDTO = bus.updateUserAvatar(
                            selectedImageFile,
                            dto.getId(),
                            dto.getImgUrlID());
                }

                // ===== 5. TRẢ DTO RA NGOÀI =====
                if (listener != null) {
                    listener.onSubmit(updatedDTO);
                }

                // ===== 6. THÀNH CÔNG =====
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật thông tin nhân viên thành công",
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

