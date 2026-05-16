package com.conveniencestore.gui.exportcomponent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.conveniencestore.DTO.InventoryExportItemRequestDTO;
import com.conveniencestore.DTO.InventoryExportItemResponseDTO;
import com.conveniencestore.DTO.OrderItemRequestDTO;
import com.conveniencestore.DTO.ProductResponseDTO;
import com.conveniencestore.bus.ProductBUS;
import com.conveniencestore.gui.order.OrderItemListener;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.gui.utils.ProductListRenderer;
import com.conveniencestore.gui.utils.TableUtil;

public class ExportItemPanel extends JPanel {
	private ProductBUS productBUS = new ProductBUS();

	/* ================= MODE ================= */
	public static final int MODE_VIEW = 0;
	public static final int MODE_ADD = 1;
	private int parentMode = MODE_VIEW;

	/* ================= COMPONENTS ================= */
	private JTextField txtProduct;
	private JSpinner spQuantity;
	private JTextArea txtDescription;
	private JTextField txtInventoryOriginal;
	private JTextField txtInventoryAfter;
	private CustomButton btnAdd;
	private CustomButton btnSaveEdit;
	private CustomButton btnEdit;
	private CustomButton btnDelete;
	private JPanel formSection;
	private JTable table;

	/* ================= THEME ================= */
	private static final Color PRIMARY_DARK = new Color(21, 128, 61);
	private static final Color DANGER = new Color(153, 27, 27);
	private static final Color BORDER = new Color(187, 247, 208);
	private static final Color LABEL_COLOR = new Color(22, 101, 52);
	private static final Color SUCCESS = new Color(34, 197, 94);
	private static final Color WARNING = new Color(217, 119, 6);
	private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
	private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

	private JPopupMenu productPopup;
	private JList<ProductResponseDTO> productList;
	private List<InventoryExportItemRequestDTO> listExportItem = new ArrayList<>();
	private List<ProductResponseDTO> listselectedDTO = new ArrayList<>();
	private final Map<Long, Integer> productRowMap = new HashMap<>();
	private ExportItemListener listener;
	private final List<InventoryExportItemResponseDTO> responseItems = new ArrayList<>();
	private ProductResponseDTO selectedDTO = null;

	/* ================= CONSTRUCTOR ================= */
	public ExportItemPanel() {
		setLayout(new BorderLayout());
		setOpaque(false);
		add(createContent(), BorderLayout.CENTER);
		initProductSuggestion();
		initEvents();
		initProductEvents();
		applyParentMode();
	}

	public void setViewData(List<InventoryExportItemResponseDTO> items) {
		parentMode = MODE_VIEW;
		responseItems.clear();
		responseItems.addAll(items);

		setBorder(BorderFactory.createLineBorder(
				new Color(187, 247, 208),
				1));

		applyParentMode();
		loadTableFromResponse();
	}

	public void setAddMode() {
		parentMode = MODE_ADD;
		responseItems.clear();
		applyParentMode();
		clearTable();
	}

	/* ================= MAIN CONTENT ================= */
	private JPanel createContent() {
		JPanel wrapper = new JPanel();
		wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
		wrapper.setOpaque(false);

		formSection = createFormSection();
		wrapper.add(formSection);
		wrapper.add(Box.createVerticalStrut(12));
		wrapper.add(createTableSection());

		return wrapper;
	}

	/* ================= FORM SECTION ================= */
	private JPanel createFormSection() {
		JPanel form = new JPanel();
		form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
		form.setOpaque(false);

		addSectionTitle(form, "Thêm / sửa sản phẩm");

		txtProduct = createTextField(true);
		spQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
		txtInventoryOriginal = createTextField(false);
		txtInventoryAfter = createTextField(false);

		txtDescription = new JTextArea(4, 20);
		txtDescription.setFont(FIELD_FONT);
		txtDescription.setLineWrap(true);
		txtDescription.setWrapStyleWord(true);
		txtDescription.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		JScrollPane noteScroll = new JScrollPane(txtDescription);
		noteScroll .getVerticalScrollBar().setUI(new ModernScrollBarUI());
		noteScroll .getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
		noteScroll .setHorizontalScrollBarPolicy(
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		noteScroll.setBorder(BorderFactory.createLineBorder(BORDER));

		btnAdd = createButton("Thêm", "/icon/plus.png", SUCCESS);
		btnSaveEdit = createButton("Lưu sửa", "/icon/save.png", SUCCESS);

		addRow(form, "Sản phẩm", txtProduct);
		addRow(form, "Số lượng", spQuantity);
		addRow(form, "Note", noteScroll);
		addRow(form, "Tồn kho ban đầu", txtInventoryOriginal);
		addRow(form, "Tồn kho sau xuất", txtInventoryAfter);

		JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		btnRow.setOpaque(false);
		btnRow.add(btnAdd);
		btnRow.add(btnSaveEdit);

		form.add(btnRow);
		return form;
	}

	/* ================= TABLE SECTION ================= */
	private JPanel createTableSection() {
		JPanel panel = new JPanel(new BorderLayout(8, 8));
		panel.setOpaque(false);

		addSectionTitle(panel, "Danh sách sản phẩm");

		btnEdit = createButton("Sửa", "/icon/edit.png", WARNING);
		btnDelete = createButton("Xóa", "/icon/delete.png", DANGER);

		JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		top.setOpaque(false);
		top.add(btnEdit);
		top.add(btnDelete);

		table = new JTable(new DefaultTableModel(
				new Object[][] {},
				new String[] { "Tên sản phẩm", "Note", "SL xuất kho" }));
		TableUtil.style(table);
		table.setRowHeight(42);

		JScrollPane scroll = new JScrollPane(table);
		scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
		scroll .getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
		scroll .setHorizontalScrollBarPolicy(
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(BorderFactory.createLineBorder(BORDER));

		panel.add(top, BorderLayout.NORTH);
		panel.add(scroll, BorderLayout.CENTER);
		return panel;
	}

	/* ================= APPLY MODE ================= */
	private void applyParentMode() {
		boolean editable = parentMode != MODE_VIEW;
		formSection.setVisible(editable);
		btnEdit.setVisible(editable);
		btnDelete.setVisible(editable);
		btnSaveEdit.setVisible(false);

		table.setEnabled(editable);

		if (!editable)
			table.clearSelection();

		revalidate();
		repaint();
	}

	/* ================= TABLE LOAD ================= */
	private void loadTableFromResponse() {
		DefaultTableModel model = getModel();
		model.setRowCount(0);

		for (InventoryExportItemResponseDTO dto : responseItems) {
			model.addRow(new Object[] {
					dto.getProductName(),
					dto.getNote(),
					dto.getQuantity()
			});
		}
	}

	private void clearTable() {
		getModel().setRowCount(0);
	}

	private DefaultTableModel getModel() {
		return (DefaultTableModel) table.getModel();
	}

	/* ================= UI UTIL ================= */
	private void addSectionTitle(JPanel parent, String title) {
		JLabel lbl = new JLabel(title);
		lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
		lbl.setForeground(PRIMARY_DARK);
		lbl.setBorder(BorderFactory.createEmptyBorder(8, 0, 6, 0));
		parent.add(lbl);
	}

	private void addRow(JPanel parent, String label, Component field) {
		JPanel row = new JPanel(new BorderLayout(10, 6));
		row.setOpaque(false);

		JLabel lbl = new JLabel(label);
		lbl.setFont(LABEL_FONT);
		lbl.setForeground(LABEL_COLOR);
		lbl.setPreferredSize(new Dimension(120, 36));

		row.add(lbl, BorderLayout.WEST);
		row.add(field, BorderLayout.CENTER);

		parent.add(row);
		parent.add(Box.createVerticalStrut(6));
	}

	private JTextField createTextField(boolean editable) {
		JTextField txt = new JTextField();
		txt.setEditable(editable);
		txt.setFont(FIELD_FONT);
		txt.setPreferredSize(new Dimension(200, 36));
		txt.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER),
				BorderFactory.createEmptyBorder(0, 10, 0, 10)));
		return txt;
	}

	private CustomButton createButton(String text, String icon, Color bg) {
		CustomButton btn = new CustomButton(
				text,
				ImageUtil.scaleIcon(
						new ImageIcon(getClass().getResource(icon)), 18, 18));
		btn.setBackgroundColor(bg);
		return btn;
	}

	// Khởi tạo popup + JList để chọn sản phẩm
	private void initProductSuggestion() {

		productPopup = new JPopupMenu();
		productPopup.setFocusable(false);
		productPopup.setBorder(BorderFactory.createLineBorder(
				new Color(187, 247, 208), 1));

		productList = new JList<>();
		productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		productList.setVisibleRowCount(6);
		productList.setCellRenderer(new ProductListRenderer());

		JScrollPane scroll = new JScrollPane(productList);
		scroll.setBorder(null);

		scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
		scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
		scroll.setHorizontalScrollBarPolicy(
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

		productPopup.add(scroll);

		// ================= EVENTS =================

		productList.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					applySelectedProduct();
				}
			}
		});

		productList.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					applySelectedProduct();
				}
				if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
					productPopup.setVisible(false);
					txtProduct.requestFocus();
				}
			}
		});
	}

	private void suggestProduct() {

		String keyword = txtProduct.getText().trim();

		if (keyword.length() < 2) {
			productPopup.setVisible(false);
			return;
		}

		List<ProductResponseDTO> results = productBUS.searchSkuOrBarcode(keyword);

		if (results.isEmpty()) {
			productPopup.setVisible(false);
			return;
		}

		productList.setListData(results.toArray(new ProductResponseDTO[0]));
		productList.setSelectedIndex(0);

		int width = txtProduct.getWidth();
		int rowHeight = 40;
		int maxRows = 6;

		int height = Math.min(results.size(), maxRows) * rowHeight;

		productPopup.setPopupSize(width, height);

		productPopup.show(
				txtProduct,
				0,
				txtProduct.getHeight());
	}

	private void applySelectedProduct() {
		ProductResponseDTO p = productList.getSelectedValue();
		if (p == null)
			return;

		productPopup.setVisible(false);
		
		txtProduct.setText(p.getBarcode() + " - " + p.getSku() + " - " + p.getProductName());
		txtInventoryOriginal.setText(String.valueOf(p.getQuantity()));
		spQuantity.setValue(1);
		txtInventoryAfter.setText(String.valueOf(p.getQuantity()+1));
		txtDescription.setText("");

		// Gán sản phẩm đang được chọn
		selectedDTO = p;
		txtProduct.requestFocus();
	}

	private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

	private void initProductEvents() {

		txtProduct.addKeyListener(new KeyAdapter() {

			@Override
			public void keyReleased(KeyEvent e) {

				if (e.getKeyCode() == KeyEvent.VK_UP ||
						e.getKeyCode() == KeyEvent.VK_DOWN ||
						e.getKeyCode() == KeyEvent.VK_ENTER) {
					return;
				}

				suggestProduct();
			}

			@Override
			public void keyPressed(KeyEvent e) {

				if (!productPopup.isVisible())
					return;

				// ↓ Điều hướng xuống list
				if (e.getKeyCode() == KeyEvent.VK_DOWN) {
					productList.requestFocus();
					productList.setSelectedIndex(0);
				}

				// Enter để chọn nhanh
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					applySelectedProduct();
				}
			}
		});

		txtProduct.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {

				// Delay nhẹ để Swing kịp cập nhật focus
				SwingUtilities.invokeLater(() -> {
					Component focusOwner = KeyboardFocusManager
							.getCurrentKeyboardFocusManager()
							.getFocusOwner();

					// Nếu focus đang ở JList hoặc trong popup thì KHÔNG đóng
					if (focusOwner != null &&
							SwingUtilities.isDescendingFrom(focusOwner, productPopup)) {
						return;
					}

					productPopup.setVisible(false);
				});
			}
		});
	}

	private void updateQuantityAfter() {
		try {
			int exportquantity= (Integer) spQuantity.getValue();
			int quantity = selectedDTO.getQuantity();

			if (exportquantity > quantity){
				showError( "Số lượng không được lớn hơn tồn kho");
				return;
			}

			int quantityAfter = quantity - exportquantity;
			txtInventoryAfter.setText(quantityAfter + "");
		} catch (Exception e) {
			txtInventoryAfter.setText("");
		}
	}

	private void initEvents() {

		// ================= UPDATE TOTAL PRICE =================
		spQuantity.addChangeListener(e -> updateQuantityAfter());

		// ================= ADD PRODUCT =================
		btnAdd.addActionListener(e -> {

			if (selectedDTO == null) {
				showError( "Vui lòng chọn sản phẩm!");
				return;
			}

			int exportQty = (Integer) spQuantity.getValue();

			int stockQty = selectedDTO.getQuantity();

			if (exportQty <= 0) {
				showError("Số lượng phải lớn hơn 0!");
				return;
			}

			InventoryExportItemRequestDTO  existedItem = listExportItem.stream()
					.filter(i -> i.getProductId().equals(selectedDTO.getId()))
					.findFirst()
					.orElse(null);

			DefaultTableModel model = getModel();

			// ===== UPDATE EXISTED =====
			if (existedItem != null) {
				int newexportQty = existedItem.getQuantity() + exportQty;

				if (newexportQty > stockQty) {
					showError(
							"Số lượng vượt quá tồn kho! (Tồn: " + stockQty + ")");
					return;
				}

			
				String note = txtDescription.getText();
				if (note.isEmpty() == false && note.length() > 200) {
					showError("Mô tả không được vượt quá 200 ký tự ");
					return;
				}

				
				existedItem.setQuantity(newexportQty);
				existedItem.setNote(note);

				int rowIndex = productRowMap.get(existedItem.getProductId());

				model.setValueAt(existedItem.getNote(), rowIndex , 1);
				model.setValueAt(newexportQty, rowIndex , 2);
			}
			// ===== ADD NEW =====
			else {

				if (exportQty > stockQty) {
					showError(
							"Số lượng vượt quá tồn kho! (Tồn: " + stockQty + ")");
					return;
				}

				String note = txtDescription.getText();
				if (note.isEmpty() == false && note.length() > 200) {
					showError("Mô tả không được vượt quá 200 ký tự ");
					return;
				}

				InventoryExportItemRequestDTO newItem = new InventoryExportItemRequestDTO();

				newItem.setProductId(selectedDTO.getId());
				newItem.setQuantity(exportQty);
				newItem.setNote(note);
				

				listExportItem.add(newItem);
				listselectedDTO.add(selectedDTO);

				int newRow = model.getRowCount();
				model.addRow(new Object[] {	
						selectedDTO.getProductName(),
						newItem.getNote(),
						newItem.getQuantity()
				});

				productRowMap.put(newItem.getProductId(), newRow);
			}

			resetForm();
			notifyChange();
		});

		// ================= EDIT =================
		btnEdit.addActionListener(e -> {

			int row = table.getSelectedRow();
			if (row == -1) {
				showError( "Vui lòng chọn một dòng!");
				return;
			}

			InventoryExportItemRequestDTO item = listExportItem.get(row);
			ProductResponseDTO product = listselectedDTO.get(row);

			selectedDTO = product;

			txtProduct.setText(
					product.getBarcode() + " - " +
							product.getSku() + " - " +
							product.getProductName());
			txtProduct.setEditable(false);

			spQuantity.setValue(product.getQuantity()-item.getQuantity());
			txtDescription.setText(item.getNote());
			txtInventoryAfter.setText(String.valueOf(item.getQuantity()));
			txtInventoryOriginal.setText(String.valueOf(product.getQuantity()));

			btnAdd.setVisible(false);
			btnSaveEdit.setVisible(true);

		});

		// ================= SAVE EDIT =================
		btnSaveEdit.addActionListener(e -> {

			int row = table.getSelectedRow();
			if (row == -1 || selectedDTO == null)
				return;

			int newQty = (Integer) spQuantity.getValue();
			int stockQty = selectedDTO.getQuantity();

			if (newQty <= 0 || newQty > stockQty) {
				showError(
						"Số lượng không hợp lệ! (Tồn: " + stockQty + ")");
				return;
			}

			String note = txtDescription.getText();
			if (note.isEmpty() == false && note.length() > 200) {
				showError("Mô tả không được vượt quá 200 ký tự ");
				return;
			}

			InventoryExportItemRequestDTO item = listExportItem.get(row);

			item.setQuantity(newQty);
			item.setNote(note);

			DefaultTableModel model = getModel();

			model.setValueAt(note, row , 1);
			model.setValueAt(newQty, row, 2);

			resetForm();
			btnAdd.setVisible(true);
			btnSaveEdit.setVisible(false);
			txtProduct.setEditable(true);
			notifyChange();
		});

		// ================= DELETE =================
		btnDelete.addActionListener(e -> {

			int row = table.getSelectedRow();
			if (row == -1) {
				showError( "Vui lòng chọn một dòng!");
				return;
			}

			int confirm = JOptionPane.showConfirmDialog(
					this,
					"Bạn có chắc chắn muốn xóa sản phẩm này?",
					"Xác nhận",
					JOptionPane.YES_NO_OPTION);

			if (confirm != JOptionPane.YES_OPTION)
				return;

			InventoryExportItemRequestDTO removed = listExportItem.remove(row);
			listselectedDTO.remove(row);
			getModel().removeRow(row);
			productRowMap.remove(removed.getProductId());

			// cập nhật lại index map
			for (int i = row; i < listExportItem.size(); i++) {
				productRowMap.put(listExportItem.get(i).getProductId(), i);
			}

			resetForm();
			notifyChange();
		});
	}

	// ================= RESET FORM =================
	private void resetForm() {
		spQuantity.setValue(1);
		txtProduct.setText("");
		txtDescription.setText("");
		txtInventoryOriginal.setText("");
		txtInventoryAfter.setText("");
		txtProduct.setEditable(true);
		selectedDTO = null;
		txtProduct.requestFocus();
	}

	// Truyền ListOrderItem ra ngoài
	public void setExportItemListener(ExportItemListener listener) {
		this.listener = listener;
	}

	private void notifyChange() {
		if (listener != null) {
			listener.onExportItemChanged(listExportItem);
		}
	}
}
