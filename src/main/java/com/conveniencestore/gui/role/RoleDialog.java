package com.conveniencestore.gui.role;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

import com.conveniencestore.DTO.PermissionDTO;
import com.conveniencestore.DTO.RoleRequestDTO;
import com.conveniencestore.DTO.RoleResponseDTO;
import com.conveniencestore.bus.RoleBUS;
import com.conveniencestore.bus.RolePermissionBUS;
import com.conveniencestore.entity.Role;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.ModernScrollBarUI;

public class RoleDialog extends JDialog {

    /* ========== CALLBACK INTERFACE ========== */
    public interface OnSaveListener {
        void onSave(RoleResponseDTO savedRole);
    }

    /* ========== MODE ========== */
    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD  = 1;
    public static final int MODE_EDIT = 2;

    private final int mode;
    private Long roleId;  // ID của role (nếu edit) hoặc null (nếu add)

    /* ========== CALLBACK ========== */
    private OnSaveListener onSaveListener;

    /* ========== THEME ========== */
    private static final Color PRIMARY       = new Color(22, 163, 74);
    private static final Color PRIMARY_DARK  = new Color(21, 128, 61);
    private static final Color BORDER        = new Color(187, 247, 208);
    private static final Color LABEL_COLOR   = new Color(22, 101, 52);

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    /* ========== COMPONENT ========== */
    private JTextField txtRoleName;
    private JLabel lblStatus;
    private JPanel permissionContainer;

    private CustomButton btnSave;
    private CustomButton btnClose;

    /* ========== BUSINESS LOGIC ========== */
    private final RoleBUS roleBUS = new RoleBUS();
    private final RolePermissionBUS rolePermissionBUS = new RolePermissionBUS();

    /* ========== DATA ========== */
    private Map<String, PermissionGroupPanel> permissionGroupPanels;
    private List<String> groupCodes = List.of(
        "ORDER", "CUSTOMER", "EMPLOYEE", "SUPPLIER",
        "UNIT", "CATEGORY", "PRODUCT", "IMPORT",
        "EXPORT", "PROMOTION", "ROLE"
    );

    /* ========== CONSTRUCTOR ========== */
    public RoleDialog(Frame owner, int mode, RoleResponseDTO dto) {
        super(owner, true);
        this.mode = mode;
        this.roleId = dto != null ? dto.getId() : null;

        setTitle(getDialogTitle());
        setSize(620, 680);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(Color.WHITE);

        add(createHeader(), BorderLayout.NORTH);
        add(createFormScroll(), BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);

        // Tải permission từ database
        loadPermissionsFromDatabase();

        if (dto != null) {
            bindDTO(dto);
        }

        applyMode();
        setVisible(true);
    }

    /* ================= LOAD PERMISSIONS FROM DATABASE ================= */
    private void loadPermissionsFromDatabase() {
        // Kiểm tra xem có role ID để tải permission cụ thể không
        if (roleId != null) {
            for (String groupCode : groupCodes) {
                PermissionGroupPanel panel = getPermissionGroupPanel(groupCode);
                if (panel != null) {
                    try {
                        List<PermissionDTO> permissions = rolePermissionBUS.getPermissionsByGroupCode(roleId, groupCode);
                        panel.setPermissions(permissions);
                    } catch (Exception e) {
                        System.err.println("Lỗi khi tải permission cho group: " + groupCode);
                        e.printStackTrace();
                    }
                }
            }
        } else {
            // Nếu là mode ADD (roleId null), tải toàn bộ permission nhưng không check bất cứ cái nào
            for (String groupCode : groupCodes) {
                PermissionGroupPanel panel = getPermissionGroupPanel(groupCode);
                if (panel != null) {
                    try {
                        // Với ADD mode, chưa có roleId nên tạo role ID giả để lấy toàn bộ permission
                        List<PermissionDTO> permissions = rolePermissionBUS.getPermissionsByGroupCode(0L, groupCode);
                        panel.setPermissions(permissions);
                    } catch (Exception e) {
                        System.err.println("Lỗi khi tải permission cho group: " + groupCode);
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private PermissionGroupPanel getPermissionGroupPanel(String groupCode) {
        for (Component c : permissionContainer.getComponents()) {
            if (c instanceof PermissionGroupPanel pg && pg.getGroupCode().equals(groupCode)) {
                return pg;
            }
        }
        return null;
    }

    /* ================= HEADER ================= */
    private JPanel createHeader() {
        JLabel title = new JLabel(getDialogTitle());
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

        txtRoleName = createTextField();
        lblStatus = createStatusLabel();

        addRow(form, "Tên chức vụ", txtRoleName);
        addRow(form, "Trạng thái", lblStatus);

        form.add(Box.createVerticalStrut(10));
        form.add(createPermissionSection());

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
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel lbl = new JLabel(label);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(LABEL_COLOR);
        lbl.setPreferredSize(new Dimension(150, 36));

        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);

        parent.add(row);
        parent.add(Box.createVerticalStrut(6));
    }

    /* ================= FIELD FACTORY ================= */
    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(FIELD_FONT);

        Dimension size = new Dimension(200, 36);
        txt.setPreferredSize(size);
        txt.setMinimumSize(size);
        txt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)
        ));
        return txt;
    }

    private JLabel createStatusLabel() {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setFont(FIELD_FONT);
        lbl.setOpaque(true);
        lbl.setPreferredSize(new Dimension(120, 36));
        lbl.setBorder(BorderFactory.createLineBorder(BORDER));
        return lbl;
    }

    public void setIsActiveStatus(int value) {
        boolean active = value == 1;

        lblStatus.setText(active ? "Hoạt động" : "Ngưng hoạt động");
        lblStatus.setForeground(active ? new Color(22, 101, 52) : new Color(153, 27, 27));
        lblStatus.setBackground(active ? new Color(220, 252, 231) : new Color(254, 226, 226));
    }

    /* ================= PERMISSION ================= */
    private JPanel createPermissionSection() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JLabel title = new JLabel("Phân quyền");
        title.setFont(LABEL_FONT);
        title.setForeground(LABEL_COLOR);
        title.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        permissionContainer = new JPanel();
        permissionContainer.setLayout(new BoxLayout(permissionContainer, BoxLayout.Y_AXIS));
        permissionContainer.setBackground(Color.WHITE);
        permissionGroupPanels = new HashMap<>();

        Map<String, String> groupNames = new LinkedHashMap<>();
        groupNames.put("ORDER", "Đơn hàng");
        groupNames.put("CUSTOMER", "Khách hàng");
        groupNames.put("EMPLOYEE", "Nhân viên");
        groupNames.put("SUPPLIER", "Nhà cung cấp");
        groupNames.put("UNIT", "Đơn vị tính");
        groupNames.put("CATEGORY", "Danh mục");
        groupNames.put("PRODUCT", "Sản phẩm");
        groupNames.put("IMPORT", "Nhập hàng");
        groupNames.put("EXPORT", "Xuất hàng");
        groupNames.put("PROMOTION", "Khuyến mãi");
        groupNames.put("ROLE", "Chức vụ");

        for (Map.Entry<String, String> entry : groupNames.entrySet()) {
            PermissionGroupPanel panel = new PermissionGroupPanel(entry.getKey(), entry.getValue(), PRIMARY);
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            permissionContainer.add(panel);
            permissionContainer.add(Box.createVerticalStrut(10));
            permissionGroupPanels.put(entry.getKey(), panel);
        }

        JScrollPane scroll = new JScrollPane(permissionContainer);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.setPreferredSize(new Dimension(0, 360));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        wrapper.add(title, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);

        return wrapper;
    }

    /* ================= BUTTONS ================= */
    private JPanel createButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        btnSave = new CustomButton("Lưu");
        btnClose = new CustomButton("Đóng");

        btnSave.setBackgroundColor(PRIMARY);
        btnClose.setBackgroundColor(new Color(229, 231, 235));

        btnClose.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> handleSave());

        panel.add(btnClose);
        panel.add(btnSave);

        return panel;
    }

    /* ================= SAVE ACTION ================= */
    private void handleSave() {
        try {
            String roleName = txtRoleName.getText().trim();

            if (roleName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập tên chức vụ", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Lấy danh sách permission được check
            List<Long> activePermissionIds = new ArrayList<>();
            for (PermissionGroupPanel panel : permissionGroupPanels.values()) {
                activePermissionIds.addAll(panel.getCheckedPermissionIds());
            }

            if (mode == MODE_ADD) {
                // Thêm mới role
                RoleRequestDTO roleDTO = new RoleRequestDTO();
                roleDTO.setName(roleName);
                roleDTO.setIsActive(1);

                RoleResponseDTO savedRole = roleBUS.create(roleDTO);

                if (savedRole != null) {
                    // Lưu role_permission
                    Role role = new Role();
                    role.setId(savedRole.getId());
                    rolePermissionBUS.saveOrUpdateRolePermissions(role, activePermissionIds);

                    JOptionPane.showMessageDialog(this, "Thêm chức vụ thành công", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Gọi listener nếu có
                    if (onSaveListener != null) {
                        onSaveListener.onSave(savedRole);
                    }
                    
                    dispose();
                }
            } else if (mode == MODE_EDIT) {
                // Cập nhật role
                RoleRequestDTO roleDTO = new RoleRequestDTO();
                roleDTO.setId(roleId);
                roleDTO.setName(roleName);
                roleDTO.setIsActive(1);

                RoleResponseDTO updatedRole = roleBUS.update(roleDTO);

                if (updatedRole != null) {
                    // Cập nhật role_permission
                    Role role = new Role();
                    role.setId(updatedRole.getId());
                    rolePermissionBUS.saveOrUpdateRolePermissions(role, activePermissionIds);

                    JOptionPane.showMessageDialog(this, "Cập nhật chức vụ thành công", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    
                    // Gọi listener nếu có
                    if (onSaveListener != null) {
                        onSaveListener.onSave(updatedRole);
                    }
                    
                    dispose();
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi lưu: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* ================= MODE ================= */
    private void applyMode() {
        boolean editable = mode != MODE_VIEW;

        txtRoleName.setEditable(editable);
        btnSave.setVisible(editable);

        for (Component c : permissionContainer.getComponents()) {
            if (c instanceof PermissionGroupPanel pg) {
                pg.setEditable(editable);
            }
        }
    }

    private String getDialogTitle() {
        return switch (mode) {
            case MODE_ADD  -> "Thêm chức vụ";
            case MODE_EDIT -> "Sửa chức vụ";
            default        -> "Chi tiết chức vụ";
        };
    }

    private void bindDTO(RoleResponseDTO dto) {
        txtRoleName.setText(dto.getName());
        setIsActiveStatus(dto.getIsActive());
    }

    /* ================= SETTER ================= */
    public void setOnSaveListener(OnSaveListener listener) {
        this.onSaveListener = listener;
    }
}
