package com.conveniencestore.dao;

import java.math.BigDecimal;
import java.util.List;

import org.hibernate.query.Query;

import com.conveniencestore.constant.PaymentMethod;
import com.conveniencestore.constant.PaymentStatus;
import com.conveniencestore.entity.Payment;

/**
 * PaymentDAO
 * -------------------------------------------------
 * DAO thao tác với Payment:
 * - Thêm / cập nhật thanh toán
 * - Truy vấn theo trạng thái, phương thức
 * - Tìm kiếm & thống kê doanh thu
 */
public class PaymentDAO extends BaseDAO {

    /* =====================================================
     * INSERT
     * ===================================================== */

    /**
     * Thêm mới Payment
     * (thường gọi khi tạo đơn hàng)
     */
    public void insert(Payment payment) {
        getCurrentSession().persist(payment);
    }

    /* =====================================================
     * UPDATE
     * ===================================================== */

    /**
     * Cập nhật thông tin Payment
     */
    public void update(Payment payment) {
        getCurrentSession().merge(payment);
    }

    /**
     * Cập nhật trạng thái thanh toán
     * (PENDING → PAID / FAILED / REFUNDED)
     */
    public void updateStatus(Long id, PaymentStatus status) {
        Payment payment = getCurrentSession().get(Payment.class, id);
        if (payment != null) {
            payment.setStatus(status);
        }
    }

    /* =====================================================
     * FIND
     * ===================================================== */

    /**
     * Lấy Payment theo ID
     * Fetch Order đi kèm
     */
    public Payment findById(Long id) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Payment p
            JOIN FETCH p.order
            WHERE p.id = :id
        """, Payment.class)
        .setParameter("id", id)
        .uniqueResult();
    }

    /**
     * Lấy Payment theo Order ID
     * (1 đơn hàng chỉ có 1 payment)
     */
    public Payment findByOrderId(Long orderId) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Payment p
            JOIN FETCH p.order
            WHERE p.order.id = :orderId
        """, Payment.class)
        .setParameter("orderId", orderId)
        .uniqueResult();
    }

    /**
     * Lấy Payment theo mã giao dịch
     * (transactionRef – dùng cho VNPay, Momo, ...)
     */
    public Payment findByTransactionRef(String transactionRef) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Payment p
            JOIN FETCH p.order
            WHERE p.transactionRef = :transactionRef
        """, Payment.class)
        .setParameter("transactionRef", transactionRef)
        .uniqueResult();
    }

    /**
     * Lấy tất cả Payment (phân trang)
     */
    public List<Payment> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Payment p
            JOIN FETCH p.order
            ORDER BY p.createdAt DESC
        """, Payment.class)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* =====================================================
     * FILTER
     * ===================================================== */

    /**
     * Lấy danh sách Payment theo trạng thái
     */
    public List<Payment> findByStatus(PaymentStatus status, int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Payment p
            JOIN FETCH p.order
            WHERE p.status = :status
            ORDER BY p.createdAt DESC
        """, Payment.class)
        .setParameter("status", status)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /**
     * Lấy danh sách Payment theo phương thức thanh toán
     * (CASH / CARD / MOMO / VNPAY ...)
     */
    public List<Payment> findByMethod(PaymentMethod method, int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Payment p
            JOIN FETCH p.order
            WHERE p.method = :method
            ORDER BY p.createdAt DESC
        """, Payment.class)
        .setParameter("method", method)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* =====================================================
     * SEARCH + FILTER
     * ===================================================== */

    /**
     * Tìm kiếm Payment theo:
     * - Mã giao dịch
     * - Mã đơn hàng
     * - Trạng thái
     * - Phương thức thanh toán
     */
    public List<Payment> searchAndFilter(
            String keyword,
            PaymentStatus status,
            PaymentMethod method,
            int page,
            int size) {

        StringBuilder hql = new StringBuilder("""
            SELECT p
            FROM Payment p
            JOIN FETCH p.order
            WHERE 1=1
        """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                AND (
                    p.transactionRef LIKE :kw
                    OR LOWER(p.order.orderCode) LIKE :kw
                )
            """);
        }

        if (status != null)
            hql.append(" AND p.status = :status ");
        if (method != null)
            hql.append(" AND p.method = :method ");

        hql.append(" ORDER BY p.createdAt DESC ");

        Query<Payment> query = getCurrentSession().createQuery(hql.toString(), Payment.class);

        if (keyword != null && !keyword.isBlank())
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        if (status != null)
            query.setParameter("status", status);
        if (method != null)
            query.setParameter("method", method);

        return query
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Đếm số Payment theo điều kiện tìm kiếm
     */
    public long countSearchAndFilter(
            String keyword,
            PaymentStatus status,
            PaymentMethod method) {

        StringBuilder hql = new StringBuilder("""
            SELECT COUNT(p)
            FROM Payment p
            WHERE 1=1
        """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                AND (
                    p.transactionRef LIKE :kw
                    OR LOWER(p.order.orderCode) LIKE :kw
                )
            """);
        }

        if (status != null)
            hql.append(" AND p.status = :status ");
        if (method != null)
            hql.append(" AND p.method = :method ");

        Query<Long> query = getCurrentSession().createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank())
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        if (status != null)
            query.setParameter("status", status);
        if (method != null)
            query.setParameter("method", method);

        return query.uniqueResult();
    }

    /* =====================================================
     * STATISTIC
     * ===================================================== */

    /**
     * Đếm Payment theo trạng thái
     */
    public long countByStatus(PaymentStatus status) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(p)
            FROM Payment p
            WHERE p.status = :status
        """, Long.class)
        .setParameter("status", status)
        .uniqueResult();
    }

    /**
     * Tổng tiền thanh toán theo trạng thái
     * (VD: tổng tiền PAID)
     */
    public BigDecimal sumAmountByStatus(PaymentStatus status) {
        BigDecimal result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(p.amount), 0)
            FROM Payment p
            WHERE p.status = :status
        """, BigDecimal.class)
        .setParameter("status", status)
        .uniqueResult();

        return result != null ? result : BigDecimal.ZERO;
    }

    /**
     * Đếm Payment theo phương thức thanh toán
     */
    public long countByMethod(PaymentMethod method) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(p)
            FROM Payment p
            WHERE p.method = :method
        """, Long.class)
        .setParameter("method", method)
        .uniqueResult();
    }
}