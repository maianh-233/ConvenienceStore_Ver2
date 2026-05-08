package com.conveniencestore.dao;

import java.math.BigDecimal;
import java.util.List;

import com.conveniencestore.DTO.TopProductDTO;
import com.conveniencestore.constant.OrderStatus;
import com.conveniencestore.entity.OrderItem;

/**
 * OrderItemDAO
 * -------------------------------------------------
 * DAO thao tác với OrderItem:
 * - Thêm / sửa / xoá
 * - Lấy danh sách theo Order / Product
 * - Thống kê số lượng & doanh thu
 */
public class OrderItemDAO extends BaseDAO {

    /* =====================================================
     * INSERT
     * ===================================================== */

    /**
     * Thêm 1 OrderItem
     */
    public void insert(OrderItem orderItem) {
        getCurrentSession().persist(orderItem);
    }

    /**
     * Thêm nhiều OrderItem (batch insert)
     * Dùng khi tạo đơn hàng
     */
    public void insertAll(List<OrderItem> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) return;

        int batchSize = 50;

        for (int i = 0; i < orderItems.size(); i++) {
            getCurrentSession().persist(orderItems.get(i));

            // Flush theo batch để tránh tràn bộ nhớ
            if (i > 0 && i % batchSize == 0) {
                getCurrentSession().flush();
                getCurrentSession().clear();
            }
        }
    }

    /* =====================================================
     * UPDATE
     * ===================================================== */

    /**
     * Cập nhật OrderItem
     */
    public void update(OrderItem orderItem) {
        getCurrentSession().merge(orderItem);
    }

    /* =====================================================
     * DELETE
     * ===================================================== */

    /**
     * Xoá OrderItem theo ID
     */
    public void delete(Long id) {
        OrderItem orderItem = getCurrentSession().get(OrderItem.class, id);
        if (orderItem != null) {
            getCurrentSession().remove(orderItem);
        }
    }

    /**
     * Xoá toàn bộ OrderItem theo Order ID
     * Dùng khi huỷ / xoá đơn hàng
     */
    public void deleteByOrderId(Long orderId) {
        getCurrentSession()
            .createMutationQuery("""
                DELETE FROM OrderItem oi
                WHERE oi.order.id = :orderId
            """)
            .setParameter("orderId", orderId)
            .executeUpdate();
    }

    /* =====================================================
     * FIND
     * ===================================================== */

    /**
     * Lấy OrderItem theo ID
     * Fetch Order + Product
     */
    public OrderItem findById(Long id) {
        return getCurrentSession().createQuery("""
            SELECT oi
            FROM OrderItem oi
            JOIN FETCH oi.order
            JOIN FETCH oi.product
            WHERE oi.id = :id
        """, OrderItem.class)
        .setParameter("id", id)
        .uniqueResult();
    }

    /**
     * Lấy danh sách OrderItem theo Order ID
     */
    public List<OrderItem> findByOrderId(Long orderId) {
        return getCurrentSession().createQuery("""
            SELECT oi
            FROM OrderItem oi
            JOIN FETCH oi.product
            WHERE oi.order.id = :orderId
            ORDER BY oi.createdAt ASC
        """, OrderItem.class)
        .setParameter("orderId", orderId)
        .getResultList();
    }

    /**
     * Lấy danh sách OrderItem theo Product ID
     */
    public List<OrderItem> findByProductId(Long productId) {
        return getCurrentSession().createQuery("""
            SELECT oi
            FROM OrderItem oi
            JOIN FETCH oi.order
            WHERE oi.product.id = :productId
            ORDER BY oi.createdAt DESC
        """, OrderItem.class)
        .setParameter("productId", productId)
        .getResultList();
    }

    /**
     * Lấy tất cả OrderItem (phân trang)
     */
    public List<OrderItem> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT oi
            FROM OrderItem oi
            JOIN FETCH oi.order
            JOIN FETCH oi.product
            ORDER BY oi.createdAt DESC
        """, OrderItem.class)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* =====================================================
     * COUNT
     * ===================================================== */

    /**
     * Đếm số OrderItem theo Order ID
     */
    public long countByOrderId(Long orderId) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(oi)
            FROM OrderItem oi
            WHERE oi.order.id = :orderId
        """, Long.class)
        .setParameter("orderId", orderId)
        .uniqueResult();
    }

    /**
     * Đếm số OrderItem theo Product ID
     */
    public long countByProductId(Long productId) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(oi)
            FROM OrderItem oi
            WHERE oi.product.id = :productId
        """, Long.class)
        .setParameter("productId", productId)
        .uniqueResult();
    }

    /* =====================================================
     * STATISTIC / SUM
     * ===================================================== */

    /**
     * Tổng số lượng sản phẩm trong 1 đơn hàng
     */
    public long sumQuantityByOrder(Long orderId) {
        Long result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(oi.quantity), 0)
            FROM OrderItem oi
            WHERE oi.order.id = :orderId
        """, Long.class)
        .setParameter("orderId", orderId)
        .uniqueResult();

        return result != null ? result : 0;
    }

    /**
     * Tổng tiền của 1 đơn hàng
     */
    public BigDecimal sumTotalPriceByOrder(Long orderId) {
        BigDecimal result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(oi.totalPrice), 0)
            FROM OrderItem oi
            WHERE oi.order.id = :orderId
        """, BigDecimal.class)
        .setParameter("orderId", orderId)
        .uniqueResult();

        return result != null ? result : BigDecimal.ZERO;
    }

    /**
     * Tổng số lượng đã bán của 1 sản phẩm
     */
    public long sumQuantitySoldByProduct(Long productId) {
        Long result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(oi.quantity), 0)
            FROM OrderItem oi
            WHERE oi.product.id = :productId
        """, Long.class)
        .setParameter("productId", productId)
        .uniqueResult();

        return result != null ? result : 0;
    }

    /**
     * Tổng doanh thu của 1 sản phẩm
     */
    public BigDecimal sumRevenueByProduct(Long productId) {
        BigDecimal result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(oi.totalPrice), 0)
            FROM OrderItem oi
            WHERE oi.product.id = :productId
        """, BigDecimal.class)
        .setParameter("productId", productId)
        .uniqueResult();

        return result != null ? result : BigDecimal.ZERO;
    }
    /**
     * Top sản phẩm bán chạy nhất
     */
    public List<TopProductDTO> getTopSellingProducts(int limit) {
        return getCurrentSession().createQuery("""
            SELECT new com.conveniencestore.DTO.TopProductDTO(
                p.id,
                p.productName,
                SUM(oi.quantity),
                SUM(oi.totalPrice)
            )
            FROM OrderItem oi
            JOIN oi.order o
            JOIN oi.product p
            WHERE o.status = :status
            AND o.isDeleted = 0
            GROUP BY p.id, p.productName
            ORDER BY SUM(oi.quantity) DESC
        """, TopProductDTO.class)
        .setParameter("status", OrderStatus.DELIVERED)
        .setMaxResults(limit)
        .getResultList();
    }
}