package com.conveniencestore.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.conveniencestore.DTO.RoleResponseDTO;
import com.conveniencestore.bus.RoleBUS;
import com.conveniencestore.constant.PermissionAction;
import com.conveniencestore.gui.role.RoleDialog;
import com.conveniencestore.gui.utils.ButtonPanelUtil;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.HeaderPanelUtil;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.SearchPanelUtil;
import com.conveniencestore.gui.utils.TableUtil;
import com.conveniencestore.security.SecurityContextHolder;
import com.conveniencestore.security.UserPermissionContext;



public class PanelRole extends JPanel {
        private JFrame parentFrame;
        // ================= HEADER =================
        private String titlePanel = "Quản lý phân quyền";
        private CustomButton btnReload;

        // ================= SEARCH =================
        private JTextField txtSearch;
        private CustomButton btnSearch;

        // ================= BUTTON ACTION =================
        private CustomButton btnView;
        private CustomButton btnAdd;
        private CustomButton btnDelete;
        private CustomButton btnEdit;
        private CustomButton btnRestore;

        // ================= TABLE =================
        private JTable table;

        private final RoleBUS roleBUS = new RoleBUS();
        private DefaultTableModel tableModel;
        private List<RoleResponseDTO> datas = new ArrayList<>();


        public PanelRole(JFrame parentFrame) {
                this.parentFrame = parentFrame;
                initComponent();
                initLayout();
                initEvent();
                loadTableData();
                applyRole();
        }

        private URL getIconUrl(String path) {
                return getClass().getResource(path);

        }

        // ================= KHỞI TẠO COMPONENT =================
        private void initComponent() {

                // ===== HEADER =====
                btnReload = new CustomButton(
                                "Reload",
                                ImageUtil.scaleIcon(
                                                new ImageIcon(getIconUrl("/icon/load.png")), 18, 18));

                // ===== SEARCH =====
                txtSearch = new JTextField(20);
                btnSearch = new CustomButton(
                                "Tìm Kiếm",
                                ImageUtil.scaleIcon(
                                                new ImageIcon(getIconUrl("/icon/search.png")), 18, 18));

                // ===== BUTTON ACTION =====
                btnView = new CustomButton("Xem", loadIcon("see"));
                btnAdd = new CustomButton("Thêm", loadIcon("plus"));
                btnDelete = new CustomButton("Xóa", loadIcon("delete"));
                btnEdit = new CustomButton("Sửa", loadIcon("edit"));
                btnRestore = btnRestore = new CustomButton("Restore", loadIcon("restore"));

                // ===== TABLE =====
                table = new JTable();
                TableUtil.style(table);

                tableModel = new DefaultTableModel(
                                new Object[] {
                                                "ID",
                                                "Role Name",
                                                "Trạng Thái"

                                }, 0) {
                        @Override
                        public boolean isCellEditable(int row, int column) {
                                return false;
                        }
                };

                table.setModel(tableModel);
                TableUtil.style(table);

        }

        private void applyRole() {

		UserPermissionContext ctx = SecurityContextHolder.get();
                btnView.setVisible(ctx.hasPermission("ROLE", PermissionAction.VIEW));
		btnAdd.setVisible(ctx.hasPermission("ROLE", PermissionAction.CREATE));
		btnEdit.setVisible(ctx.hasPermission("ROLE", PermissionAction.UPDATE));
		btnDelete.setVisible(ctx.hasPermission("ROLE", PermissionAction.DELETE));
		btnRestore.setVisible(ctx.hasPermission("ROLE", PermissionAction.RESTORE));

	}

        // ================= LAYOUT =================
        private void initLayout() {

                setLayout(new BorderLayout(10, 10));
                setOpaque(false);
                setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

                // ================= TOP =================
                JPanel topPanel = new JPanel();
                topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
                topPanel.setOpaque(false);

                // Header
                topPanel.add(
                                HeaderPanelUtil.createHeaderPanel(titlePanel, btnReload));
                topPanel.add(Box.createVerticalStrut(10));

                // Search + Filter

                topPanel.add(
                                SearchPanelUtil.createSearchPanel(txtSearch, btnSearch));
                topPanel.add(Box.createVerticalStrut(10));

                // Button action
                JPanel actionPanel = ButtonPanelUtil.createButtonPanel(
                                                btnView,
                                                btnAdd,
                                                btnDelete,
                                                btnEdit,
                                                btnRestore
                                );
                topPanel.add(actionPanel);

                add(topPanel, BorderLayout.NORTH);

                // ================= CENTER (TABLE) =================
                JScrollPane scrollPane = new JScrollPane(table);
                scrollPane.getViewport().setBackground(Color.WHITE);
                scrollPane.setBorder(
                                BorderFactory.createLineBorder(new Color(229, 231, 235)));

                add(scrollPane, BorderLayout.CENTER);

        }

        // ================= HELPER =================
        private Icon loadIcon(String name) {
                return ImageUtil.scaleIcon(
                                new ImageIcon(getIconUrl("/icon/" + name + ".png")),
                                18, 18);
        }

        private void loadTableData() {
                datas = roleBUS.getAll();

                tableModel.setRowCount(0); // clear table

                for (RoleResponseDTO u : datas) {
                        tableModel.addRow(new Object[] {
                                        u.getId(),
                                        u.getName(),
                                        u.getIsActive() == 1 ? "Hoạt động" : "Ngưng"

                        });
                }

        }

        private void loadTableDataWithSearch(String keyword) {
                datas = roleBUS.search(keyword);

                tableModel.setRowCount(0); // clear table

                for (RoleResponseDTO u : datas) {
                        tableModel.addRow(new Object[] {
                                        u.getId(),
                                        u.getName(),
                                        u.getIsActive() == 1 ? "Hoạt động" : "Ngưng"
                        });
                }

        }

        // ACTION EVENT
        private void initEvent() {
                // TEST ADD
                btnAdd.addActionListener(e -> {
                        RoleDialog dialog = new RoleDialog(
                                        parentFrame,
                                        RoleDialog.MODE_ADD, 
                                        null);
                        
                        dialog.setOnSaveListener(savedRole -> {
                                loadTableData();
                        });
                });

                // TEST EDIT
                btnEdit.addActionListener(e -> {
                        int selectedRow = table.getSelectedRow();

                        if (selectedRow == -1) {
                                JOptionPane.showMessageDialog(this,
                                                "Vui lòng chọn một dòng trước!",
                                                "Thông báo",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        RoleResponseDTO dto = datas.get(selectedRow);
                        RoleDialog dialog = new RoleDialog(
                                        parentFrame,
                                        RoleDialog.MODE_EDIT, 
                                        dto);
                        
                        dialog.setOnSaveListener(updatedRole -> {
                                loadTableData();
                        });
                });

                // TEST DELETE
                btnDelete.addActionListener(e -> {
                        int selectedRow = table.getSelectedRow();

                        if (selectedRow == -1) {
                                JOptionPane.showMessageDialog(this,
                                                "Vui lòng chọn một dòng trước!",
                                                "Thông báo",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        RoleResponseDTO dto = datas.get(selectedRow);
                        if (dto.getIsActive() == 0) {
                                JOptionPane.showMessageDialog(this,
                                                "Đối tượng đã bị xóa!",
                                                "Thông báo",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        int confirm = JOptionPane.showConfirmDialog(this,
                                        "Bạn có chắc chắn muốn xóa đối tượng này?",
                                        "Xác nhận",
                                        JOptionPane.YES_NO_OPTION);

                        if (confirm == JOptionPane.YES_OPTION) {
                                try {
                                        roleBUS.delete(dto.getId());
                                        dto.setIsActive(0);
                                        datas.set(selectedRow, dto);
                                        tableModel.setValueAt("Ngưng", selectedRow, 2);
                                        JOptionPane.showMessageDialog(this,
                                                        "Xóa đối tượng thành công!",
                                                        "Thông báo",
                                                        JOptionPane.INFORMATION_MESSAGE);
                                } catch (Exception ex) {
                                        JOptionPane.showMessageDialog(this,
                                                        "Xóa thất bại!",
                                                        "Lỗi",
                                                        JOptionPane.ERROR_MESSAGE);
                                }
                        }
                });

                // TEST RESTORE
                btnRestore.addActionListener(e -> {
                        int selectedRow = table.getSelectedRow();

                        if (selectedRow == -1) {
                                JOptionPane.showMessageDialog(this,
                                                "Vui lòng chọn một dòng trước!",
                                                "Thông báo",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        RoleResponseDTO dto = datas.get(selectedRow);
                        if (dto.getIsActive() == 1) {
                                JOptionPane.showMessageDialog(this,
                                                "Đối tượng đang hạt động!",
                                                "Thông báo",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        int confirm = JOptionPane.showConfirmDialog(this,
                                        "Bạn có chắc chắn muốn khôi phục đối tượng này?",
                                        "Xác nhận",
                                        JOptionPane.YES_NO_OPTION);

                        if (confirm == JOptionPane.YES_OPTION) {
                                try {
                                        roleBUS.restore(dto.getId());
                                        dto.setIsActive(1);
                                        datas.set(selectedRow, dto);
                                        tableModel.setValueAt("Hoạt động", selectedRow, 2);
                                        JOptionPane.showMessageDialog(this,
                                                        "Khôi phục đối tượng thành công!",
                                                        "Thông báo",
                                                        JOptionPane.INFORMATION_MESSAGE);
                                } catch (Exception ex) {
                                        JOptionPane.showMessageDialog(this,
                                                        "Khôi phục thất bại!",
                                                        "Lỗi",
                                                        JOptionPane.ERROR_MESSAGE);
                                }
                        }
                });

                // TEST VIEW
                btnView.addActionListener(e -> {
                        int selectedRow = table.getSelectedRow();

                        if (selectedRow == -1) {
                                JOptionPane.showMessageDialog(this,
                                                "Vui lòng chọn một dòng trước!",
                                                "Thông báo",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        RoleResponseDTO dto = datas.get(selectedRow);
                        new RoleDialog(
                                        parentFrame,
                                        RoleDialog.MODE_VIEW,
                                        dto);
                });

                // SEARCH
                btnSearch.addActionListener(e -> {
                        String keyword = txtSearch.getText().trim();
                        if (keyword.isEmpty()) {
                                return;
                        } else {
                                loadTableDataWithSearch(keyword);
                        }
                });

                // RELOAD
                btnReload.addActionListener(e -> {
                        txtSearch.setText("");
                        loadTableData();
                });
        }

}
