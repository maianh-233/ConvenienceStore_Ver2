package com.conveniencestore.gui;

import javax.swing.*;

import java.awt.*;
import java.net.URL;

import javax.swing.table.DefaultTableModel;

import java.util.ArrayList;
import java.util.List;

import com.conveniencestore.DTO.ProductResponseDTO;
import com.conveniencestore.bus.InventoryBUS;
import com.conveniencestore.bus.ProductBUS;
import com.conveniencestore.constant.PermissionAction;
import com.conveniencestore.gui.product.InventoryChangeListener;
import com.conveniencestore.gui.product.ProductDialog;
import com.conveniencestore.gui.product.ProductStatPanel;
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

public class PanelProduct extends JPanel implements InventoryChangeListener {
	private JFrame parentFrame;
	// ================= HEADER =================
	private String titlePanel = "Quản lý sản phẩm";
	private CustomButton btnReload;

	// ================= SEARCH =================
	private JTextField txtSearch;
	private CustomButton btnSearch;

	// ================= STAT =================
	private ProductStatPanel productStatPanel;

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
	private final ProductBUS productBUS = new ProductBUS();
	private final InventoryBUS inventoryBUS = new InventoryBUS();
	private DefaultTableModel tableModel;
	private List<ProductResponseDTO> datas = new ArrayList<>();
	private Object[] stat = new Object[2]; // 0: active, 1: inactive, 2: out of stock

	// ================= PAGINATION STATE =================
	private int currentPage = 1;
	private final int pageSize = 10;
	private int totalPages = 1;



	public PanelProduct(JFrame parentFrame) {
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
		btnDelete = new CustomButton("Ngưng Bán", loadIcon("delete"));
		btnEdit = new CustomButton("Sửa", loadIcon("edit"));
		btnRestore = new CustomButton("Restore", loadIcon("restore"));

		// ===== TABLE =====
		table = new JTable();
		tableModel = new DefaultTableModel(
				new Object[] {
						"ID",
						"Tên sản phẩm",
						"Mã SKU",
						"Mã vạch",
						"Tồn Kho",
						"Ngày kiểm kho",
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
		productStatPanel = new ProductStatPanel();

		stat= productBUS.countProductSaleStatus();
		productStatPanel.setActiveProduct((Long) stat[0]);
		productStatPanel.setInActiveProduct((Long) stat[1]);
		productStatPanel.setOutOfStock(inventoryBUS.countLowStock(10));
	}

	private void applyRole() {

		UserPermissionContext ctx = SecurityContextHolder.get();
		btnView.setVisible(ctx.hasPermission("PRODUCT", PermissionAction.VIEW));
		btnAdd.setVisible(ctx.hasPermission("PRODUCT", PermissionAction.CREATE));
		btnEdit.setVisible(ctx.hasPermission("PRODUCT", PermissionAction.UPDATE));
		btnDelete.setVisible(ctx.hasPermission("PRODUCT", PermissionAction.DELETE));
		btnRestore.setVisible(ctx.hasPermission("PRODUCT", PermissionAction.RESTORE));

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

		/* INVENTORY STAT */
		topPanel.add(productStatPanel);
		topPanel.add(Box.createVerticalStrut(15));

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

	
    private void loadStat() {
     
    }

	//
    @Override
    public void onInventoryChanged() {
        loadStat(); 
    }

	private Icon loadIcon(String name) {
		return ImageUtil.scaleIcon(
				new ImageIcon(getIconUrl("/icon/" + name + ".png")),
				18, 18);
	}

	private void loadTableData() {
		datas = productBUS.getAll(currentPage, pageSize);

		tableModel.setRowCount(0);

		for (ProductResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getProductName(),
					u.getSku(),
					u.getBarcode(),
					u.getQuantity(),
					u.getInventoryUpdatedAt(),
					u.getIsActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
			});
		}

		long totalRecords = productBUS.countSearchAndFilter(null);

		totalPages = (int) Math.ceil((double) totalRecords / pageSize);
		updatePaginationButtonVisibility();
	}

	private void loadTableDataWithSearch(String keyword) {

		datas = productBUS.searchAndFilter(
				keyword, // keyword
				currentPage,
				pageSize);

		tableModel.setRowCount(0);

		for (ProductResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getProductName(),
					u.getSku(),
					u.getBarcode(),
					u.getQuantity(),
					u.getInventoryUpdatedAt(),
					u.getIsActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
			});
		}

		long totalRecords = productBUS.countSearchAndFilter(
				keyword);

		totalPages = (int) Math.ceil((double) totalRecords / pageSize);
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
			new ProductDialog(
					parentFrame,
					ProductDialog.MODE_ADD,
					null, newDTO -> {
						datas.add(0, newDTO);
						tableModel.insertRow(0, new Object[] {
								newDTO.getId(),
								newDTO.getProductName(),
								newDTO.getSku(),
								newDTO.getBarcode(),
								newDTO.getQuantity(),
								newDTO.getInventoryUpdatedAt(),
								newDTO.getIsActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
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

			ProductResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsActive() == 0) {
				JOptionPane.showMessageDialog(this,
						"Đối tượng đã ngưng hoạt động!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			int confirm = JOptionPane.showConfirmDialog(this,
					"Bạn có chắc chắn muốn ngưng bán sản phẩm này?",
					"Xác nhận",
					JOptionPane.YES_NO_OPTION);

			if (confirm == JOptionPane.YES_OPTION) {
				try {
					productBUS.deactivate(dto.getId());
					dto.setIsActive(0);
					tableModel.setValueAt("Ngưng hoạt động", selectedRow, 6);
					datas.set(selectedRow, dto);
					JOptionPane.showMessageDialog(this,
							"Ngưng bán sản phẩm thành công!",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);

				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this,
							"Ngưng bán sản phẩm thất bại!",
							"Thông báo",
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

			ProductResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsActive() == 1) {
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
					productBUS.activate(dto.getId());
					dto.setIsActive(1);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Hoạt động", selectedRow, 6);
					JOptionPane.showMessageDialog(this,
							"Khôi phục đối tượng thành công!",
							"Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
					
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this,
							"Khôi phục đối tượng thất bại!",
							"Thông báo",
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

			ProductResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsActive() == 0) {
				JOptionPane.showMessageDialog(this,
						"Không thể chỉnh sửa đối tượng đã ngưng hoạt động!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			new ProductDialog(
					parentFrame,
					ProductDialog.MODE_EDIT,
					dto, updatedDTO -> {
						// ===== 1. CẬP NHẬT LIST datas =====
						datas.set(selectedRow, updatedDTO);
						// ===== 2. UPDATE 1 DÒNG TABLE =====
						tableModel.setValueAt(updatedDTO.getProductName(), selectedRow, 1);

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

			ProductResponseDTO dto = datas.get(selectedRow);

		
			new ProductDialog(
					parentFrame,
					ProductDialog.MODE_VIEW,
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
	}

}

