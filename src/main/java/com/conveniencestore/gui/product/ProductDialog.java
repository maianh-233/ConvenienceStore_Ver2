package com.conveniencestore.gui.product;

import com.conveniencestore.DTO.CategoryResponseDTO;
import com.conveniencestore.DTO.ProductRequestDTO;
import com.conveniencestore.DTO.ProductResponseDTO;
import com.conveniencestore.DTO.SupplierResponseDTO;
import com.conveniencestore.DTO.UnitResponseDTO;
import com.conveniencestore.bus.CategoryBUS;
import com.conveniencestore.bus.InventoryBUS;
import com.conveniencestore.bus.ProductBUS;
import com.conveniencestore.bus.UnitBUS;
import com.conveniencestore.bus.SupplierBUS;
import com.conveniencestore.gui.utils.ComboItem;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.DialogSubmitListener;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.service.ImageUploadService;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

import com.conveniencestore.entity.Inventory;

public class ProductDialog extends JDialog {

    /* ========== MODE ========== */
    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD = 1;
    public static final int MODE_EDIT = 2;

    private final int mode;
    private final ProductResponseDTO dto;

    /* ========== COMPONENT ========== */
    private JLabel lblImg;
    private CustomButton btnChonAnh;
    private JTextField txtId, txtSku, txtBarcode, txtProductName;
    private JTextField txtPrice, txtCost, txtQuantity;
    private JTextArea txtDescription;
    private JTextField txtCreatedAt, txtUpdatedAt;
    private JLabel lblStatus;
    private JTextField txtCategory, txtSupplier, txtUnit;
    private JComboBox<ComboItem<Long>> cbbCategory;
    private JComboBox<ComboItem<Long>> cbbSupplier;
    private JComboBox<ComboItem<Long>> cbbUnit;
    private CustomButton btnAdd, btnEdit;

    /* ========== THEME ========== */
    private static final Color PRIMARY = new Color(22, 163, 74);
    private static final Color PRIMARY_DARK = new Color(21, 128, 61);
    private static final Color BORDER = new Color(187, 247, 208);
    private static final Color LABEL_COLOR = new Color(22, 101, 52);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /* ========== ROW MAP ========== */
    private final Map<String, JPanel> rows = new LinkedHashMap<>();
    private DialogSubmitListener<ProductResponseDTO> listener;
    private final ProductBUS bus = new ProductBUS();
    private final InventoryBUS inventoryBUS = new InventoryBUS();
    private ImageUploadService imageService = new ImageUploadService();

    private File selectedImageFile;
    private boolean isImageChanged = false;
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB


    /* ========== CONSTRUCTOR ========== */
    public ProductDialog(
            JFrame parent,
            int mode,
            ProductResponseDTO dto,
            DialogSubmitListener<ProductResponseDTO> listener) {
        super(parent, true);
        this.mode = mode;
        this.dto = dto;
        this.listener = listener;

        setTitle(getTitleByMode());
        setSize(720, 760);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(Color.WHITE);

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);

        if (dto != null)
            bindDTO(dto);
        applyMode();
        initEvent();
        setVisible(true);
    }

    /* ================= HEADER ================= */
    private JPanel createHeader() {
        JLabel title = new JLabel(getTitleByMode());
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_DARK);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY));
        panel.add(title);
        return panel;
    }

    /* ================= CONTENT ================= */
    private JScrollPane createContent() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(Color.WHITE);

        root.add(createImagePanel());
        root.add(Box.createVerticalStrut(10));
        root.add(createFormPanel());

        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        return scroll;
    }

    /* ================= IMAGE ================= */
    private void setProductImage(String imgPath) {

        if (imgPath != null) {
            try {
                URL imageUrl = new URL(imgPath);
                Image image = ImageIO.read(imageUrl);

                if (image != null) {
                    Image scaled = image.getScaledInstance(
                            320, 320, Image.SCALE_SMOOTH);
                    lblImg.setIcon(new ImageIcon(scaled));
                } else {
                    System.out.println("ImageIO đọc ảnh = null");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            ImageIcon icon;
            icon = new ImageIcon(getClass().getResource("/icon/imgproduct.jpg"));
            lblImg.setIcon(ImageUtil.scaleIcon(icon, 150, 150));
        }

    }

    private JPanel createImagePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        lblImg = new JLabel();
        lblImg.setPreferredSize(new Dimension(170, 170));
        lblImg.setMaximumSize(new Dimension(170, 170));
        lblImg.setBorder(BorderFactory.createLineBorder(BORDER));
        lblImg.setHorizontalAlignment(SwingConstants.CENTER);
        lblImg.setAlignmentX(Component.CENTER_ALIGNMENT);

        setProductImage(null);

        btnChonAnh = new CustomButton(
                "Chọn ảnh",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/image.png")),
                        16, 16));
        btnChonAnh.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblImg);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnChonAnh);
        return panel;
    }

    /* ================= FORM ================= */
    private JPanel createFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(0, 16, 10, 16));

        txtId = createTextField();
        txtSku = createTextField();
        txtBarcode = createTextField();
        txtProductName = createTextField();
        txtPrice = createTextField();
        txtCost = createTextField();
        txtCreatedAt = createTextField();
        txtUpdatedAt = createTextField();
        txtQuantity = createTextField();

        txtCategory = createTextField();
        txtSupplier = createTextField();
        txtUnit = createTextField();

        txtDescription = new JTextArea(4, 20);
        txtDescription.setFont(FIELD_FONT);
        txtDescription.setLineWrap(true);
        txtDescription.setBorder(BorderFactory.createLineBorder(BORDER));

        cbbCategory = createCategoryCombo();
        cbbSupplier = createSupplierCombo();
        cbbUnit = createUnitCombo();
        lblStatus = createStatusLabel();

        addRow(form, "ID", txtId);
        addRow(form, "SKU", txtSku);
        addRow(form, "Barcode", txtBarcode);
        addRow(form, "Tên sản phẩm", txtProductName);

        // Chỉ hiện khi ở mode Add hoặc Edit
        addRow(form, "Chọn danh mục", cbbCategory);
        addRow(form, "Chọn nhà cung cấp", cbbSupplier);
        addRow(form, "Chọn đơn vị", cbbUnit);

        addRow(form, "Danh mục", txtCategory);
        addRow(form, "Nhà cung cấp", txtSupplier);
        addRow(form, "Đơn vị", txtUnit);

        addRow(form, "Giá bán", txtPrice);
        addRow(form, "Giá nhập", txtCost);
        addRow(form, "Số lượng", txtQuantity);
        addRow(form, "Trạng thái", lblStatus);

        addRow(form, "Mô tả", new JScrollPane(txtDescription));
        addRow(form, "Ngày tạo", txtCreatedAt);
        addRow(form, "Ngày cập nhật", txtUpdatedAt);

        return form;
    }

    private void addRow(JPanel parent, String label, Component field) {
        JPanel row = new JPanel(new BorderLayout(10, 6));
        row.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(LABEL_COLOR);
        lbl.setPreferredSize(new Dimension(150, 36));

        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);

        parent.add(row);
        parent.add(Box.createVerticalStrut(6));
        rows.put(label, row);
    }

    /* ================= FIELD FACTORY ================= */
    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(FIELD_FONT);
        txt.setPreferredSize(new Dimension(200, 36));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        return txt;
    }

    private JLabel createStatusLabel() {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setFont(FIELD_FONT);
        lbl.setOpaque(true);
        lbl.setPreferredSize(new Dimension(120, 36));
        lbl.setBorder(BorderFactory.createLineBorder(BORDER));
        return lbl;
    }

    private JComboBox<ComboItem<Long>> createCategoryCombo() {
        JComboBox<ComboItem<Long>> cb = new JComboBox<>();
        if(mode==MODE_VIEW){
            cb.setEnabled(false); // chỉ xem, không cho chọn
            return cb;
        }
        CategoryBUS categoryBUS = new CategoryBUS();

        List<CategoryResponseDTO> categories = categoryBUS.getAll();
         cb.addItem(new ComboItem<>(null, "-- Chọn danh mục --"));
        
        for (CategoryResponseDTO category : categories) {
            cb.addItem(new ComboItem<>(category.getId(), category.getName()));
        }
        return cb;
    }

    private JComboBox<ComboItem<Long>> createSupplierCombo() {
        JComboBox<ComboItem<Long>> cb = new JComboBox<>();
        if(mode==MODE_VIEW){
            cb.setEnabled(false); // chỉ xem, không cho chọn
            return cb;
        
        }
        SupplierBUS supplierBUS = new SupplierBUS();

        List<SupplierResponseDTO> suppliers = supplierBUS.getAll();
        cb.addItem(new ComboItem<>(null, "-- Chọn nhà cung cấp --"));
        
        for (SupplierResponseDTO supplier : suppliers) {

            cb.addItem(new ComboItem<>(supplier.getId(), supplier.getName()));
        }
        return cb;
    }

    private JComboBox<ComboItem<Long>> createUnitCombo() {
        JComboBox<ComboItem<Long>> cb = new JComboBox<>();
        if(mode==MODE_VIEW){
            cb.setEnabled(false); 
            return cb;
        }
        UnitBUS unitBUS = new UnitBUS();

        List<UnitResponseDTO> units = unitBUS.getAll();

        cb.addItem(new ComboItem<>(null, "-- Chọn đơn vị --"));

        for (UnitResponseDTO unit : units) {
            cb.addItem(new ComboItem<>(unit.getId(), unit.getName()));
        }
        return cb;
    }



    /* ================= DTO ================= */
    private void bindDTO(ProductResponseDTO p) {
        txtId.setText(String.valueOf(p.getId()));
        txtSku.setText(p.getSku());
        txtBarcode.setText(p.getBarcode());
        txtProductName.setText(p.getProductName());
        txtPrice.setText(p.getPrice() == null ? "" : p.getPrice().toString());
        txtCost.setText(p.getCost() == null ? "" : p.getCost().toString());
        txtDescription.setText(p.getDescription());
        txtQuantity.setText(p.getQuantity() == null ? "" : p.getQuantity().toString());
        txtCreatedAt.setText(p.getCreatedAt() == null ? "" : p.getCreatedAt().format(UI_DATE));
        txtUpdatedAt.setText(p.getUpdatedAt() == null ? "" : p.getUpdatedAt().format(UI_DATE));

        txtCategory.setText(p.getCategoryName());
        txtSupplier.setText(p.getSupplierName());
        txtUnit.setText(p.getUnitName());

        lblStatus.setText(p.getIsActive() == 1 ? "Hoạt động" : "Ngưng hoạt động");
        lblStatus.setBackground(p.getIsActive() == 1
                ? new Color(220, 252, 231)
                : new Color(254, 226, 226));



        setProductImage(p.getImageUrl());
    }

    /* ================= MODE ================= */
    private void applyMode() {
        switch (mode) {
            case MODE_VIEW -> {
                hideRow("Chọn nhà cung cấp");
                hideRow("Chọn danh mục");
                hideRow("Chọn đơn vị");
                rows.values().forEach(r -> r.setEnabled(false));
                btnAdd.setVisible(false);
                btnEdit.setVisible(false);
                btnChonAnh.setVisible(false);
            }
            case MODE_ADD -> {
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                hideRow("Trạng thái");
                hideRow("ID");
                hideRow("SKU");
                hideRow("Barcode");
                hideRow("Số lượng");
                txtId.setEnabled(false);
                btnEdit.setVisible(false);
            }
            case MODE_EDIT -> {
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                txtSku.setEnabled(false);
                txtBarcode.setEnabled(false);
                txtId.setEnabled(false);
                btnAdd.setVisible(false);
            }
        }
    }

    private void hideRow(String key) {
        JPanel row = rows.get(key);
        if (row != null)
            row.setVisible(false);
    }

    private String getTitleByMode() {
        return switch (mode) {
            case MODE_ADD -> "Thêm sản phẩm";
            case MODE_EDIT -> "Sửa sản phẩm";
            default -> "Xem sản phẩm";
        };
    }

    /* ================= BUTTON ================= */
    private JPanel createButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(Color.WHITE);
        btnAdd = new CustomButton("Thêm",
                ImageUtil.scaleIcon(new ImageIcon(getClass().getResource("/icon/plus.png")), 18, 18));
        btnEdit = new CustomButton("Sửa",
                ImageUtil.scaleIcon(new ImageIcon(getClass().getResource("/icon/edit.png")), 18, 18));
        panel.add(btnEdit);
        panel.add(btnAdd);
        return panel;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void initEvent() {
        cbbCategory.addActionListener(e -> {
            ComboItem<Long> selectedItem =
                    (ComboItem<Long>) cbbCategory.getSelectedItem();

            if (selectedItem != null) {
                txtCategory.setText(selectedItem.toString());
            }
        });
        cbbSupplier.addActionListener(e -> {
            ComboItem<Long> selectedItem =
                    (ComboItem<Long>) cbbSupplier.getSelectedItem();

            if (selectedItem != null) {
                txtSupplier.setText(selectedItem.toString());
            }
        });
        cbbUnit.addActionListener(e -> {
            ComboItem<Long> selectedItem =
                    (ComboItem<Long>) cbbUnit.getSelectedItem();

            if (selectedItem != null) {
                txtUnit.setText(selectedItem.toString());
            }
        });
        btnChonAnh.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Chọn ảnh đại diện");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Image files (*.jpg, *.jpeg, *.png)",
                    "jpg", "jpeg", "png"));

            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
                return;

            File file = chooser.getSelectedFile();
            if (file == null || !file.exists()) {
                showError("File không hợp lệ");
                return;
            }

            // Giới hạn 5MB
            if (file.length() > 5 * 1024 * 1024) {
                showError("Ảnh không được vượt quá 5MB");
                return;
            }
           
            try {
                ImageIcon preview = new ImageIcon(file.getAbsolutePath());
                Image scaled = preview.getImage()
                        .getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                lblImg.setIcon(new ImageIcon(scaled));

                selectedImageFile = file;
                isImageChanged = true;

            } catch (Exception ex) {
                showError("Không thể hiển thị ảnh");
            }
        });

        btnAdd.addActionListener(e -> {
            btnAdd.setEnabled(false);
            try {
                String name = txtProductName.getText().trim();
                String priceStr = txtPrice.getText().trim();
                String costStr = txtCost.getText().trim();
                String note = txtDescription.getText().trim();

                if (name.isEmpty() || priceStr.isEmpty() || costStr.isEmpty()) {
                    showError("Vui lòng nhập đầy đủ thông tin bắt buộc");
                    return;
                }

                if (name.length() > 255) {
                    showError("Tên sản phẩm không được vượt quá 255 ký tự");
                    return;
                }

                BigDecimal price = new BigDecimal(priceStr);
                BigDecimal cost = new BigDecimal(costStr);

                if (price.compareTo(BigDecimal.ZERO) <= 0 ||
                        cost.compareTo(BigDecimal.ZERO) < 0 ||
                        cost.compareTo(price) > 0) {
                    showError("Giá bán / giá vốn không hợp lệ");
                    return;
                }

                Long categoryId = ((ComboItem<Long>) cbbCategory.getSelectedItem()).getValue();
                Long supplierId = ((ComboItem<Long>) cbbSupplier.getSelectedItem()).getValue();
                Long unitId = ((ComboItem<Long>) cbbUnit.getSelectedItem()).getValue();

                // Kiểm tra đã chọn danh mục, nhà cung cấp, đơn vị chưa
                if (categoryId == null) {
                    showError("Vui lòng chọn danh mục");
                    return;
                }
                if (supplierId == null) {
                    showError("Vui lòng chọn nhà cung cấp");
                    return;
                }
                if (unitId == null) {
                    showError("Vui lòng chọn đơn vị");
                    return;
                }

                // Nếu có viết mô tả thì kiểm tra độ dài
                if (!note.isEmpty() && note.length() > 1000) {
                    showError("Mô tả không được vượt quá 1000 ký tự");
                    return;
                }

                ProductRequestDTO req = new ProductRequestDTO();
                req.setProductName(name);
                req.setPrice(price);
                req.setCost(cost);
                req.setCategoryId(categoryId);
                req.setSupplierId(supplierId);
                req.setUnitId(unitId);
                req.setDescription(note);



                ProductResponseDTO created = bus.create(req);

                if (isImageChanged && selectedImageFile != null){
                    bus.updateProductImage(
                            selectedImageFile,
                            created.getId(),
                            null);
                }


                if (listener != null)
                    listener.onSubmit(created);

                JOptionPane.showMessageDialog(this,
                        "Thêm sản phẩm thành công",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();

            } catch (RuntimeException ex) {

                showError(ex.getMessage());
            }finally{
                btnAdd.setEnabled(true);
            }
        });

        btnEdit.addActionListener(e -> {
            btnEdit.setEnabled(false);
            try {
                String name = txtProductName.getText().trim();
                String priceStr = txtPrice.getText().trim();
                String costStr = txtCost.getText().trim();
                String note = txtDescription.getText().trim();

                if (name.isEmpty() || priceStr.isEmpty() || costStr.isEmpty()) {
                    showError("Vui lòng nhập đầy đủ thông tin");
                    return;
                }
                if (note!=null && note.length() > 200) {
                    showError("Mô tả không được vượt quá 200 ký tự");
                    return;
                }

                BigDecimal price = new BigDecimal(priceStr);
                BigDecimal cost = new BigDecimal(costStr);

                if (price.compareTo(BigDecimal.ZERO) <= 0 ||
                        cost.compareTo(BigDecimal.ZERO) < 0 ||
                        cost.compareTo(price) > 0) {
                    showError("Giá bán / giá vốn không hợp lệ");
                    return;
                }

                ProductRequestDTO req = new ProductRequestDTO();
                req.setId(dto.getId());
                req.setProductName(name);
                req.setPrice(price);
                req.setCost(cost);
                req.setDescription(note);
                req.setCategoryId(
                    cbbCategory.getSelectedItem() != null
                            ? ((ComboItem<Long>) cbbCategory.getSelectedItem()).getValue()
                            : dto.getCategoryId()
                );
                req.setSupplierId(
                    cbbSupplier.getSelectedItem() != null
                        ? ((ComboItem<Long>) cbbSupplier.getSelectedItem()).getValue()
                        : null
                );
                req.setUnitId(
                    cbbUnit.getSelectedItem() != null
                        ? ((ComboItem<Long>) cbbUnit.getSelectedItem()).getValue()
                        : null
                );
                ProductResponseDTO updated = bus.updateInfor(req);
                if (isImageChanged && selectedImageFile != null){
                    bus.updateProductImage(
                            selectedImageFile,
                            updated.getId(),
                            dto.getImageUrlId());
                }

                if (listener != null)
                    listener.onSubmit(updated);

                JOptionPane.showMessageDialog(this,
                        "Cập nhật sản phẩm thành công",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();

            } catch (RuntimeException ex) {
                showError(ex.getMessage());
            }finally{
                btnEdit.setEnabled(true);
            }
        });

    }
}

