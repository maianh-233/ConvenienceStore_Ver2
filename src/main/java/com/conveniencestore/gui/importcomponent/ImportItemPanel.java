package com.conveniencestore.gui.importcomponent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;


import java.awt.event.MouseEvent;

import java.awt.event.MouseAdapter;

import java.math.BigDecimal;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.conveniencestore.DTO.ImportItemRequestDTO;
import com.conveniencestore.DTO.ImportItemResponseDTO;
import com.conveniencestore.DTO.OrderItemRequestDTO;
import com.conveniencestore.DTO.ProductResponseDTO;
import com.conveniencestore.bus.ProductBUS;
import com.conveniencestore.gui.order.OrderItemListener;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.gui.utils.ProductListRenderer;
import com.conveniencestore.gui.utils.TableUtil;

public class ImportItemPanel extends JPanel {
    private ProductBUS productBUS = new ProductBUS();
    /* ================= MODE ================= */
    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD = 1;

    private int parentMode = MODE_VIEW;

    /* ================= COMPONENTS ================= */
    private JTextField txtProduct;
    private JSpinner spQuantity;
    private JTextField txtUnitPrice;
    private JTextField txtTotalPrice;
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
    private static final Color NEUTRAL = new Color(107, 114, 128);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    /* ================= DATA ================= */
    private final List<ImportItemResponseDTO> responseItems = new ArrayList<>();
    private ImportItemListener listener;
    private JPopupMenu productPopup;
    private JList<ProductResponseDTO> productList;
    private Long currentSupplierID;
    private List<ImportItemRequestDTO> listImportItem = new ArrayList<>();
    private List<ProductResponseDTO> productSuggestions = new ArrayList<>();
    private List<ProductResponseDTO> listselectedDTO = new ArrayList<>();
    private ProductResponseDTO selectedDTO = null;
    private final Map<Long, Integer> productRowMap = new HashMap<>();

    /* ================= CONSTRUCTOR ================= */
    public ImportItemPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        add(createContent(), BorderLayout.CENTER);
        initProductSuggestion();
        initEvents();
        initProductEvents();
        applyParentMode();
    }

    public void setListener(ImportItemListener listener) {
        this.listener = listener;
    }

    public void setViewData(List<ImportItemResponseDTO> items) {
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
        txtUnitPrice = createTextField(false);
        txtTotalPrice = createTextField(false);
        txtInventoryOriginal = createTextField(false);
        txtInventoryAfter = createTextField(false);
        btnAdd = createButton("Thêm", "/icon/plus.png", SUCCESS);
        btnSaveEdit = createButton("Lưu sửa", "/icon/save.png", SUCCESS);

        addRow(form, "Sản phẩm", txtProduct);
        addRow(form, "Số lượng", spQuantity);
        addRow(form, "Tồn kho trước", txtInventoryOriginal);
        addRow(form, "Tồn kho sau", txtInventoryAfter);
        addRow(form, "Đơn giá", txtUnitPrice);
        addRow(form, "Thành tiền", txtTotalPrice);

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
                new String[] { "Tên sản phẩm", "SL", "Đơn giá", "Thành tiền" }));
        TableUtil.style(table);
        table.setRowHeight(42);

        JScrollPane scroll = new JScrollPane(table);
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
        table.setEnabled(editable);
        btnSaveEdit.setVisible(false);

        if (!editable)
            table.clearSelection();

        revalidate();
        repaint();
    }

    /* ================= TABLE LOAD ================= */
    private void loadTableFromResponse() {
        DefaultTableModel model = getModel();
        model.setRowCount(0);

        for (ImportItemResponseDTO dto : responseItems) {
            model.addRow(new Object[] {
                    dto.getProductName(),
                    dto.getQuantity(),
                    dto.getUnitPrice(),
                    dto.getTotalPrice()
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

    public void setSupplier(Long supplierID) {
        this.currentSupplierID = supplierID;
        // 1. Xóa dữ liệu hiện tại
        listImportItem.clear();
        clearTable();
        // 2. Reset form
        resetForm();
        // 3. Chuẩn bị lại dữ liệu gợi ý cho txtProduct
        loadProductSuggestionBySupplier();
    }

    private void loadProductSuggestionBySupplier() {

        productSuggestions.clear();

        if (currentSupplierID == null)
            return;

        new SwingWorker<List<ProductResponseDTO>, Void>() {

            @Override
            protected List<ProductResponseDTO> doInBackground() {
                return productBUS.getAllBySupplierId(currentSupplierID);
            }

            @Override
            protected void done() {
                try {
                    productSuggestions = get();
                } catch (Exception e) {
                    productSuggestions = new ArrayList<>();
                    JOptionPane.showMessageDialog(
                            ImportItemPanel.this,
                            "Không tải được danh sách sản phẩm");
                }
            }

        }.execute();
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

        String keyword = txtProduct.getText().trim().toLowerCase();

        if (keyword.length() < 2 || productSuggestions == null || productSuggestions.isEmpty()) {
            productPopup.setVisible(false);
            return;
        }

        
        List<ProductResponseDTO> filtered = productSuggestions.stream()
            .filter(p ->
                (p.getSku() != null && p.getSku().toLowerCase().contains(keyword)) ||
                (p.getBarcode() != null && p.getBarcode().contains(keyword)) ||
                (p.getProductName() != null && p.getProductName().toLowerCase().contains(keyword))
            )
            .toList();

        if (filtered.isEmpty()) {
            productPopup.setVisible(false);
            return;
        }

        // Set lại data cho JList
        productList.setListData(filtered.toArray(new ProductResponseDTO[0]));
        productList.setSelectedIndex(0);

        // Tính chiều cao popup
        int width = txtProduct.getWidth();
        int rowHeight = 40;
        int maxRows = 6;

        int height = Math.min(filtered.size(), maxRows) * rowHeight;

        productPopup.setPopupSize(width, height);

        productPopup.show(
            txtProduct,
            0,
            txtProduct.getHeight()
        );
    }

    private void applySelectedProduct() {
        ProductResponseDTO p = productList.getSelectedValue();
        if (p == null)
            return;

        productPopup.setVisible(false);

        txtProduct.setText(p.getBarcode() + " - " + p.getSku() + " - " + p.getProductName());
        txtUnitPrice.setText(p.getPrice().toPlainString());

        spQuantity.setValue(1);

        txtTotalPrice.setText(p.getPrice().toPlainString());
        txtInventoryOriginal.setText(String.valueOf(p.getQuantity()));
        txtInventoryAfter.setText(String.valueOf(p.getQuantity()+1));

        // Gán sản phẩm đang được chọn
        selectedDTO = p;

        txtProduct.requestFocus();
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

    private void updateTotalPriceAndInvebtoryAfter() {
        try {
            int quantity = (Integer) spQuantity.getValue();

            String priceText = txtUnitPrice.getText().trim();
            if (priceText.isEmpty()) {
                txtTotalPrice.setText("0");
                return;
            }

            BigDecimal unitPrice = new BigDecimal(priceText);
            BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));
            txtTotalPrice.setText(total.toPlainString());

            int newQuantity =  quantity+ selectedDTO.getQuantity();
            txtInventoryAfter.setText(String.valueOf(newQuantity));

        } catch (Exception e) {
            txtTotalPrice.setText("0");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void initEvents() {

        // ================= UPDATE TOTAL PRICE =================
        spQuantity.addChangeListener(e -> updateTotalPriceAndInvebtoryAfter() );

        // ================= ADD PRODUCT =================
        btnAdd.addActionListener(e -> {

            if (selectedDTO == null) {
                showError( "Vui lòng chọn sản phẩm!");
                return;
            }

            int inputQty = (Integer) spQuantity.getValue();
            BigDecimal unitPrice = selectedDTO.getPrice();

            if (inputQty <= 0) {
                showError( "Số lượng phải lớn hơn 0!");
                return;
            }

            ImportItemRequestDTO existedItem = listImportItem.stream()
                    .filter(i -> i.getProductId().equals(selectedDTO.getId()))
                    .findFirst()
                    .orElse(null);

            DefaultTableModel model = getModel();

            // ===== UPDATE EXISTED =====
            if (existedItem != null) {

                int newQty = existedItem.getQuantity() + inputQty;

                existedItem.setQuantity(newQty);
                existedItem.setTotalPrice(unitPrice.multiply(BigDecimal.valueOf(newQty)));

                int rowIndex = productRowMap.get(existedItem.getProductId());

                model.setValueAt(newQty, rowIndex, 1);
                model.setValueAt(existedItem.getTotalPrice().toPlainString(), rowIndex, 3);
            }
            // ===== ADD NEW =====
            else {

                ImportItemRequestDTO newItem = new ImportItemRequestDTO();

                newItem.setProductId(selectedDTO.getId());
                newItem.setQuantity(inputQty);
                newItem.setUnitPrice(unitPrice);
                newItem.setTotalPrice(unitPrice.multiply(BigDecimal.valueOf(inputQty)));

                listImportItem.add(newItem);
                listselectedDTO.add(selectedDTO);

                int newRow = model.getRowCount();
                model.addRow(new Object[] {
                        selectedDTO.getProductName(),
                        newItem.getQuantity(),
                        selectedDTO.getPrice(),
                        newItem.getTotalPrice().toPlainString()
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

            ImportItemRequestDTO item = listImportItem.get(row);
            ProductResponseDTO product = listselectedDTO.get(row);

            selectedDTO = product;

            txtProduct.setText(
                            product.getBarcode() + " - " +
                            product.getSku() + " - " +
                            product.getProductName());
            txtProduct.setEditable(false);

            spQuantity.setValue(item.getQuantity());
            txtUnitPrice.setText(item.getUnitPrice().toPlainString());
            txtTotalPrice.setText(item.getTotalPrice().toPlainString());
            txtInventoryOriginal.setText(product.getQuantity()+"");
            txtInventoryAfter.setText(String.valueOf(item.getQuantity()+product.getQuantity()));

            btnAdd.setVisible(false);
            btnSaveEdit.setVisible(true);

        });

        // ================= SAVE EDIT =================
        btnSaveEdit.addActionListener(e -> {

            int row = table.getSelectedRow();
            if (row == -1 || selectedDTO == null)
                return;

            int newQty = (Integer) spQuantity.getValue();

            if (newQty  <= 0) {
                showError( "Số lượng phải lớn hơn 0!");
                return;
            }

            ImportItemRequestDTO item = listImportItem.get(row);

            item.setQuantity(newQty);
            item.setTotalPrice(
                    item.getUnitPrice().multiply(BigDecimal.valueOf(newQty)));

            DefaultTableModel model = getModel();
            model.setValueAt(newQty, row, 1);
            model.setValueAt(item.getTotalPrice().toPlainString(), row, 3);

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

            ImportItemRequestDTO removed = listImportItem.remove(row);
            listselectedDTO.remove(row);
            getModel().removeRow(row);
            productRowMap.remove(removed.getProductId());

            // cập nhật lại index map
            for (int i = row; i < listImportItem.size(); i++) {
                productRowMap.put(listImportItem.get(i).getProductId(), i);
            }

            resetForm();
            notifyChange();
        });
    }

    // ================= RESET FORM =================
    private void resetForm() {
        txtProduct.setText("");
        txtInventoryOriginal.setText("");
        txtInventoryAfter.setText("");
        txtUnitPrice.setText("");
        txtTotalPrice.setText("");
        spQuantity.setValue(1);
        selectedDTO = null;
    }

    // Truyền ListOrderItem ra ngoài
    public void setImportItemListener(ImportItemListener listener) {
        this.listener = listener;
    }

    private void notifyChange() {
        if (listener != null) {
            listener.onImportItemChanged(listImportItem);
        }
    }
}
