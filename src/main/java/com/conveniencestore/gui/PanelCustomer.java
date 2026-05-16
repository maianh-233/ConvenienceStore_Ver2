package com.conveniencestore.gui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.ArrayList;
import com.conveniencestore.DTO.CustomerResponseDTO;
import com.conveniencestore.bus.CustomerBUS;
import com.conveniencestore.constant.CustomerTier;
import com.conveniencestore.constant.PermissionAction;
import com.conveniencestore.gui.customer.CustomerDialog;
import com.conveniencestore.gui.customer.CustomerStatPanel;
import com.conveniencestore.gui.customer.FilterCustomerTierPanel;
import com.conveniencestore.gui.utils.ButtonPanelUtil;
import com.conveniencestore.gui.utils.ComboItem;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.HeaderPanelUtil;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.gui.utils.PaginationUtil;
import com.conveniencestore.gui.utils.SearchPanelUtil;
import com.conveniencestore.gui.utils.TableUtil;
import com.conveniencestore.security.SecurityContextHolder;
import com.conveniencestore.security.UserPermissionContext;

public class PanelCustomer extends JPanel {
	private JFrame parentFrame;
	// ================= HEADER =================
	private String titlePanel = "Quản lý khách hàng";
	private CustomButton btnReload;

	// ================= STAT =================
	private CustomerStatPanel customerStatPanel;

	// ================= SEARCH =================
	private JTextField txtSearch;
	private CustomButton btnSearch;

	// ================= FILTER STATUS =================
	private JLabel lblStatusCustomerTier;
	private JComboBox cbStatusCustomerTier;

	private CustomButton btnFilterStatus;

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
	private final CustomerBUS customerBUS = new CustomerBUS();
	private DefaultTableModel tableModel;
	private List<CustomerResponseDTO> datas = new ArrayList<>();
	private Object[] customerStats = new Object[4]; // 0: total, 1: VIP, 2: REGULAR, 3: PREMIUM

	// ================= PAGINATION STATE =================
	private int currentPage = 1;
	private final int pageSize = 10;
	private int totalPages = 1;

	// ===== FILTER STATE =====
	private String currentKeyword = null;
	private CustomerTier currentTier = null;

	public PanelCustomer(JFrame parentFrame) {
		this.parentFrame = parentFrame;
		initComponent();
		initLayout();
		loadTableDataWithCondition();
		initEvent();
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

		// ===== FILTER STATUS =====

		lblStatusCustomerTier = new JLabel("Customer Tier:");
		cbStatusCustomerTier = createStatusCutsomerTierCombo();

		btnFilterStatus = new CustomButton(
				"Lọc",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/filter.png")), 18, 18));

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
						"Tên khách hàng",
						"Số điện thoại",
						"Loại Khách Hàng",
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
		customerStatPanel = new CustomerStatPanel();
		customerStats=customerBUS.countCustomerStatistic();
		customerStatPanel.setcardActiveCustomer((long)customerStats[0]);
		customerStatPanel.setcardVIPCustomer((long)customerStats[1]);
		customerStatPanel.setcardREGULARCustomer((long)customerStats[2]);
		customerStatPanel.setcardPREMIUMCustomer((long)customerStats[3]);
		

	}

	private void applyRole() {

		UserPermissionContext ctx = SecurityContextHolder.get();
		btnView.setVisible(ctx.hasPermission("CUSTOMER", PermissionAction.VIEW));
		btnAdd.setVisible(ctx.hasPermission("CUSTOMER", PermissionAction.CREATE));
		btnEdit.setVisible(ctx.hasPermission("CUSTOMER", PermissionAction.UPDATE));
		btnDelete.setVisible(ctx.hasPermission("CUSTOMER", PermissionAction.DELETE));
		btnRestore.setVisible(ctx.hasPermission("CUSTOMER", PermissionAction.RESTORE));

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

		/*=====================HEADER========================= */
		topPanel.add(
				HeaderPanelUtil.createHeaderPanel(titlePanel, btnReload));
		topPanel.add(Box.createVerticalStrut(12));

		/* ================= INVENTORY STAT ================= */
		topPanel.add(customerStatPanel);
		topPanel.add(Box.createVerticalStrut(15));

		/* ================= SEARCH ================= */
		topPanel.add(
				SearchPanelUtil.createSearchPanel(txtSearch, btnSearch));
		topPanel.add(Box.createVerticalStrut(10));

		/* ================= FILTER STATUS ================= */
		topPanel.add(
				FilterCustomerTierPanel.create(
						lblStatusCustomerTier, cbStatusCustomerTier,
						btnFilterStatus));
		topPanel.add(Box.createVerticalStrut(10));

		/* ================= BUTTON ACTION ================= */
		topPanel.add(
				ButtonPanelUtil.createButtonPanel(
						btnView,
						btnAdd,
						btnDelete,
						btnEdit,
						btnRestore));

		add(topPanel, BorderLayout.NORTH);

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

	private JComboBox<ComboItem<CustomerTier>> createStatusCutsomerTierCombo() {
		JComboBox<ComboItem<CustomerTier>> combo = new JComboBox<>();

		combo.addItem(new ComboItem<>(null, "Tất cả"));

		for (CustomerTier status : CustomerTier.values()) {
			combo.addItem(
					new ComboItem<>(status, status.getDisplayName()));
		}

		return combo;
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

	private void loadTableDataWithCondition() {

		datas = customerBUS.searchAndFilter(
				currentKeyword,
				currentTier == null ? null : currentTier,
				currentPage,
				pageSize);

		tableModel.setRowCount(0);

		for (CustomerResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getFullName(),
					u.getPhone(),
					u.getTier(),
					u.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
			});
		}

		totalPages = customerBUS.getTotalPagesSearch(
				currentKeyword,
				currentTier == null ? null : currentTier,
				pageSize);

		updatePaginationButtonVisibility();
	}

	private void applyFilter() {
		Object selected = cbStatusCustomerTier.getSelectedItem();

		if (selected instanceof ComboItem<?>) {
			@SuppressWarnings("unchecked")
			ComboItem<CustomerTier> item = (ComboItem<CustomerTier>) selected;
			currentTier = item.getValue();
		} else {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn loại khách!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		currentPage = 1;
		currentKeyword = null;
		loadTableDataWithCondition();
	}

	// ACTION EVENT
	private void initEvent() {
		// TEST ADD
		btnAdd.addActionListener(e -> {
			new CustomerDialog(
					parentFrame,
					CustomerDialog.MODE_ADD,
					null,newDTO->{
						datas.add(0, newDTO);
						tableModel.insertRow(0, new Object[] {
								newDTO.getId(),
								newDTO.getFullName(),
								newDTO.getPhone(),
								newDTO.getTier(),
								newDTO.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
						});

						customerStats [0] = (long)customerStats[0] + 1; // Cập nhật tổng khách hàng
						switch (newDTO.getTier()) {
							case VIP -> customerStats[1] = (long)customerStats[1] + 1; // Cập nhật khách hàng VIP
							case REGULAR -> customerStats[2] = (long)customerStats[2] + 1; // Cập nhật khách hàng REGULAR
							case PREMIUM -> customerStats[3] = (long)customerStats[3] + 1; // Cập nhật khách hàng PREMIUM
						}
						customerStatPanel.setcardActiveCustomer((long)customerStats[0]);
						customerStatPanel.setcardVIPCustomer((long)customerStats[1]);
						customerStatPanel.setcardREGULARCustomer((long)customerStats[2]);
						customerStatPanel.setcardPREMIUMCustomer((long)customerStats[3]);
					});



		});

		//TEST DELETE
		btnDelete.addActionListener(e -> {
			int selectedRow = table.getSelectedRow();

			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this,
						"Vui lòng chọn một dòng trước!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			CustomerResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsDeleted() == 1) {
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
					customerBUS.softDelete(dto.getId());
					dto.setIsDeleted(1);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Đã xóa", selectedRow, 4);

					JOptionPane.showMessageDialog(this,
							"Xóa đối tượng thành công!",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					customerStats [0] = (long)customerStats[0] - 1; // Cập nhật tổng khách hàng
					switch (dto.getTier()) {
						case VIP -> customerStats[1] = (long)customerStats[1] - 1; // Cập nhật khách hàng VIP
						case REGULAR -> customerStats[2] = (long)customerStats[2] - 1; // Cập nhật khách hàng REGULAR
						case PREMIUM -> customerStats[3] = (long)customerStats[3] - 1; // Cập nhật khách hàng PREMIUM
					}
					customerStatPanel.setcardActiveCustomer((long)customerStats[0]);
					customerStatPanel.setcardVIPCustomer((long)customerStats[1]);
					customerStatPanel.setcardREGULARCustomer((long)customerStats[2]);
					customerStatPanel.setcardPREMIUMCustomer((long)customerStats[3]);

				} catch (RuntimeException ex) {
					JOptionPane.showMessageDialog(this,
							"Xóa đối tượng thất bại: " + ex.getMessage(),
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

			CustomerResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsDeleted() == 0) {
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
					customerBUS.restore(dto.getId());
					dto.setIsDeleted(0);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Tồn tại", selectedRow, 4);
					JOptionPane.showMessageDialog(this,
							"Khôi phục đối tượng thành công!",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					customerStats [0] = (long)customerStats[0] + 1; // Cập nhật tổng khách hàng
					switch (dto.getTier()) {
						case VIP -> customerStats[1] = (long)customerStats[1] + 1; // Cập nhật khách hàng VIP
						case REGULAR -> customerStats[2] = (long)customerStats[2] + 1; // Cập nhật khách hàng REGULAR
						case PREMIUM -> customerStats[3] = (long)customerStats[3] + 1; // Cập nhật khách hàng PREMIUM
					}
					customerStatPanel.setcardActiveCustomer((long)customerStats[0]);
					customerStatPanel.setcardVIPCustomer((long)customerStats[1]);
					customerStatPanel.setcardREGULARCustomer((long)customerStats[2]);
					customerStatPanel.setcardPREMIUMCustomer((long)customerStats[3]);

				} catch (RuntimeException ex) {
					JOptionPane.showMessageDialog(this,
							"Khôi phục đối tượng thất bại: " + ex.getMessage(),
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

			CustomerResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsDeleted() == 1) {
				JOptionPane.showMessageDialog(this,
						"Không thể chỉnh sửa đối tượng đã bị xóa!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			new CustomerDialog(
					parentFrame,
					CustomerDialog.MODE_EDIT,
					dto, updatedDTO -> {
						datas.set(selectedRow, updatedDTO);
						tableModel.setValueAt(updatedDTO.getFullName(), selectedRow, 1);
						tableModel.setValueAt(updatedDTO.getPhone(), selectedRow, 2);

						// Nếu tier có thay đổi, cập nhật lại số liệu thống kê
						if (!updatedDTO.getTier().equals(dto.getTier())) {
							// Giảm số lượng của tier cũ
							switch (dto.getTier()) {
								case VIP -> customerStats[1] = (long)customerStats[1] - 1;
								case REGULAR -> customerStats[2] = (long)customerStats[2] - 1;
								case PREMIUM -> customerStats[3] = (long)customerStats[3] - 1;
							}
							// Tăng số lượng của tier mới
							switch (updatedDTO.getTier()) {
								case VIP -> customerStats[1] = (long)customerStats[1] + 1;
								case REGULAR -> customerStats[2] = (long)customerStats[2] + 1;
								case PREMIUM -> customerStats[3] = (long)customerStats[3] + 1;
							}
							customerStatPanel.setcardVIPCustomer((long)customerStats[1]);
							customerStatPanel.setcardREGULARCustomer((long)customerStats[2]);
							customerStatPanel.setcardPREMIUMCustomer((long)customerStats[3]);
						}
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

			CustomerResponseDTO dto = datas.get(selectedRow);
			new CustomerDialog(
					parentFrame,
					CustomerDialog.MODE_VIEW,
					dto, null);
		});

		// SEARCH
		btnSearch.addActionListener(e -> {
			currentKeyword = txtSearch.getText().trim();
			if (currentKeyword.isEmpty()) {
				currentKeyword = null;
			}
			currentPage = 1;
			loadTableDataWithCondition();
		});

		// RELOAD
		btnReload.addActionListener(e -> {
			txtSearch.setText("");
			currentKeyword = null;
			currentTier = null;
			currentPage = 1;
			loadTableDataWithCondition();
			customerStats=customerBUS.countCustomerStatistic();
			customerStatPanel.setcardActiveCustomer((long)customerStats[0]);
			customerStatPanel.setcardVIPCustomer((long)customerStats[1]);
			customerStatPanel.setcardREGULARCustomer((long)customerStats[2]);
			customerStatPanel.setcardPREMIUMCustomer((long)customerStats[3]);
			cbStatusCustomerTier.setSelectedIndex(0);	

		});

		// BUTTON PREV
		btnPrev.addActionListener(e -> {
			if (currentPage > 1) {
				currentPage--;
				loadTableDataWithCondition();
			}
		});

		// BUTTON NEXT
		btnNext.addActionListener(e -> {
			if (currentPage < totalPages) {
				currentPage++;
				loadTableDataWithCondition();
			}
		});

		// BUTTON FILTER
		btnFilterStatus.addActionListener(e -> {
			applyFilter();
		});

	}

}
