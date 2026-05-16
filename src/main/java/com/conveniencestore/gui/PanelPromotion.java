package com.conveniencestore.gui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import com.conveniencestore.DTO.PromotionResponseDTO;
import com.conveniencestore.bus.PromotionBUS;
import com.conveniencestore.constant.PermissionAction;
import com.conveniencestore.gui.promotion.PromotionDialog;
import com.conveniencestore.gui.promotion.PromotionStatPanel;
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

public class PanelPromotion extends JPanel {
	private JFrame parentFrame;
	// ================= HEADER =================
	private String titlePanel = "Quản lý khuyến mãi";
	private CustomButton btnReload;

	// ================= SEARCH =================
	private JTextField txtSearch;
	private CustomButton btnSearch;
	// ================= STAT =================
	private PromotionStatPanel promotionStatPanel;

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
	private final PromotionBUS promotionBUS = new PromotionBUS();
	private DefaultTableModel tableModel;
	private List<PromotionResponseDTO> datas = new ArrayList<>();

	// ================= PAGINATION STATE =================
	private int currentPage = 1;
	private final int pageSize = 10;
	private int totalPages = 1;

	private long[] stat = new long[2]; // [0] = active, [1] = inactive

	public PanelPromotion(JFrame parentFrame) {
		this.parentFrame = parentFrame;
		initComponent();
		initLayout();
		initEvent();
		loadTableData();
		applyRole() ;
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
		btnDelete = new CustomButton("Ngưng", loadIcon("delete"));
		btnEdit = new CustomButton("Sửa", loadIcon("edit"));
		btnRestore = new CustomButton("Restore", loadIcon("restore"));

		// ===== TABLE =====
		table = new JTable();
		// Tạo header bảng
		tableModel = new DefaultTableModel(
				new Object[] {
						"ID",
						"CODE",
						"Tên",
						"Loại",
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
		promotionStatPanel = new PromotionStatPanel();

		// LOAD STAT
		stat = promotionBUS.countPromotionStatus();
		promotionStatPanel.setcardActivePromotion(stat[0]);
		promotionStatPanel.setcardInActivePromotion(stat[1]);
	}

	private void applyRole() {

		UserPermissionContext ctx = SecurityContextHolder.get();
		btnView.setVisible(ctx.hasPermission("PROMOTION", PermissionAction.VIEW));
		btnAdd.setVisible(ctx.hasPermission("PROMOTION", PermissionAction.CREATE));
		btnEdit.setVisible(ctx.hasPermission("PROMOTION", PermissionAction.UPDATE));
		btnDelete.setVisible(ctx.hasPermission("PROMOTION", PermissionAction.DELETE));
		btnRestore.setVisible(ctx.hasPermission("PROMOTION", PermissionAction.RESTORE));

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
		topPanel.add(promotionStatPanel);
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
		datas = promotionBUS.getAllIncludingInactive(currentPage, pageSize);

		tableModel.setRowCount(0); 

		for (PromotionResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getCode(),
					u.getName(),
					u.getType(),
					u.getIsActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
			});
		}

		totalPages = promotionBUS.getTotalPages(pageSize);
		updatePaginationButtonVisibility();
	}

	private void loadTableDataWithSearch(String keyword) {
		datas = promotionBUS.searchAndFilter(
				keyword,
				null,
				null,
				currentPage,
				pageSize);

		tableModel.setRowCount(0); 

		for (PromotionResponseDTO u : datas) {
			tableModel.addRow(new Object[] {
					u.getId(),
					u.getCode(),
					u.getName(),
					u.getType(),
					u.getIsActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
			});
		}

		totalPages = promotionBUS.getTotalPagesSearch(keyword, null, null, pageSize);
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
			new PromotionDialog(
					parentFrame,
					PromotionDialog.MODE_ADD,
					null, newDTO -> {
						// ===== 1. CẬP NHẬT LIST datas =====
						datas.add(0, newDTO); // Thêm vào đầu list

						// ===== 2. THÊM 1 DÒNG TABLE =====
						tableModel.insertRow(0, new Object[] {
								newDTO.getId(),
								newDTO.getCode(),
								newDTO.getName(),
								newDTO.getType(),
								newDTO.getIsActive() == 1 ? "Hoạt động" : "Ngưng hoạt động"
						});

						// ===== 2. Cập Nhât STAT =====
						stat[0]++; // Tăng số lượng active lên 1
						promotionStatPanel.setcardActivePromotion(stat[0]);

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

			PromotionResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsActive() == 0) {
				JOptionPane.showMessageDialog(this,
						"Đối tượng đã ngưng hoạt động!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			int confirm = JOptionPane.showConfirmDialog(this,
					"Bạn có chắc chắn muốn ngưng khuyến mãi này?",
					"Xác nhận",
					JOptionPane.YES_NO_OPTION);

			if (confirm == JOptionPane.YES_OPTION) {
				try {
					promotionBUS.deactivate(dto.getId());
					// CẬP NHẬT TABLE
					dto.setIsActive(0);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Ngưng hoạt động", selectedRow, 4);
					JOptionPane.showMessageDialog(this,
							"Ngưng khuyến mãi thành công!",
							"Thành công",
							JOptionPane.INFORMATION_MESSAGE);
					// CẬP NHẬT STAT
					stat[0]--; // Giảm số lượng active đi 1
					stat[1]++; // Tăng số lượng inactive lên 1
					promotionStatPanel.setcardActivePromotion(stat[0]);
					promotionStatPanel.setcardInActivePromotion(stat[1]);
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this,
							"Ngưng khuyến mãi thất bại: " + ex.getMessage(),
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

			PromotionResponseDTO dto = datas.get(selectedRow);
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
					promotionBUS.activate(dto.getId());
					// CẬP NHẬT TABLE
					dto.setIsActive(1);
					datas.set(selectedRow, dto);
					tableModel.setValueAt("Hoạt động", selectedRow, 4);
					JOptionPane.showMessageDialog(this,
							"Khôi phục thành công!",
							"Thành công",
							JOptionPane.INFORMATION_MESSAGE);
					// CẬP NHẬT STAT
					stat[0]++; // Tăng số lượng active lên 1
					stat[1]--; // Giảm số lượng inactive đi 1
					promotionStatPanel.setcardActivePromotion(stat[0]);
					promotionStatPanel.setcardInActivePromotion(stat[1]);
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this,
							"Khôi phục thất bại: " + ex.getMessage(),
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

			PromotionResponseDTO dto = datas.get(selectedRow);
			if (dto.getIsActive() == 0) {
				JOptionPane.showMessageDialog(this,
						"Không thể chỉnh sửa đối tượng đã ngưng hoạt động!",
						"Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			new PromotionDialog(
					parentFrame,
					PromotionDialog.MODE_EDIT,
					dto, updatedDTO -> {
						// ===== 1. CẬP NHẬT LIST datas =====
						datas.set(selectedRow, updatedDTO);

						// ===== 2. UPDATE 1 DÒNG TABLE =====
						tableModel.setValueAt(updatedDTO.getName(), selectedRow, 1);
						tableModel.setValueAt(updatedDTO.getType(), selectedRow, 2);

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

			PromotionResponseDTO dto = datas.get(selectedRow);
			new PromotionDialog(
					parentFrame,
					PromotionDialog.MODE_VIEW,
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
			// ===== 2. Cập Nhât STAT =====
			stat = promotionBUS.countPromotionStatus();
			
			promotionStatPanel.setcardActivePromotion(stat[0]);
			promotionStatPanel.setcardInActivePromotion(stat[1]);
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

