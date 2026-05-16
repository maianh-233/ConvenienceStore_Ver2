package com.conveniencestore.gui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import com.conveniencestore.DTO.UserResponseDTO;
import com.conveniencestore.bus.UserBUS;
import com.conveniencestore.constant.PermissionAction;
import com.conveniencestore.gui.employee.EmployeeDialog;
import com.conveniencestore.gui.employee.EmployeeStatPanel;
import com.conveniencestore.gui.utils.ButtonPanelUtil;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.HeaderPanelUtil;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.gui.utils.PaginationUtil;
import com.conveniencestore.gui.utils.SearchPanelUtil;
import com.conveniencestore.gui.utils.TableUtil;
import com.conveniencestore.security.SecurityContextHolder;
import com.conveniencestore.security.UserPermissionContext;

public class PanelEmployee extends JPanel {
	private JFrame parentFrame;
	// ================= HEADER =================
	private String titlePanel = "Quản lý nhân viên";
	private CustomButton btnReload;
	// ================= STAT =================
	private EmployeeStatPanel employeeStatPanel;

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

	// ================= PAGINATION =================
	private CustomButton btnPrev;
	private CustomButton btnNext;

	// ================= DATA =================
	private final UserBUS userBUS = new UserBUS();
	private DefaultTableModel tableModel;

	// ================= PAGINATION STATE =================
	private int currentPage = 1;
	private final int pageSize = 10;
	private int totalPages = 1;

	private List<UserResponseDTO> datas = new ArrayList<>();
	private Object[] countUserStatus = new Object[2];

	public PanelEmployee(JFrame parentFrame) {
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
		btnRestore = new CustomButton("Restore", loadIcon("restore"));

		// ===== TABLE =====
		table = new JTable();
		tableModel = new DefaultTableModel(
				new Object[] {
						"ID",
						"Tên nhân viên",
						"Chức vụ",
						"Trạng thái"
				}, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		table.setModel(tableModel);
		TableUtil.style(table);

		// ===== PAGINATION =====
		btnPrev = new CustomButton(
				"Trước",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/previous.png")), 16, 16));

		btnNext = new CustomButton(
				"Sau",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/next.png")), 16, 16));

		// ===== STAT PANEL =====
		employeeStatPanel = new EmployeeStatPanel();

		countUserStatus = userBUS.countUserStatus();
		employeeStatPanel.setcardActiveEmployee((Long) countUserStatus[0]);
		employeeStatPanel.setcardUnActiveEmployee((Long) countUserStatus[1]);
	}

	private void applyRole() {

		UserPermissionContext ctx = SecurityContextHolder.get();
		btnView.setVisible(ctx.hasPermission("EMPLOYEE", PermissionAction.VIEW));
		btnAdd.setVisible(ctx.hasPermission("EMPLOYEE", PermissionAction.CREATE));
		btnEdit.setVisible(ctx.hasPermission("EMPLOYEE", PermissionAction.UPDATE));
		btnDelete.setVisible(ctx.hasPermission("EMPLOYEE", PermissionAction.DELETE));
		btnRestore.setVisible(ctx.hasPermission("EMPLOYEE", PermissionAction.RESTORE));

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

		/* ================= STAT ================= */
		topPanel.add(employeeStatPanel);
		topPanel.add(Box.createVerticalStrut(15));
		// Search + Filter

		topPanel.add(
				SearchPanelUtil.createSearchPanel(txtSearch, btnSearch));
		topPanel.add(Box.createVerticalStrut(10));

		// Button action
		topPanel.add(
				ButtonPanelUtil.createButtonPanel(
						btnView,
						btnAdd,
						btnDelete,
						btnEdit,
						btnRestore));

		add(topPanel, BorderLayout.NORTH);

		// ================= CENTER (TABLE) =================
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());

		scrollPane.setBackground(Color.WHITE);

		scrollPane.getViewport().setBackground(Color.WHITE);

		scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI() {
			@Override
			protected void configureScrollBarColors() {
				thumbColor = new Color(0, 200, 100);
				trackColor = Color.WHITE;
			}

			@Override
			protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
				g.setColor(Color.WHITE);
				g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
			}
		});


		add(scrollPane, BorderLayout.CENTER);

		// ================= BOTTOM (PAGINATION) =================
		add(
				PaginationUtil.createPaginationPanel(btnPrev, btnNext),
				BorderLayout.SOUTH);
	}

	// ================= HELPER =================

	private Icon loadIcon(String name) {
		return ImageUtil.scaleIcon(
				new ImageIcon(getIconUrl("/icon/" + name + ".png")),
				18, 18);
	}

	private void loadTableData() {
		datas = userBUS.getAll(currentPage, pageSize);

		tableModel.setRowCount(0);

		for (UserResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getFullName(),
					u.getRoleName(),
					u.getActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
			});
		}

		totalPages = userBUS.getTotalPages(pageSize);
		updatePaginationButtonVisibility();
	}

	private void loadTableDataWithSearch(String keyword) {
		datas = userBUS.searchAndFilter(
				keyword,
				null,
				null,
				currentPage,
				pageSize);

		tableModel.setRowCount(0); 

		for (UserResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getFullName(),
					u.getRoleName(),
					u.getActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
			});
		}

		totalPages = userBUS.getTotalPagesSearch(keyword, null, null, pageSize);
		updatePaginationButtonVisibility();
	}

	private void updatePaginationButtonVisibility() {
		if (totalPages <= 1) {
			btnPrev.setVisible(false);
			btnNext.setVisible(false);
		} else {
			btnPrev.setVisible(currentPage > 1);
			btnNext.setVisible(currentPage < totalPages);
		}
	}

	// ACTION EVENT
	private void initEvent() {
		// TEST ADD
		btnAdd.addActionListener(e -> {
			new EmployeeDialog(
					parentFrame,
					EmployeeDialog.MODE_ADD,
					null, newDTO -> {
						datas.add(0, newDTO);
						tableModel.insertRow(0, new Object[] {
								newDTO.getId(),
								newDTO.getFullName(),
								newDTO.getRoleName(),
								newDTO.getActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
						});
						
					});

					countUserStatus[0] = (Long) countUserStatus[0] + 1;
					employeeStatPanel.setcardActiveEmployee((Long) countUserStatus[0]);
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

			UserResponseDTO dto = datas.get(selectedRow);
			if (dto.getActive() == 0) {
				JOptionPane.showMessageDialog(this,
						"Đối tượng đã ngưng hoạt động!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			int confirm = JOptionPane.showConfirmDialog(this,
					"Bạn có chắc chắn muốn ngưng hoạt động nhân viên này?",
					"Xác nhận",
					JOptionPane.YES_NO_OPTION);

			if (confirm == JOptionPane.YES_OPTION) {
				try {
					userBUS.softDelete(dto.getId());
					// CẬP NHẬT TABLE
					dto.setActive(0);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Ngưng hoạt động", selectedRow, 3);
					JOptionPane.showMessageDialog(this,
							"Ngưng hoạt động nhân viên thành công!",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					countUserStatus[0] = (Long) countUserStatus[0] - 1;
					countUserStatus[1] = (Long) countUserStatus[1] + 1;
					employeeStatPanel.setcardActiveEmployee((Long) countUserStatus[0]);
					employeeStatPanel.setcardUnActiveEmployee((Long) countUserStatus[1]);
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this,
							"Xóa thất bại!",
							"Lỗi",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		});

		//TEST RESTORE
		btnRestore.addActionListener(e -> {
			int selectedRow = table.getSelectedRow();

			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this,
						"Vui lòng chọn một dòng trước!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			UserResponseDTO dto = datas.get(selectedRow);
			if (dto.getActive() == 1) {
				JOptionPane.showMessageDialog(this,
						"Đối tượng đang hoạt động!",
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
					userBUS.restore(dto.getId());
					dto.setActive(1);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Hoạt động", selectedRow, 3);
					JOptionPane.showMessageDialog(this,
							"Khôi phục đối tượng thành công!",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					countUserStatus[0] = (Long) countUserStatus[0] + 1;
					countUserStatus[1] = (Long) countUserStatus[1] - 1;
					employeeStatPanel.setcardActiveEmployee((Long) countUserStatus[0]);
					employeeStatPanel.setcardUnActiveEmployee((Long) countUserStatus[1]);
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this,
							"Khôi phục thất bại!",
							"Lỗi",
							JOptionPane.ERROR_MESSAGE);
				}
			}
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

			UserResponseDTO dto = datas.get(selectedRow);

			if (dto.getActive() == 0) {
				JOptionPane.showMessageDialog(this,
						"Không thể chỉnh sửa đối tượng đã ngưng hoạt động!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			new EmployeeDialog(
					parentFrame,
					EmployeeDialog.MODE_EDIT,
					dto, updatedDTO -> {
						datas.set(selectedRow, updatedDTO);
						tableModel.setValueAt(updatedDTO.getFullName(), selectedRow, 1);
						tableModel.setValueAt(updatedDTO.getRoleName(), selectedRow, 2);
					});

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

			UserResponseDTO dto = datas.get(selectedRow);
			new EmployeeDialog(
					parentFrame,
					EmployeeDialog.MODE_VIEW,
					dto, null);
		});

		// SEARCH
		btnSearch.addActionListener(e -> {
			String keyword = txtSearch.getText().trim();
			if (keyword.isEmpty()) {
				return;
			} else {
				currentPage = 1;
				loadTableDataWithSearch(keyword);
			}
		});

		// RELOAD
		btnReload.addActionListener(e -> {
			txtSearch.setText("");
			currentPage = 1;
			loadTableData();
			countUserStatus = userBUS.countUserStatus();
			employeeStatPanel.setcardActiveEmployee((Long) countUserStatus[0]);
			employeeStatPanel.setcardUnActiveEmployee((Long) countUserStatus[1]);
		});

		// BUTTON PREV
		btnPrev.addActionListener(e -> {
			if (currentPage > 1) {
				currentPage--;
				String keyword = txtSearch.getText().trim();
				if (keyword.isEmpty()) {
					loadTableData();
				} else {
					loadTableDataWithSearch(keyword);
				}
			}
		});

		// BUTTON NEXT
		btnNext.addActionListener(e -> {
			if (currentPage < totalPages) {
				currentPage++;
				String keyword = txtSearch.getText().trim();
				if (keyword.isEmpty()) {
					loadTableData();
				} else {
					loadTableDataWithSearch(keyword);
				}
			}
		});
	}

}

