package com.conveniencestore.gui.order;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import com.conveniencestore.DTO.CustomerResponseDTO;
import com.conveniencestore.DTO.OrderItemRequestDTO;
import com.conveniencestore.DTO.OrderItemResponseDTO;
import com.conveniencestore.DTO.OrderRequestDTO;
import com.conveniencestore.DTO.OrderResponseDTO;
import com.conveniencestore.DTO.PaymentRequestDTO;
import com.conveniencestore.DTO.PromotionResponseDTO;
import com.conveniencestore.DTO.UserDTO;
import com.conveniencestore.bus.CustomerBUS;
import com.conveniencestore.bus.OrderBUS;
import com.conveniencestore.bus.PromotionBUS;
import com.conveniencestore.constant.CustomerTier;
import com.conveniencestore.constant.OrderStatus;
import com.conveniencestore.constant.PaymentMethod;
import com.conveniencestore.constant.PaymentStatus;
import com.conveniencestore.constant.PromotionType;
import com.conveniencestore.gui.utils.ComboItem;
import com.conveniencestore.gui.utils.CustomButton;
import com.conveniencestore.gui.utils.DialogSubmitListener;
import com.conveniencestore.gui.utils.ImageUtil;
import com.conveniencestore.gui.utils.ModernScrollBarUI;
import com.conveniencestore.security.AuthContext;
import com.conveniencestore.util.ValidationUtil;

public class OrderDialog extends JDialog {

    /* ================= MODE ================= */
    public static final int MODE_VIEW = 0;
    public static final int MODE_ADD = 1;
    private final int mode;
    
    /* ================= FORMAT ================= */
    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /* ================= COMPONENTS ================= */
    private JTextField txtId;
    private JTextField txtOrderNumber;
    private JTextField txtCustomer;
    private JTextField txtStaff;
    private JLabel lblOrderStatus;
    private JLabel lblIsDeleted;
    private JTextField txtCreatedAt;
    private JTextField txtShippingAddress;
    private JTextField txtisOnline;
    private JTextField txtUpdatedAt;
    private JTextArea txtNote;
    private JTextField  txtPromotion;
    private JComboBox<PromotionResponseDTO> cmbPromotion;
    private JTextField txtSubtotal;
    private JTextField txtDiscount;
    private JTextField txtTotal;
    private JComboBox<ComboItem<PaymentMethod>> cmbPaymentMethod;
    private JTextField txtTransactionRef;
    private JLabel lblPaymentStatus;
    private OrderItemPanel orderItemPanel;
    private CustomButton btnSave;
    private CustomButton btnEdit;

    /* ================= THEME ================= */
    private static final Color PRIMARY = new Color(22, 163, 74);
    private static final Color PRIMARY_DARK = new Color(21, 128, 61);
    private static final Color BORDER = new Color(187, 247, 208);
    private static final Color LABEL_COLOR = new Color(22, 101, 52);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    /* ================= BIẾN TOÁN CỤC ================= */
    private UserDTO employee; 
    private PromotionResponseDTO promotion = null; 
    private CustomerResponseDTO customer = null; 
    private CustomerBUS customerBUS = new CustomerBUS();
    private PromotionBUS promotionBUS = new PromotionBUS();
    private List<OrderItemRequestDTO> listOrderItem = new ArrayList<>();
    private OrderResponseDTO dto;
    private List<OrderItemResponseDTO> orderItems;
    private OrderBUS orderBUS = new OrderBUS();
    private Map<String, JPanel> rows = new LinkedHashMap<>();
    private BigDecimal subtotal = BigDecimal.ZERO ;
    private BigDecimal discount = BigDecimal.ZERO;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private DialogSubmitListener<OrderResponseDTO> listener;


    /* ================= CONSTRUCTOR ================= */
    public OrderDialog(
            JFrame parent,
            int mode,
            OrderResponseDTO dto,
            List<OrderItemResponseDTO> orderItems,
            DialogSubmitListener<OrderResponseDTO> listener) {

        super(parent, true);
        this.mode = mode;
        this.dto = dto;
        this.orderItems = orderItems;
        this.listener= listener;

        setTitle(getTitleByMode());
        setSize(760, 720);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(Color.WHITE);

        add(createHeader(), BorderLayout.NORTH);
        add(createScrollableForm(), BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);

        if (dto != null)
            bindDTO(dto);
        applyMode();
        initEventHandlers();

        setVisible(true);

    }

    /* ================= HEADER ================= */
    private JPanel createHeader() {
        JLabel title = new JLabel(getTitleByMode());
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_DARK);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        panel.setBackground(Color.WHITE);
        panel.add(title);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY));
        return panel;
    }

    /* ================= SCROLL FORM ================= */
    private JScrollPane createScrollableForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // ===== Fields =====
        txtId = createTextField();
        txtOrderNumber = createTextField();
        txtCustomer = createTextField();
        txtPromotion = createTextField();
        txtStaff = createTextField();
        lblOrderStatus = createStatusLabel();
        txtShippingAddress = createTextField();
        txtisOnline = createTextField();
        lblIsDeleted = createStatusLabel();
        txtCreatedAt = createTextField();
        txtUpdatedAt = createTextField();
        txtNote = createTextArea();
        cmbPromotion = new JComboBox<PromotionResponseDTO>();
        cmbPromotion.setFont(FIELD_FONT);
        txtSubtotal = createTextField();
        txtDiscount = createTextField();
        txtTotal = createTextField();
        cmbPaymentMethod = createPaymentMethodCombo();
        cmbPaymentMethod.setFont(FIELD_FONT);
        txtTransactionRef = createTextField();
        lblPaymentStatus = createStatusLabel();

        // ===== Rows =====
        addRow(form, "ID", txtId);
        addRow(form, "Mã đơn", txtOrderNumber);
        addRow(form, "Khách hàng", txtCustomer);
        addRow(form, "Nhân viên", txtStaff);
        addRow(form, "Địa chỉ", txtShippingAddress);
        addRow(form, "Loại đơn", txtisOnline);
        addRow(form, "Trạng thái đơn", lblOrderStatus);
        addRow(form, "Xóa", lblIsDeleted);
        addRow(form, "Ngày tạo", txtCreatedAt);
        addRow(form, "Ngày cập nhật", txtUpdatedAt);
        addRow(form, "Ghi chú", new JScrollPane(txtNote));
        addSectionTitle(form, "Danh sách sản phẩm");

        orderItemPanel = new OrderItemPanel();

        orderItemPanel.setOrderItemListener(items -> {
            listOrderItem = items;
            recalculateTotal();
        });

        form.add(orderItemPanel);
        form.add(Box.createVerticalStrut(12));
        addSectionTitle(form, "Thanh toán");
        form.add(Box.createVerticalStrut(12));
        addRow(form, "Khuyến mãi", txtPromotion);
        addRow(form, "Chọn khuyến mãi", cmbPromotion);
        addRow(form, "Tạm tính", txtSubtotal);
        addRow(form, "Giảm giá", txtDiscount);
        addRow(form, "Tổng tiền", txtTotal);
        addRow(form, "PT thanh toán", cmbPaymentMethod);
        addRow(form, "Mã GD", txtTransactionRef);
        addRow(form, "TT thanh toán", lblPaymentStatus);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, Integer.MAX_VALUE));

        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));

        return scroll;
    }

    /* ================= ROW UTILS ================= */
    private JComboBox<ComboItem<PaymentMethod>> createPaymentMethodCombo() {
        JComboBox<ComboItem<PaymentMethod>> combo = new JComboBox<>();

        combo.addItem(new ComboItem<>(null, "Chọn phương thức thanh toán"));

        for (PaymentMethod status : PaymentMethod.values()) {
            combo.addItem(new ComboItem<>(status, status.getDisplayName()));
        }

        return combo;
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

    private void addSectionTitle(JPanel parent, String title) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JLabel lbl = new JLabel("\t << " + title + " >>");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lbl.setForeground(PRIMARY_DARK);
        lbl.setBorder(BorderFactory.createEmptyBorder(12, 0, 6, 0));

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 1));
        accent.setBackground(PRIMARY);
        accent.setOpaque(true);

        wrapper.add(accent, BorderLayout.WEST);
        wrapper.add(lbl, BorderLayout.CENTER);
        wrapper.setBackground(new Color(240, 253, 244));
        wrapper.setOpaque(true);
        wrapper.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        parent.add(wrapper);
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

    private JTextArea createTextArea() {
        JTextArea area = new JTextArea(4, 20);
        area.setFont(FIELD_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(new Color(240, 253, 244));
        area.setBorder(BorderFactory.createLineBorder(BORDER));
        return area;
    }

    private JLabel createStatusLabel() {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setFont(FIELD_FONT);
        lbl.setOpaque(true);
        lbl.setPreferredSize(new Dimension(120, 36));
        lbl.setBorder(BorderFactory.createLineBorder(BORDER));
        return lbl;
    }

    /* ================= BUTTONS ================= */
    private JPanel createButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        btnSave = new CustomButton("Lưu",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/save.png")), 18, 18));
        btnEdit = new CustomButton("Sửa",
                ImageUtil.scaleIcon(
                        new ImageIcon(getClass().getResource("/icon/edit.png")), 18, 18));

        btnSave.setBackgroundColor(PRIMARY);
        btnEdit.setBackgroundColor(PRIMARY_DARK);

        panel.add(btnEdit);
        panel.add(btnSave);

        return panel;
    }

    /* ================= MODE ================= */
    private void applyMode() {
        switch (mode) {
            case MODE_VIEW -> {
                hideRow("Chọn khuyến mãi");
                orderItemPanel.setViewData(orderItems);
                setViewOnly();
                btnSave.setVisible(false);
                btnEdit.setVisible(false);
            }
            case MODE_ADD -> {
                orderItemPanel.setAddMode();
                hideRow("ID");
                hideRow("Trạng thái đơn");
                hideRow("Xóa");
                hideRow("Ngày tạo");
                hideRow("Ngày cập nhật");
                hideRow("TT thanh toán");
                hideRow("Mã GD");
                hideRow("Loại đơn");
                txtPromotion.setEnabled(false);

                loadPromotions();

                employee = AuthContext.get();

                txtStaff.setText(
                        employee != null ? employee.getFullName() + " (" + employee.getUsername() + ")" : "N/A");
                txtStaff.setEditable(false);

                txtOrderNumber.setText(orderBUS.generateOrderNumber());
                txtOrderNumber.setEditable(false);

                txtSubtotal.setEditable(false);
                txtDiscount.setEditable(false);
                txtTotal.setEditable(false);

                txtCustomer.setEnabled(true);

                btnEdit.setVisible(false);
            }

        }
    }

    private void setViewOnly() {
        for (Component c : rows.values()) {
            c.setEnabled(false);
        }
        txtNote.setEnabled(false);
    }

    private void hideRow(String key) {
        JPanel row = rows.get(key);
        if (row != null)
            row.setVisible(false);
    }

    /* ================= STATUS CUSTOM ================= */
    private void setOrderStatus(OrderStatus status) {
        lblOrderStatus.setText(status.getDisplayName());
        lblOrderStatus.setForeground(new Color(22, 101, 52));
        lblOrderStatus.setBackground(new Color(220, 252, 231));
    }

    private void setPaymentStatus(PaymentStatus status) {
        lblPaymentStatus.setText(status.getDisplayName());
        Color bg = switch (status) {
            case COMPLETED -> new Color(220, 252, 231);
            case FAILED, CANCELLED -> new Color(254, 226, 226);
            default -> new Color(254, 249, 195);
        };
        lblPaymentStatus.setBackground(bg);
    }

    private void setIsDeleted(int value) {
        boolean active = value == 0;
        lblIsDeleted.setText(active ? "Tồn tại" : "Đã xóa");
        lblIsDeleted.setBackground(
                active ? new Color(220, 252, 231) : new Color(254, 226, 226));
    }

    /* ================= BIND DTO ================= */
    private void bindDTO(OrderResponseDTO dto) {
        txtId.setText(String.valueOf(dto.getId()));
        txtOrderNumber.setText(dto.getOrderNumber());
        txtCustomer.setText(dto.getCustomerName());
        txtStaff.setText(dto.getStaffName());
        txtPromotion.setText(dto.getPromotionCode());
        txtisOnline.setText (dto.getIsOnline()==1? "Đơn online" : "Đơn tại chỗ");
        txtShippingAddress.setText(dto.getShippingAddress());

        setOrderStatus(dto.getStatus());
        setIsDeleted(dto.getIsDeleted());

        if (dto.getCreatedAt() != null) {
            txtCreatedAt.setText(dto.getCreatedAt().format(UI_DATE));
        }

        if (dto.getUpdatedAt() != null) {
            txtUpdatedAt.setText(dto.getUpdatedAt().format(UI_DATE));
        }

        txtNote.setText(dto.getNote());

        txtSubtotal.setText(
                dto.getSubtotal() != null ? dto.getSubtotal().toString() : "0");
        txtDiscount.setText(
                dto.getDiscount() != null ? dto.getDiscount().toString() : "0");
        txtTotal.setText(
                dto.getTotalAmount() != null ? dto.getTotalAmount().toString() : "0");

        // ===== Payment =====
        cmbPaymentMethod.setSelectedItem(dto.getPaymentMethod());
        txtTransactionRef.setText(dto.getTransactionref());
        setPaymentStatus(dto.getPaymentStatus());
    }

    private String getTitleByMode() {
        return switch (mode) {
            case MODE_ADD -> "Tạo đơn hàng";
            default -> "Xem đơn hàng";
        };
    }

    // Lấy danh sách khuyến mãi để hiển thị trong Combobox
    private void loadPromotions() {

        cmbPromotion.removeAllItems();

        CustomerTier tier = (customer == null)
                ? CustomerTier.REGULAR
                : customer.getTier();

        List<PromotionResponseDTO> promotions = promotionBUS.getValidPromotionsForSale(tier);

        // Item mặc định
        PromotionResponseDTO nonePromotion = new PromotionResponseDTO();
        nonePromotion.setId(null);
        nonePromotion.setName("Không áp dụng khuyến mãi nào");

        cmbPromotion.addItem(nonePromotion);

        for (PromotionResponseDTO p : promotions) {
            cmbPromotion.addItem(p);
        }

        cmbPromotion.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof PromotionResponseDTO promo) {
                    if (promo.getId() == null) {
                        setText("Chọn khuyến mãi");
                    } else {
                        setText(promo.getCode() + " - " + promo.getName());
                    }
                }
                return this;
            }
        });

        cmbPromotion.setSelectedIndex(0);
    }

    // Tính toán Tổng tiền
    private void recalculateTotal() {

        if (listOrderItem != null) {
            for (OrderItemRequestDTO item : listOrderItem) {
                if (item.getTotalPrice() != null) {
                    subtotal = subtotal.add(item.getTotalPrice());
                }
            }
        }

        txtSubtotal.setText(subtotal.toPlainString());

        discount = calculateDiscount(subtotal);
        txtDiscount.setText(discount.toPlainString());

        totalAmount = subtotal.subtract(discount);

        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }

        txtTotal.setText(totalAmount.toPlainString());
    }

    // Tính khuyến mãi
    private boolean canApplyPromotion(
            PromotionResponseDTO promo,
            BigDecimal subtotal) {
        if (promo == null)
            return false;

        LocalDateTime now = LocalDateTime.now();
        if (promo.getStartAt() != null && now.isBefore(promo.getStartAt()))
            return false;
        if (promo.getEndAt() != null && now.isAfter(promo.getEndAt()))
            return false;

        if (promo.getMinOrderAmount() != null &&
                subtotal.compareTo(promo.getMinOrderAmount()) < 0) {
            return false;
        }

        if (promo.getMaxUses() != null && promo.getMaxUses() <= 0)
            return false;

        return true;
    }

    private BigDecimal calculateDiscount(BigDecimal subtotal) {

        if (!canApplyPromotion(promotion, subtotal)) {
            return BigDecimal.ZERO;
        }

  

        // GIẢM THEO %
        if (promotion.getType() == PromotionType.PERCENT) {

            discount = subtotal
                    .multiply(promotion.getValue())
                    .divide(BigDecimal.valueOf(100));

        }
        // GIẢM THEO TIỀN CỐ ĐỊNH
        else if (promotion.getType() == PromotionType.AMOUNT) {

            discount = promotion.getValue();
        }

        // Không cho giảm vượt quá subtotal
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        return discount;
    }

    private void searchCustomer() {
        String keyword = txtCustomer.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập số điện thoại hoặc email để tìm kiếm khách hàng.",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            customer = null;
            return;
        }

        try {
            if (ValidationUtil.isValidPhoneVN(keyword)) {
                customer = customerBUS.findByPhone(keyword);
            } else if (ValidationUtil.isValidEmail(keyword)) {
                customer = customerBUS.findByEmail(keyword);
            } else {
                throw new IllegalArgumentException("invalid");
            }

            txtCustomer.setText(customer.getFullName() + " (" + customer.getTier().getDisplayName() + ")");
            txtShippingAddress.setText(customer.getAddress());
            loadPromotions(); 

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Không tìm thấy khách hàng phù hợp.",
                    "Thông tin", JOptionPane.INFORMATION_MESSAGE);
            customer = null;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    private void initEventHandlers() {
        cmbPromotion.addActionListener(e -> {
            PromotionResponseDTO selected = (PromotionResponseDTO) cmbPromotion.getSelectedItem();

            if (selected == null || selected.getId() == null) {
                promotion = null;
                
            } else {
                promotion = selected;
                txtPromotion.setText(selected.getCode());
            }

            recalculateTotal();
        });

        txtCustomer.addActionListener(e -> {
            searchCustomer();
        });

        btnSave.addActionListener(e -> {
            btnSave.setEnabled(false);
            try {
                // Lấy dự liệu
                String orderNumber = txtOrderNumber.getText().trim();
                String note = txtNote.getText().trim();
                String address = txtShippingAddress.getText().trim();
      

                // Kiểm tra dữ liệu đầu vào
                if (note!=null && note.length() > 200) {
                    showError("Mô tả không được vượt quá 200 ký tự");
                    return;
                }

                if (address!=null && address.length() > 200) {
                    showError("Địa chỉ không được vượt quá 200 ký tự");
                    return;
                }

                            
                PaymentMethod paymentMethod = null;
                Object selected = cmbPaymentMethod.getSelectedItem();
                if (selected instanceof ComboItem<?>) {
                    @SuppressWarnings("unchecked")
                    ComboItem<PaymentMethod> item = (ComboItem<PaymentMethod>) selected;
                    paymentMethod = item.getValue();
                }

                if(paymentMethod==null){
                    showError("Hãy chọn phương thức thanh toán");
                    return;
                }

                if(listOrderItem == null || listOrderItem.isEmpty()){
                    showError("Hãy chọn sản phẩm");
                    return;
                }

                // Tạo OrderRequestDTO
                OrderRequestDTO order = new OrderRequestDTO();
                order.setOrderNumber(orderNumber);
                order.setStatus(OrderStatus.PENDING);
                order.setSubtotal(subtotal);
                order.setDiscount(discount);
                order.setTotalAmount(totalAmount);
                order.setNote(note);
                order.setShippingAddress(address);
                order.setStatus(OrderStatus.PENDING);
                order.setIsOnline(0);
                order.setCustomerId(customer!=null ? customer.getId() : null);
                order.setStaffId(employee!=null ? employee.getId() : null);
                order.setPromotionId(promotion !=null ? promotion.getId() : null);

                // Tạo PaymentRequestDTO
                PaymentRequestDTO payment = new PaymentRequestDTO();
                payment.setAmount(totalAmount);
                payment.setMethod(paymentMethod);
                payment.setStatus(PaymentStatus.PENDING);

                OrderResponseDTO created = orderBUS.createOrder(order,listOrderItem, payment);
        
                if (listener != null)
                    listener.onSubmit(created);
                dispose();
                
            } catch (RuntimeException ex){
                showError(ex.getMessage());
            } finally {
                btnSave.setEnabled(true);
            }
        });
    }

}
