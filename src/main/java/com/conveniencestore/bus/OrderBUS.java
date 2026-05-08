package com.conveniencestore.bus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.MonthlyRevenueDTO;
import com.conveniencestore.DTO.OrderItemRequestDTO;
import com.conveniencestore.DTO.OrderRequestDTO;
import com.conveniencestore.DTO.OrderResponseDTO;
import com.conveniencestore.DTO.PaymentRequestDTO;
import com.conveniencestore.constant.OrderStatus;
import com.conveniencestore.constant.PaymentMethod;
import com.conveniencestore.constant.PaymentStatus;
import com.conveniencestore.dao.CustomerDAO;
import com.conveniencestore.dao.InventoryDAO;
import com.conveniencestore.dao.OrderDAO;
import com.conveniencestore.dao.OrderItemDAO;
import com.conveniencestore.dao.PaymentDAO;
import com.conveniencestore.dao.PromotionDAO;
import com.conveniencestore.dao.UserDAO;
import com.conveniencestore.entity.Customer;
import com.conveniencestore.entity.Order;
import com.conveniencestore.entity.OrderItem;
import com.conveniencestore.entity.Payment;
import com.conveniencestore.entity.Product;
import com.conveniencestore.entity.Promotion;
import com.conveniencestore.entity.User;
import com.conveniencestore.mapper.OrderItemMapper;
import com.conveniencestore.mapper.OrderMapper;
import com.conveniencestore.mapper.PaymentMapper;

public class OrderBUS extends BaseBUS {

    private final OrderDAO orderDAO = new OrderDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final OrderItemDAO orderitemDAO = new OrderItemDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final PromotionDAO promotionDAO = new PromotionDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void injectSession(Session session) {
        orderDAO.setSession(session);
        inventoryDAO.setSession(session);
        orderitemDAO.setSession(session);
        paymentDAO.setSession(session);
        promotionDAO.setSession(session);
        customerDAO.setSession(session);
        userDAO.setSession(session);
    }

    /* ================= CREATE ORDER ================= */
    public OrderResponseDTO createOrder(
            OrderRequestDTO dto,
            List<OrderItemRequestDTO> itemDtos,
            PaymentRequestDTO paymentDto) {

        return execute(() -> {
            ensureTrue(dto != null, "Dữ liệu đơn hàng không hợp lệ");

            ensureTrue(itemDtos != null && !itemDtos.isEmpty(), "Đơn hàng phải có ít nhất một mặt hàng");

            ensureTrue(paymentDto != null, "Dữ liệu thanh toán không hợp lệ");

            if (dto.getOrderNumber() == null || dto.getOrderNumber().isBlank()) {

                dto.setOrderNumber(generateOrderNumber());

            }

            Order order = OrderMapper.toEntity(dto);
            // Nhân viên xử lí
            User staff = userDAO.findById(dto.getStaffId());
            order.setStaff(staff);

            if (dto.getCustomerId() == null) {
                order.setCustomer(null);
            } else {
                Customer customer = customerDAO.findById(dto.getCustomerId());
                order.setCustomer(customer);
            }

            orderDAO.insert(order);

            if (dto.getPromotionId() == null) {
                order.setPromotion(null);
            } else {
                Promotion promotion = promotionDAO.findById(dto.getPromotionId());
                order.setPromotion(promotion);
            }

            List<OrderItem> items = new ArrayList<>();

            for (OrderItemRequestDTO itemDto : itemDtos) {
                OrderItem oi = OrderItemMapper.toEntity(itemDto);
                oi.setOrder(order);
                if (itemDto.getProductId() != null) {

                    Product prod = new Product();
                    prod.setId(itemDto.getProductId());

                    oi.setProduct(prod);
                }

                int updated = inventoryDAO.updateQuantityAtomic(itemDto.getProductId(), -itemDto.getQuantity());
                ensureTrue(updated == 1,
                        "Tồn kho không đủ cho sản phẩm id " + itemDto.getProductId());

                items.add(oi);
            }
            orderitemDAO.insertAll(items);

            // --- handle payment --------------------------------------------------
            Payment payment = PaymentMapper.toEntity(paymentDto);
            payment.setOrder(order);
            payment.setStatus(PaymentStatus.COMPLETED);
            order.setPayment(payment);

            paymentDAO.insert(payment);

            // ================= APPLY PROMOTION =================
            if (dto.getPromotionId() != null) {

                ensureTrue(
                        order.getPromotion() == null,
                        "Khuyến mãi này đã được áp dụng cho đơn hàng rồi");

                boolean success = promotionDAO.consume(dto.getPromotionId());

                ensureTrue(
                        success,
                        "Khuyến mãi đã hết lượt sử dụng");

                Promotion promotion = new Promotion();
                promotion.setId(dto.getPromotionId());
                order.setPromotion(promotion);
            }

            // Tích điểm khách hàng và tăng hạng khách hàng
            if (dto.getCustomerId() != null) {

                boolean updated = customerDAO.accumulatePointsAndUpgradeTier(
                        dto.getCustomerId(),
                        order.getTotalAmount());

                ensureTrue(updated, "Không thể tích điểm cho khách hàng");
            }

            order.setStatus(OrderStatus.DELIVERED);

            // --- return response -------------------------------------------------
            return OrderMapper.toResponseDTO(orderDAO.findById(order.getId()));
        }, "Tạo đơn hàng thất bại");
    }

    /* ================= UPDATE STATUS ================= */

    public void updateStatus(Long id, OrderStatus status) {
        executeVoid(() -> {
            orderDAO.updateStatus(id, status);
        }, "Cập nhật trạng thái đơn hàng thất bại");
    }

    /* ================= SOFT DELETE ================= */

    public void softDelete(Long id) {
        executeVoid(() -> {
            orderDAO.softDelete(id);
        }, "Xóa đơn hàng thất bại");
    }

    /* ================= RESTORE ================= */

    public void restore(Long id) {
        executeVoid(() -> {
            orderDAO.restore(id);
        }, "Khôi phục đơn hàng thất bại");
    }

    /* ================= GET BY ID ================= */

    public OrderResponseDTO getById(Long id) {
        return executeReadOnly(() -> {
            var order = orderDAO.findById(id);
            return order != null ? OrderMapper.toResponseDTO(order) : null;
        });
    }

    /* ================= GET ALL ================= */

    public List<OrderResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() -> orderDAO.findAll(page, size)
                .stream()
                .map(OrderMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    /* ================= SEARCH + FILTER ================= */

    public List<OrderResponseDTO> searchAndFilter(
            String keyword,
            OrderStatus status,
            Long customerId,
            Long staffId,
            int page,
            int size) {

        return executeReadOnly(() -> orderDAO.searchAndFilter(
                keyword, status, customerId, staffId, page, size)
                .stream()
                .map(OrderMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    /* ================= COUNT ================= */

    public long countSearchAndFilter(
            String keyword,
            OrderStatus status,
            Long customerId,
            Long staffId) {

        return executeReadOnly(() -> orderDAO.countSearchAndFilter(keyword, status, customerId, staffId));
    }

    /* ================= STATISTICS ================= */

    public long countByStatus(OrderStatus status) {
        return executeReadOnly(() -> orderDAO.countByStatus(status));
    }

    public BigDecimal sumTotalAmountByStatus(OrderStatus status) {
        return executeReadOnly(() -> orderDAO.sumTotalAmountByStatus(status));
    }

    /* ================= SEARCH + FILTER ADVANCED ================= */

    public List<OrderResponseDTO> searchAndFilterAdvanced(
            String keyword,
            OrderStatus orderStatus,
            PaymentStatus paymentStatus,
            PaymentMethod paymentMethod,
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size) {

        return executeReadOnly(() -> orderDAO.searchAndFilterAdvanced(
                keyword,
                orderStatus,
                paymentStatus,
                paymentMethod,
                startDate,
                endDate,
                page,
                size)
                .stream()
                .map(OrderMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    /* ================= COUNT SEARCH + FILTER ADVANCED ================= */

    public long countSearchAndFilterAdvanced(
            String keyword,
            OrderStatus orderStatus,
            PaymentStatus paymentStatus,
            PaymentMethod paymentMethod,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return executeReadOnly(() -> orderDAO.countSearchAndFilterAdvanced(
                keyword,
                orderStatus,
                paymentStatus,
                paymentMethod,
                startDate,
                endDate));
    }

    /* ================= ORDER NUMBER ================= */

    public String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    /* ================= DASHBOARD STATISTICS ================= */

    /**
     * Doanh thu hôm nay
     */
    public BigDecimal getRevenueToday() {
        return executeReadOnly(() -> orderDAO.getRevenueToday());
    }

    /**
     * Số hóa đơn hôm nay
     */
    public long countOrdersToday() {
        return executeReadOnly(() -> orderDAO.countOrdersToday());
    }

    /**
     * Doanh thu theo tháng trong năm
     */
    public List<MonthlyRevenueDTO> getRevenueByMonth(int year) {
        return executeReadOnly(() -> orderDAO.getRevenueByMonth(year));
    }

    /**
     * Đếm số đơn hàng theo trạng thái
     */
    public long countOrdersByStatus(OrderStatus status) {
        return executeReadOnly(() -> orderDAO.countByStatus(status));
    }

    /**
     * Tổng doanh thu theo trạng thái đơn hàng
     * (thường dùng cho DELIVERED)
     */
    public BigDecimal sumRevenueByStatus(OrderStatus status) {
        return executeReadOnly(() -> orderDAO.sumTotalAmountByStatus(status));
    }

}