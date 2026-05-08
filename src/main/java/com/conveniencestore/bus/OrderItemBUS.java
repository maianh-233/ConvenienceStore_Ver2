package com.conveniencestore.bus;

import java.math.BigDecimal;
import java.util.List;

import org.hibernate.Session;

import com.conveniencestore.DTO.OrderItemRequestDTO;
import com.conveniencestore.DTO.OrderItemResponseDTO;
import com.conveniencestore.DTO.TopProductDTO;
import com.conveniencestore.dao.OrderDAO;
import com.conveniencestore.dao.OrderItemDAO;
import com.conveniencestore.dao.ProductDAO;
import com.conveniencestore.entity.Order;
import com.conveniencestore.entity.OrderItem;
import com.conveniencestore.entity.Product;
import com.conveniencestore.mapper.OrderItemMapper;

public class OrderItemBUS extends BaseBUS {

    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    @Override
    protected void injectSession(Session session) {
            orderDAO.setSession(session);
            orderItemDAO.setSession(session);
            productDAO.setSession(session);
    }

    /* ================= ADD ================= */

    public OrderItemResponseDTO addItem(OrderItemRequestDTO dto) {
        return execute(() -> {

            ensureTrue(dto != null, "Dữ liệu OrderItem không hợp lệ");
            ensureTrue(dto.getOrderId() != null, "Thiếu orderId");
            ensureTrue(dto.getProductId() != null, "Thiếu productId");
            ensureTrue(dto.getQuantity() > 0, "Số lượng phải lớn hơn 0");

            Order order = orderDAO.findById(dto.getOrderId());
            ensureTrue(order != null, "Không tìm thấy đơn hàng");

            Product product = productDAO.findEntityById(dto.getProductId());
            ensureTrue(product != null, "Không tìm thấy sản phẩm");

            OrderItem orderItem = OrderItemMapper.toEntity(dto);
            orderItem.setOrder(order);
            orderItem.setProduct(product);

            // Tự động set giá nếu frontend không gửi
            if (orderItem.getUnitPrice() == null) {
                orderItem.setUnitPrice(product.getPrice());
            }

            if (orderItem.getTotalPrice() == null) {
                orderItem.setTotalPrice(
                        orderItem.getUnitPrice()
                                .multiply(BigDecimal.valueOf(orderItem.getQuantity()))
                );
            }

            orderItemDAO.insert(orderItem);

            return OrderItemMapper.toResponseDTO(orderItem);

        }, "Thêm OrderItem thất bại");
    }

    /* ================= UPDATE ================= */

    public OrderItemResponseDTO updateItem(Long id, OrderItemRequestDTO dto) {
        return execute(() -> {

            OrderItem orderItem = orderItemDAO.findById(id);
            ensureTrue(orderItem != null, "Không tìm thấy OrderItem");

            OrderItemMapper.updateEntityFromDTO(dto, orderItem);

            if (orderItem.getUnitPrice() != null && orderItem.getQuantity() > 0) {
                orderItem.setTotalPrice(
                        orderItem.getUnitPrice()
                                .multiply(BigDecimal.valueOf(orderItem.getQuantity()))
                );
            }

            orderItemDAO.update(orderItem);

            return OrderItemMapper.toResponseDTO(orderItem);

        }, "Cập nhật OrderItem thất bại");
    }

    /* ================= DELETE ================= */

    public void deleteItem(Long id) {
        executeVoid(() -> {
            orderItemDAO.delete(id);
        }, "Xoá OrderItem thất bại");
    }

    public void deleteByOrderId(Long orderId) {
        executeVoid(() -> {
            orderItemDAO.deleteByOrderId(orderId);
        }, "Xoá danh sách OrderItem theo đơn hàng thất bại");
    }

    /* ================= FIND ================= */

    public OrderItemResponseDTO getById(Long id) {
        return executeReadOnly(() -> {

            OrderItem item = orderItemDAO.findById(id);
            ensureTrue(item != null, "Không tìm thấy OrderItem");

            return OrderItemMapper.toResponseDTO(item);
        });
    }

    public List<OrderItemResponseDTO> getByOrderId(Long orderId) {
        return executeReadOnly(() ->
                OrderItemMapper.toResponseDTOList(
                        orderItemDAO.findByOrderId(orderId)
                )
        );
    }

    public List<OrderItemResponseDTO> getByProductId(Long productId) {
        return executeReadOnly(() ->
                OrderItemMapper.toResponseDTOList(
                        orderItemDAO.findByProductId(productId)
                )
        );
    }


    public List<OrderItemResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
                OrderItemMapper.toResponseDTOList(
                        orderItemDAO.findAll(page, size)
                )
        );
    }

    /* ================= STATISTICS ================= */

    public long countByOrder(Long orderId) {
        return executeReadOnly(() ->
                orderItemDAO.countByOrderId(orderId)
        );
    }

    public long countByProduct(Long productId) {
        return executeReadOnly(() ->
                orderItemDAO.countByProductId(productId)
        );
    }

    public long sumQuantityByOrder(Long orderId) {
        return executeReadOnly(() ->
                orderItemDAO.sumQuantityByOrder(orderId)
        );
    }

    public BigDecimal sumTotalPriceByOrder(Long orderId) {
        return executeReadOnly(() ->
                orderItemDAO.sumTotalPriceByOrder(orderId)
        );
    }

    public long sumQuantitySoldByProduct(Long productId) {
        return executeReadOnly(() ->
                orderItemDAO.sumQuantitySoldByProduct(productId)
        );
    }

    public BigDecimal sumRevenueByProduct(Long productId) {
        return executeReadOnly(() ->
                orderItemDAO.sumRevenueByProduct(productId)
        );
    }

    public List<TopProductDTO> getTopSellingProducts(int limit) {
        return executeReadOnly(() ->
            orderItemDAO.getTopSellingProducts(limit)
        );
    }


}