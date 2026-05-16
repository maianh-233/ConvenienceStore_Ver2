package com.conveniencestore.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import com.conveniencestore.DTO.InventoryExportItemRequestDTO;
import com.conveniencestore.DTO.InventoryExportItemResponseDTO;
import com.conveniencestore.DTO.InventoryExportResponseDTO;
import com.conveniencestore.DTO.UserDTO;
import com.conveniencestore.bus.InventoryExportBUS;
import com.conveniencestore.bus.InventoryExportItemBUS;
import com.conveniencestore.constant.ExportStatus;
import com.conveniencestore.constant.ExportType;
import com.conveniencestore.constant.ImportStatus;
import com.conveniencestore.constant.PermissionAction;
import com.conveniencestore.gui.exportcomponent.ExportDialog;
import com.conveniencestore.gui.exportcomponent.FilterExportStatusPanel;
import com.conveniencestore.gui.exportcomponent.ExportDocumentMapper;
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

public class PanelExport extends JPanel {
	private JFrame parentFrame;
	// ================= HEADER =================
	private String titlePanel = "Quản lý xuất hàng";
	private CustomButton btnReload;

	// ================= FILTERSTATUS =================
	private JLabel lblStatus;
	private JLabel lblType;

	private JComboBox cbStatus;
	private JComboBox cbType;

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
	private InventoryExportBUS exportBUS = new InventoryExportBUS();
	private InventoryExportItemBUS exportItemBUS = new InventoryExportItemBUS();
	private List<InventoryExportResponseDTO> datas = new ArrayList<>();
	private DefaultTableModel tableModel;

	// ================= PAGINATION STATE =================
	private int currentPage = 1;
	private final int pageSize = 10;
	private int totalPages = 1;

	// ===== FILTER STATE =====
	private String currentKeyword = null;
	private ExportType currentexportType = null;
	private ExportStatus currentexportStatus = null;

	private LocalDateTime currentstartDate = null;
	private LocalDateTime currentendDate = null;

	private Date defaultFromDate;
	private Date defaultToDate;

	public PanelExport(JFrame parentFrame) {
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

		// ===== FILTER STATUS =====

		lblStatus = new JLabel("Status:");
		cbStatus = createStatusCombo();

		lblType = new JLabel("Type:");
		cbType = createExportTypeCombo();

		btnFilterStatus = new CustomButton(
				"Lọc",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/filter.png")), 18, 18));

		// ===== SEARCH =====
		txtSearch = new JTextField(20);
		btnSearch = new CustomButton(
				"Tìm Kiếm",
				ImageUtil.scaleIcon(
						new ImageIcon(getIconUrl("/icon/search.png")), 18, 18));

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
		tableModel = new DefaultTableModel(
				new Object[] {
						"Date",
						"ID",
						"Staff",
						"Type",
						"Status",
						"Active"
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
	}

	private void applyRole() {

		UserPermissionContext ctx = SecurityContextHolder.get();
		btnView.setVisible(ctx.hasPermission("EXPORT", PermissionAction.VIEW));
		btnAdd.setVisible(ctx.hasPermission("EXPORT", PermissionAction.CREATE));
		btnEdit.setVisible(ctx.hasPermission("EXPORT", PermissionAction.APPROVE));
		btnDelete.setVisible(ctx.hasPermission("EXPORT", PermissionAction.DELETE));
		btnRestore.setVisible(ctx.hasPermission("EXPORT", PermissionAction.RESTORE));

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

		topPanel.add(
				FilterExportStatusPanel.create(
						lblStatus, cbStatus,
						lblType, cbType,
						btnFilterStatus)

		);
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
		scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));

		add(scrollPane, BorderLayout.CENTER);

		// ================= BOTTOM (PAGINATION) =================
		add(PaginationUtil.createPaginationPanel(btnPrev, btnNext), BorderLayout.SOUTH);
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

	private JComboBox<ComboItem<ExportStatus>> createStatusCombo() {
		JComboBox<ComboItem<ExportStatus>> combo = new JComboBox<>();

		combo.addItem(new ComboItem<>(null, "Tất cả"));

		for (ExportStatus status : ExportStatus.values()) {
			combo.addItem(new ComboItem<>(status, status.getDisplayName()));
		}

		return combo;
	}

	private JComboBox<ComboItem<ExportType>> createExportTypeCombo() {
		JComboBox<ComboItem<ExportType>> combo = new JComboBox<>();

		combo.addItem(new ComboItem<>(null, "Tất cả"));

		for (ExportType status : ExportType.values()) {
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
		List<InventoryExportResponseDTO> result = exportBUS.findList(
				currentKeyword,
				currentexportType,
				currentexportStatus,
				null,
				currentstartDate,
				currentendDate,
				currentPage,
				pageSize);

		// Thay vì datas = result, hãy làm thế này:
		this.datas = new ArrayList<>(result);

		// 2. Clear table
		tableModel.setRowCount(0);
		String createdAt = "";
		String statusText = "";

		// 3. Đổ dữ liệu vào bảng
		for (InventoryExportResponseDTO u : datas) {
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
					u.getCode(),
					u.getCreatedByName(),
					u.getType(),
					statusText,
					u.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
			});
		}

		// 4. Count tổng record
		long totalRecords = exportBUS.countList(
				currentKeyword,
				currentexportType,
				currentexportStatus,
				null,
				currentstartDate,
				currentendDate);

		totalPages = (int) Math.ceil((double) totalRecords / pageSize);

		// 6. Update UI phân trang
		updatePaginationButtonVisibility();
	}

	private void applyFilter() {

		// Lấy item đang chọn
		Object selectedStatus = cbStatus.getSelectedItem();
		Object selectedType = cbType.getSelectedItem();

		if (selectedStatus instanceof ComboItem<?>) {
			@SuppressWarnings("unchecked")
			ComboItem<ExportStatus> item = (ComboItem<ExportStatus>) selectedStatus;
			currentexportStatus = item.getValue();
		} else {
			currentexportStatus = null;
		}

		if (selectedType instanceof ComboItem<?>) {
			@SuppressWarnings("unchecked")
			ComboItem<ExportType> item = (ComboItem<ExportType>) selectedType;
			currentexportType = item.getValue();
		} else {
			currentexportType = null;
		}

		if (currentexportStatus == null && currentexportType == null) {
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
		currentexportStatus = null;
		currentexportType = null;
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
			new ExportDialog(
					parentFrame,
					ExportDialog.MODE_ADD,
					null,
					new ArrayList<>(), u -> {
						datas.add(0, u);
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
								u.getCode(),
								u.getCreatedByName(),
								u.getType(),
								statusText,
								u.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
						});
						JOptionPane.showMessageDialog(this,
								"Thêm phiếu xuất thành công",
								"Thông báo",
								JOptionPane.INFORMATION_MESSAGE);
						List<InventoryExportItemResponseDTO> list = exportItemBUS.findByExport(u.getId());
						ExportDocumentMapper mapper = new ExportDocumentMapper();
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

			InventoryExportResponseDTO dto = datas.get(selectedRow);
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
					exportBUS.delete(dto.getId());
					dto.setIsDeleted(1);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Đã xóa", selectedRow, 8);
					JOptionPane.showMessageDialog(this,
							"Xóa đối tượng thành công!",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);

				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this,
							"Xóa đối tượng thất bại!",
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

			InventoryExportResponseDTO dto = datas.get(selectedRow);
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
					exportBUS.restore(dto.getId());
					dto.setIsDeleted(0);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Tồn tại", selectedRow, 8);
					JOptionPane.showMessageDialog(this,
							"Khôi phục thành công!",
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

		btnView.addActionListener(e -> {
			int selectedRow = table.getSelectedRow();

			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this,
						"Vui lòng chọn một dòng trước!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			InventoryExportResponseDTO dto = datas.get(selectedRow);
			List<InventoryExportItemResponseDTO> list = exportItemBUS.findByExport(dto.getId());
			new ExportDialog(
					parentFrame,
					ExportDialog.MODE_VIEW,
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
			currentexportStatus = null;
			currentexportType = null;
			currentstartDate = null;
			currentendDate = null;

			// Reset UI input
			txtSearch.setText("");

			cbStatus.setSelectedIndex(0);
			cbType.setSelectedIndex(0);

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
			// Chọn một dòng từ table
			int selectedRow = table.getSelectedRow();

			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this,
						"Vui lòng chọn một dòng trước!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			InventoryExportResponseDTO dto = datas.get(selectedRow);
			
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
					List<InventoryExportItemRequestDTO> list = exportItemBUS.findByExportReturnRequest(dto.getId());
					InventoryExportResponseDTO created = exportBUS.approveExport(dto.getId(), list, ExportStatus.SUCCESS,
							employee.getId());

					JOptionPane.showMessageDialog(
							this,
							"Duyệt đơn thành công",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					datas.set(selectedRow, created);
					String	statusText = created.getStatus() != null
					? created.getStatus().name()
					: "";
					tableModel.setValueAt(statusText, selectedRow, 4);
					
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
					List<InventoryExportItemRequestDTO> list = exportItemBUS.findByExportReturnRequest(dto.getId());
					InventoryExportResponseDTO created = exportBUS.approveExport(dto.getId(), list, ExportStatus.CANCELED,
							employee.getId());

					JOptionPane.showMessageDialog(
							this,
							"Hủy đơn thành công",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					datas.set(selectedRow, created);
					String	statusText = created.getStatus() != null
					? created.getStatus().name()
					: "";
					tableModel.setValueAt(statusText, selectedRow, 4);
					
					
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
