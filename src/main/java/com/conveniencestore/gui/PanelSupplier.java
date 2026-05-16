package com.conveniencestore.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import com.conveniencestore.DTO.SupplierResponseDTO;
import com.conveniencestore.bus.SupplierBUS;
import com.conveniencestore.bus.SupplierImportValidator;
import com.conveniencestore.bus.SupplierImportValidator.ImportResult;
import com.conveniencestore.constant.PermissionAction;
import com.conveniencestore.gui.supplier.SupplierDialog;
import com.conveniencestore.gui.supplier.SupplierImportResultDialog;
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
import com.conveniencestore.util.ExcelValidator;

public class PanelSupplier extends JPanel {
	private JFrame parentFrame;
	// ================= HEADER =================
	private String titlePanel = "Quản lý nhà cung cấp";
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
	private CustomButton btnImportExcel;

	// ================= TABLE =================
	private JTable table;

	// ================= PAGINATION =================
	private CustomButton btnPrev;
	private CustomButton btnNext;

	// ================= DATA =================
	private final SupplierBUS supplierBUS = new SupplierBUS();
	private DefaultTableModel tableModel;
	private List<SupplierResponseDTO> datas = new ArrayList<>();

	// ================= PAGINATION STATE =================
	private int currentPage = 1;
	private final int pageSize = 10;
	private int totalPages = 1;

	public PanelSupplier(JFrame parentFrame) {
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
		btnImportExcel = new CustomButton("Nhập Excel", loadIcon("excel"));

		// ===== TABLE =====
		table = new JTable();
		// Tạo header bảng
		tableModel = new DefaultTableModel(
				new Object[] {
						"ID",
						"Tên nhà cung cấp",
						"Số điện thoại",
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
	}

	private void applyRole() {

		UserPermissionContext ctx = SecurityContextHolder.get();
		btnView.setVisible(ctx.hasPermission("SUPPLIER", PermissionAction.VIEW));
		btnAdd.setVisible(ctx.hasPermission("SUPPLIER", PermissionAction.CREATE));
		btnEdit.setVisible(ctx.hasPermission("SUPPLIER", PermissionAction.UPDATE));
		btnDelete.setVisible(ctx.hasPermission("SUPPLIER", PermissionAction.DELETE));
		btnRestore.setVisible(ctx.hasPermission("SUPPLIER", PermissionAction.RESTORE));
		btnImportExcel.setVisible(ctx.hasPermission("SUPPLIER", PermissionAction.CREATE));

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
		topPanel.add(
				ButtonPanelUtil.createButtonPanel(
						btnView,
						btnAdd,
						btnDelete,
						btnEdit,
						btnRestore,
						btnImportExcel));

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
		datas = supplierBUS.getAll(currentPage, pageSize);

		tableModel.setRowCount(0);

		for (SupplierResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getName(),
					u.getPhone(),
					u.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
			});
		}

		totalPages = supplierBUS.getTotalPages(pageSize);
		updatePaginationButtonVisibility();
	}

	private void loadTableDataWithSearch(String keyword) {
		datas = supplierBUS.search(
				keyword,
				currentPage,
				pageSize);

		tableModel.setRowCount(0); 

		for (SupplierResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getName(),
					u.getPhone(),
					u.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
			});
		}

		totalPages = supplierBUS.getTotalPagesSearch(keyword, pageSize);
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
			new SupplierDialog(
					parentFrame,
					SupplierDialog.MODE_ADD,
					null,newDTO->{
						datas.add(0, newDTO);
						tableModel.insertRow(0, new Object[] {
								newDTO.getId(),
								newDTO.getName(),
								newDTO.getPhone(),
								newDTO.getIsDeleted() == 0 ? "Tồn tại" : "Đã xóa"
						});
					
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

			SupplierResponseDTO dto = datas.get(selectedRow);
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
					supplierBUS.softDelete(dto.getId());
					dto.setIsDeleted(1);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Đã xóa", selectedRow, 3);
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

		// TEST DELETE
		btnRestore.addActionListener(e -> {
			int selectedRow = table.getSelectedRow();

			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this,
						"Vui lòng chọn một dòng trước!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			SupplierResponseDTO dto = datas.get(selectedRow);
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
					supplierBUS.restore(dto.getId());
					dto.setIsDeleted(0);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Tồn tại", selectedRow, 3);
					JOptionPane.showMessageDialog(this,
							"Khôi phục đối tượng thành công!",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);

				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this,
							"Khôi phục đối tượng thất bại!",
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

			SupplierResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsDeleted() == 1) {
				JOptionPane.showMessageDialog(this,
						"Không thể chỉnh sửa đối tượng đã bị xóa!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			new SupplierDialog(
					parentFrame,
					SupplierDialog.MODE_EDIT,
					dto, updatedDTO -> {
						datas.set(selectedRow, updatedDTO);
						tableModel.setValueAt(updatedDTO.getName(), selectedRow, 1);
						tableModel.setValueAt(updatedDTO.getPhone(), selectedRow, 2);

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

			SupplierResponseDTO dto = datas.get(selectedRow);
			new SupplierDialog(
					parentFrame,
					SupplierDialog.MODE_VIEW,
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

		// BUTTON IMPORT EXCEL
		btnImportExcel.addActionListener(e -> handleImportExcel());
	}

	/**
	 * Xử lý import nhà cung cấp từ file Excel
	 * 
	 * Quy trình:
	 * 1. Mở file chooser để chọn file Excel
	 * 2. Validate file Excel (loại, kích thước, format)
	 * 3. Đọc dữ liệu từ Excel
	 * 4. Validate từng dòng dữ liệu (tên, email, phone, etc)
	 * 5. Import và hiển thị kết quả (success/error)
	 * 6. Reload bảng dữ liệu
	 */
	private void handleImportExcel() {
		try {
			/* ========== BƯỚC 1: Kiểm tra quyền ========== */
			// Kiểm tra quyền CREATE trước khi import
			UserPermissionContext permissionContext = SecurityContextHolder.get();
			if (!permissionContext.hasPermission("SUPPLIER", PermissionAction.CREATE)) {
				JOptionPane.showMessageDialog(PanelSupplier.this,
						"Bạn không có quyền nhập dữ liệu!",
						"Cảnh báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			/* ========== BƯỚC 2: Mở File Chooser ========== */
			// Tạo file chooser với filter chỉ cho phép file Excel
			JFileChooser fileChooser = new JFileChooser();
			fileChooser.setDialogTitle("Chọn File Excel");
			
			// Chỉ cho phép chọn file Excel
			FileNameExtensionFilter excelFilter = new FileNameExtensionFilter(
					"Excel Files (*.xlsx, *.xls)", "xlsx", "xls"
			);
			fileChooser.setFileFilter(excelFilter);
			
			// Mở dialog
			int result = fileChooser.showOpenDialog(PanelSupplier.this);
			
			// Nếu người dùng không chọn file
			if (result != JFileChooser.APPROVE_OPTION) {
				return;
			}
			
			/* ========== BƯỚC 3: Lấy file selected ========== */
			File selectedFile = fileChooser.getSelectedFile();
			System.out.println("Selected file: " + selectedFile.getAbsolutePath());

			/* ========== BƯỚC 4: Validate file Excel ========== */
			// Kiểm tra loại file, kích thước, format
			ExcelValidator.ValidationResult validation = ExcelValidator.validateFile(selectedFile);
			
			if (!validation.isValid()) {
				// Nếu file không hợp lệ, hiển thị lỗi
				JOptionPane.showMessageDialog(PanelSupplier.this,
						validation.getMessage(),
						"File không hợp lệ",
						JOptionPane.ERROR_MESSAGE);
				return;
			}
			
			System.out.println("✓ File validation passed: " + validation.getMessage());

			/* ========== BƯỚC 5: Đọc dữ liệu từ Excel ========== */
			// Đọc dữ liệu từ sheet 0 (sheet đầu tiên)
			// skipHeaderRow = true (bỏ qua dòng 1 là header)
			// Header columns: Name | Email | Phone | Address | Note
			List<List<String>> excelData = ExcelValidator.readExcelData(
					selectedFile, 
					0,      // sheet index
					true    // skip header row
			);
			
			if (excelData.isEmpty()) {
				JOptionPane.showMessageDialog(PanelSupplier.this,
						"File Excel không chứa dữ liệu",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			System.out.println("✓ Excel data loaded: " + excelData.size() + " rows");

			/* ========== BƯỚC 6: Import dữ liệu ========== */
			// Gọi SupplierImportValidator để validate và import từng dòng
			SupplierImportValidator validator = new SupplierImportValidator();
			ImportResult importResult = validator.validateAndImportSuppliers(excelData);

			System.out.println("Import completed:");
			System.out.println("- Success: " + importResult.getSuccessCount());
			System.out.println("- Errors: " + importResult.getErrorCount());

			/* ========== BƯỚC 7: Hiển thị kết quả ========== */
			// Hiển thị dialog kết quả import
			new SupplierImportResultDialog(parentFrame, importResult);
			
			// Reload table để cập nhật dữ liệu
			loadTableData();

		} catch (Exception ex) {
			System.err.println("Lỗi khi import Excel: " + ex.getMessage());
			ex.printStackTrace();
			
			JOptionPane.showMessageDialog(PanelSupplier.this,
					"Lỗi khi import: " + ex.getMessage(),
					"Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

}
