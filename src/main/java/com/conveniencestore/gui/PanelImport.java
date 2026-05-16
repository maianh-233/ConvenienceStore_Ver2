package com.conveniencestore.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.conveniencestore.DTO.ImportItemRequestDTO;
import com.conveniencestore.DTO.ImportItemResponseDTO;
import com.conveniencestore.DTO.ImportResponseDTO;

import com.conveniencestore.DTO.UserDTO;
import com.conveniencestore.bus.ImportBUS;
import com.conveniencestore.bus.ImportItemBUS;
import com.conveniencestore.constant.ImportStatus;
import com.conveniencestore.constant.PermissionAction;
import com.conveniencestore.gui.customer.FilterCustomerTierPanel;
import com.conveniencestore.gui.importcomponent.ImportDialog;
import com.conveniencestore.gui.importcomponent.ImportDocumentMapper;
import com.conveniencestore.gui.utils.ButtonPanelUtil;
import com.conveniencestore.gui.utils.ComboItem;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.FilterDateUtil;
import com.conveniencestore.gui.utils.HeaderPanelUtil;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.PaginationUtil;
import com.conveniencestore.gui.utils.SearchPanelUtil;
import com.conveniencestore.gui.utils.TableUtil;
import com.conveniencestore.security.AuthContext;
import com.conveniencestore.security.SecurityContextHolder;
import com.conveniencestore.security.UserPermissionContext;
import com.conveniencestore.service.PrintDocumentService.DocumentData;
import com.conveniencestore.service.PrintDocumentService.PrintWorkflowService;

public class PanelImport extends JPanel {
	private JFrame parentFrame;
	// ================= HEADER =================
	private String titlePanel = "Quản lý nhập hàng";
	private CustomButton btnReload;

	// ================= FILTERSTATUS =================
	private JLabel lblStatus;
	private JComboBox<ComboItem<ImportStatus>> cbStatus;
	private CustomButton btnFilterStatus;

	// ================= SEARCH =================
	private JTextField txtSearch;
	private CustomButton btnSearch;

	// ================= FILTER DATE =================
	private JLabel lblFrom;
	private JLabel lblTo;
	private JSpinner spFrom;
	private JSpinner spTo;
	private CustomButton btnFilter;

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
	private ImportBUS importBUS = new ImportBUS();
	private ImportItemBUS importitemBUS = new ImportItemBUS();
	private List<ImportResponseDTO> datas = new ArrayList<>();
	private DefaultTableModel tableModel;

	// ================= PAGINATION STATE =================
	private int currentPage = 1;
	private final int pageSize = 10;
	private int totalPages = 1;

	// ===== FILTER STATE =====
	private String currentKeyword = null;
	private ImportStatus currentImportStatus = null;

	private LocalDateTime currentstartDate = null;
	private LocalDateTime currentendDate = null;

	private Date defaultFromDate;
	private Date defaultToDate;

	public PanelImport(JFrame parentFrame) {
		this.parentFrame = parentFrame;
		initComponent();
		initLayout();
		initEvent();
		loadTableDataWithCondition();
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

		lblStatus = new JLabel("Status:");
		cbStatus = createStatusCombo();

		btnFilterStatus = new CustomButton(
				"Lọc",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/filter.png")), 18, 18));

		// ===== FILTER DATE =====
		lblFrom = new JLabel("Từ");
		lblTo = new JLabel("Đến");

		spFrom = createDateSpinner();
		spTo = createDateSpinner();

		defaultFromDate = (Date) spFrom.getValue();
		defaultToDate = (Date) spTo.getValue();

		btnFilter = new CustomButton(
				"Lọc",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/filter.png")), 18, 18));

		// ===== BUTTON ACTION =====
		btnView = new CustomButton("Xem", loadIcon("see"));
		btnAdd = new CustomButton("Thêm", loadIcon("plus"));
		btnDelete = new CustomButton("Xóa", loadIcon("delete"));
		btnEdit = new CustomButton("Xử lí", loadIcon("approve"));
		btnRestore = new CustomButton("Restore", loadIcon("restore"));

		// ===== TABLE =====
		table = new JTable();
		TableUtil.style(table);

		// Tạo header bảng

		tableModel = new DefaultTableModel(
				new Object[] {
						"Date",
						"ID",
						"Supplier",
						"Employee",
						"Total",
						"Status",
						"Active"
				}, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		table.setModel(tableModel);

		// ===== PAGINATION =====
		btnPrev = new CustomButton(
				"Trước",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/previous.png")), 16, 16));

		btnNext = new CustomButton(
				"Sau",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/next.png")), 16, 16));
	}

	private void applyRole() {

		UserPermissionContext ctx = SecurityContextHolder.get();
		btnView.setVisible(ctx.hasPermission("IMPORT", PermissionAction.VIEW));
		btnAdd.setVisible(ctx.hasPermission("IMPORT", PermissionAction.CREATE));
		btnEdit.setVisible(ctx.hasPermission("IMPORT", PermissionAction.APPROVE));
		btnDelete.setVisible(ctx.hasPermission("IMPORT", PermissionAction.DELETE));
		btnRestore.setVisible(ctx.hasPermission("IMPORT", PermissionAction.RESTORE));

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

		/* ================= FILTER STATUS ================= */
		topPanel.add(
				FilterCustomerTierPanel.create(
						lblStatus, cbStatus,
						btnFilterStatus));
		topPanel.add(Box.createVerticalStrut(10));

		// Search + Filter

		topPanel.add(
				SearchPanelUtil.createSearchPanel(txtSearch, btnSearch));
		topPanel.add(Box.createVerticalStrut(10));

		// ===== FILTER DATE =====
		topPanel.add(
				FilterDateUtil.createFilterDatePanel(
						lblFrom, spFrom,
						lblTo, spTo,
						btnFilter));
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
		scrollPane.getViewport().setBackground(Color.WHITE);
		scrollPane.setBorder(
				BorderFactory.createLineBorder(new Color(229, 231, 235)));

		add(scrollPane, BorderLayout.CENTER);

		// ================= BOTTOM (PAGINATION) =================
		add(
				PaginationUtil.createPaginationPanel(btnPrev, btnNext),
				BorderLayout.SOUTH);
	}

	// ================= HELPER =================
	private JSpinner createDateSpinner() {
		JSpinner spinner = new JSpinner(new SpinnerDateModel());
		spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
		spinner.setPreferredSize(new Dimension(120, 30));
		return spinner;
	}

	private Icon loadIcon(String name) {
		return ImageUtil.scaleIcon(
				new ImageIcon(getIconUrl("/icon/" + name + ".png")),
				18, 18);
	}

	private JComboBox<ComboItem<ImportStatus>> createStatusCombo() {
		JComboBox<ComboItem<ImportStatus>> combo = new JComboBox<>();
		combo.addItem(new ComboItem<>(null, "Tất cả"));

		for (ImportStatus status : ImportStatus.values()) {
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

		// 1. Lấy danh sách theo điều kiện + phân trang
		datas = importBUS.searchAndFilter(
				currentKeyword,
				currentImportStatus,
				currentstartDate,
				currentendDate,
				currentPage,
				pageSize);

		// 2. Clear table
		tableModel.setRowCount(0);

		String createdAt = "";
		String statusText = "";
		// 3. Đổ dữ liệu vào bảng
		for (ImportResponseDTO u : datas) {
			// === SỬA TẠM FORMAT HIỂN THỊ ===

			if (u.getCreatedAt() != null) {
				createdAt = u.getCreatedAt()
						.format(java.time.format.DateTimeFormatter
								.ofPattern("yyyy-MM-dd HH:mm:ss"));
			}

			statusText = u.getStatus() != null
					? u.getStatus().name()
					: "";

			tableModel.addRow(new Object[] {
					createdAt,
					u.getImportNumber(),
					u.getSupplierName(),
					u.getStaffName(),
					u.getTotalAmount(),
					statusText,
					u.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
			});
		}

		// 4. Count tổng record
		long totalRecords = importBUS.countSearchAndFilter(
				currentKeyword,
				currentImportStatus,
				currentstartDate,
				currentendDate);

		totalPages = (int) Math.ceil((double) totalRecords / pageSize);

		// 6. Update UI phân trang
		updatePaginationButtonVisibility();
	}

	private void applyFilter() {

		// Lấy item đang chọn
		Object selectedStatus = cbStatus.getSelectedItem();

		if (selectedStatus instanceof ComboItem<?>) {
			@SuppressWarnings("unchecked")
			ComboItem<ImportStatus> item = (ComboItem<ImportStatus>) selectedStatus;
			currentImportStatus = item.getValue();
		} else {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn điều kiện để lọc!", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		// Chỉ lọc theo Filter
		currentstartDate = null;
		currentendDate = null;
		currentKeyword = null;
		// Reset về trang đầu
		currentPage = 1;

		// Load lại dữ liệu theo điều kiện
		loadTableDataWithCondition();
	}

	private void applyFilterDate() {

		Date fromDate = (Date) spFrom.getValue();
		Date toDate = (Date) spTo.getValue();

		// Nếu cả 2 vẫn là ngày mặc định → chưa chọn gì
		if (fromDate.equals(defaultFromDate) && toDate.equals(defaultToDate)) {
			JOptionPane.showMessageDialog(
					this,
					"Vui lòng chọn ngày bắt đầu và ngày kết thúc",
					"Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		// Có chọn → đổi sang LocalDateTime
		currentstartDate = fromDate.toInstant()
				.atZone(ZoneId.systemDefault())
				.toLocalDate()
				.atStartOfDay();

		currentendDate = toDate.toInstant()
				.atZone(ZoneId.systemDefault())
				.toLocalDate()
				.atTime(23, 59, 59);

		// Reset trang + filter khác
		currentPage = 1;
		currentImportStatus = null;
		currentKeyword = null;

		loadTableDataWithCondition();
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
			new ImportDialog(
					parentFrame,
					ImportDialog.MODE_ADD,
					null,
					new ArrayList<>(), u -> {
						datas.add(0, u);

						// === SỬA TẠM FORMAT HIỂN THỊ ===
						String createdAt = "";
						if (u.getCreatedAt() != null) {
							createdAt = u.getCreatedAt()
									.format(java.time.format.DateTimeFormatter
											.ofPattern("yyyy-MM-dd HH:mm:ss"));
						}

						String statusText = u.getStatus() != null
								? u.getStatus().name()
								: "";

						tableModel.insertRow(0, new Object[] {
								createdAt,
								u.getImportNumber(),
								u.getSupplierName(),
								u.getStaffName(),
								u.getTotalAmount(),
								statusText,
								u.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
						});

						JOptionPane.showMessageDialog(this,
								"Thêm phiếu nhập thành công",
								"Thông báo",
								JOptionPane.INFORMATION_MESSAGE);
						List<ImportItemResponseDTO> list = importitemBUS.getByImport(u.getId());
						ImportDocumentMapper mapper = new ImportDocumentMapper();
						DocumentData doc = mapper.map(u, list);
						new PrintWorkflowService().previewConfirmAndPrint(doc);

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

			ImportResponseDTO dto = datas.get(selectedRow);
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

			if (confirm != JOptionPane.YES_OPTION)
				return;

			try {
				importBUS.deleteImport(dto.getId());

				dto.setIsDeleted(1);
				datas.set(selectedRow, dto);
				tableModel.setValueAt("Đã xóa", selectedRow, 8);

				JOptionPane.showMessageDialog(this,
						"Xóa đối tượng thành công!",
						"Thông báo",
						JOptionPane.INFORMATION_MESSAGE);

			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this,
						ex.getMessage(),
						"Lỗi",
						JOptionPane.ERROR_MESSAGE);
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

			ImportResponseDTO dto = datas.get(selectedRow);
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

			if (confirm != JOptionPane.YES_OPTION)
				return;

			try {
				importBUS.restoreImport(dto.getId());

				dto.setIsDeleted(0);
				datas.set(selectedRow, dto);
				tableModel.setValueAt("Tồn tại", selectedRow, 8);

				JOptionPane.showMessageDialog(this,
						"Khôi phục thành công!",
						"Thông báo",
						JOptionPane.INFORMATION_MESSAGE);

			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this,
						ex.getMessage(),
						"Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}
		});

		btnView.addActionListener(e -> {
			int selectedRow = table.getSelectedRow();

			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this,
						"Vui lòng chọn một dòng trước!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			ImportResponseDTO dto = datas.get(selectedRow);
			List<ImportItemResponseDTO> list = importitemBUS.getByImport(dto.getId());
			new ImportDialog(
					parentFrame,
					ImportDialog.MODE_VIEW,
					dto,
					list, null);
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

			// Reset filter state
			currentKeyword = null;
			currentImportStatus = null;
			currentstartDate = null;
			currentendDate = null;
			// Reset UI input
			txtSearch.setText("");
			cbStatus.setSelectedIndex(0);

			spFrom.setValue(defaultFromDate);
			spTo.setValue(defaultToDate);

			// Reset về trang đầu
			currentPage = 1;

			// Load lại toàn bộ dữ liệu
			loadTableDataWithCondition();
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

		// BUTTON FILTER
		btnFilter.addActionListener(e -> {
			applyFilterDate();
		});

		// Đổi nút thành nút xử lí đơn
		btnEdit.addActionListener(e -> {
			int selectedRow = table.getSelectedRow();

			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this,
						"Vui lòng chọn một dòng trước!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			ImportResponseDTO dto = datas.get(selectedRow);

			JDialog dialog = new JDialog(
					SwingUtilities.getWindowAncestor(this),
					"Xác nhận hóa đơn",
					Dialog.ModalityType.APPLICATION_MODAL);

			dialog.setSize(360, 180);
			dialog.setLocationRelativeTo(this);
			dialog.setLayout(new BorderLayout(10, 10));

			// ===== MESSAGE =====
			JLabel lblMessage = new JLabel("Bạn muốn xử lý đơn hàng này như thế nào?");
			lblMessage.setHorizontalAlignment(SwingConstants.CENTER);
			lblMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
			lblMessage.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

			// ===== BUTTON PANEL =====
			JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

			JButton btnApprove = new JButton("Duyệt đơn");
			btnApprove.setPreferredSize(new Dimension(120, 36));
			btnApprove.setFocusPainted(false);
			btnApprove.setForeground(Color.WHITE);
			btnApprove.setBackground(new Color(46, 204, 113)); // xanh lá
			btnApprove.setFont(new Font("Segoe UI", Font.BOLD, 13));

			JButton btnCancel = new JButton("Hủy đơn");
			btnCancel.setPreferredSize(new Dimension(120, 36));
			btnCancel.setFocusPainted(false);
			btnCancel.setForeground(Color.WHITE);
			btnCancel.setBackground(new Color(231, 76, 60)); // đỏ
			btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 13));

			// ===== EVENTS =====
			btnApprove.addActionListener(ev -> {
				btnApprove.setEnabled(false);
				try {
					UserDTO employee = AuthContext.get();
					List<ImportItemRequestDTO> list = importitemBUS.getByImportReturnRequest(dto.getId());
					ImportResponseDTO created = importBUS.approveImport(dto.getId(), list, ImportStatus.COMPLETED,
							employee.getId());

					JOptionPane.showMessageDialog(
							this,
							"Duyệt đơn thành công",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					String statusText = created.getStatus() != null
							? created.getStatus().name()
							: "";
					tableModel.setValueAt(statusText, selectedRow, 5);

					dialog.dispose();
				} catch (RuntimeException ex) {
					showError(ex.getMessage());
				} finally {
					btnApprove.setEnabled(true);
				}
			});

			btnCancel.addActionListener(ev -> {
				try {
					UserDTO employee = AuthContext.get();
					List<ImportItemRequestDTO> list = importitemBUS.getByImportReturnRequest(dto.getId());
					ImportResponseDTO created = importBUS.approveImport(dto.getId(), list, ImportStatus.CANCELLED,
							employee.getId());

					JOptionPane.showMessageDialog(
							this,
							"Hủy đơn thành công",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					String statusText = created.getStatus() != null
							? created.getStatus().name()
							: "";
					tableModel.setValueAt(statusText, selectedRow, 5);

					dialog.dispose();
				} catch (RuntimeException ex) {
					showError(ex.getMessage());
				} finally {
					btnApprove.setEnabled(true);
				}
			});

			buttonPanel.add(btnApprove);
			buttonPanel.add(btnCancel);

			dialog.add(lblMessage, BorderLayout.CENTER);
			dialog.add(buttonPanel, BorderLayout.SOUTH);

			dialog.setVisible(true);
		});

	}

}
