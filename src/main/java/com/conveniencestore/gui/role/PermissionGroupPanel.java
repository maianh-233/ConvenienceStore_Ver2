package com.conveniencestore.gui.role;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.conveniencestore.DTO.PermissionDTO;

/**
 * PermissionGroupPanel
 * --------------------
 * Panel hiển thị các permission của một group (ví dụ: ORDER, CUSTOMER, EMPLOYEE...)
 * Mỗi permission được hiển thị dưới dạng một checkbox
 */
class PermissionGroupPanel extends JPanel {

    private final String groupCode;
    private final List<PermissionDTO> permissions = new ArrayList<>();
    private final Map<Long, JCheckBox> checkBoxes = new HashMap<>();

    public PermissionGroupPanel(String groupCode, String groupName, Color primaryColor) {
        this.groupCode = groupCode;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primaryColor, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        setBackground(Color.WHITE);

        // Title
        JLabel lblTitle = new JLabel(groupName);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);

        // Checkbox rows (will be populated later)
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
        actionPanel.setBackground(Color.WHITE);

        add(actionPanel, BorderLayout.CENTER);
    }

    /**
     * Set danh sách permission để hiển thị
     */
    public void setPermissions(List<PermissionDTO> perms) {
        this.permissions.clear();
        this.checkBoxes.clear();

        // Xóa toàn bộ checkbox cũ
        JPanel actionPanel = (JPanel) getComponent(1);
        actionPanel.removeAll();

        this.permissions.addAll(perms);

        // Tạo checkbox mới cho từng permission
        for (PermissionDTO permission : perms) {
            JPanel permissionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            permissionRow.setBackground(Color.WHITE);

            JCheckBox cb = new JCheckBox(permission.getName());
            cb.setBackground(Color.WHITE);
            cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            cb.setSelected(permission.getIsActive() == 1);

            checkBoxes.put(permission.getId(), cb);
            permissionRow.add(cb);

            actionPanel.add(permissionRow);
        }

        actionPanel.revalidate();
        actionPanel.repaint();
    }

    /**
     * Lấy danh sách permission ID được check
     */
    public List<Long> getCheckedPermissionIds() {
        List<Long> checked = new ArrayList<>();
        for (Map.Entry<Long, JCheckBox> entry : checkBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                checked.add(entry.getKey());
            }
        }
        return checked;
    }

    /**
     * Set trạng thái editable cho toàn bộ checkbox
     */
    public void setEditable(boolean editable) {
        checkBoxes.values().forEach(cb -> cb.setEnabled(editable));
    }

    /**
     * Lấy group code
     */
    public String getGroupCode() {
        return groupCode;
    }
}
