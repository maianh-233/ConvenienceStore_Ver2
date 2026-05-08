package com.conveniencestore.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.query.Query;

import com.conveniencestore.DTO.MonthlyRevenueDTO;
import com.conveniencestore.constant.OrderStatus;
import com.conveniencestore.constant.PaymentMethod;
import com.conveniencestore.constant.PaymentStatus;
import com.conveniencestore.entity.Order;

/**
 * OrderDAO
 * -------------------------------------------------
 * Thực hiện các thao tác CRUD, tìm kiếm, thống kê
 * liên quan đến Order
 */
public class OrderDAO extends BaseDAO {

	/*
	 * =====================================================
	 * INSERT
	 * =====================================================
	 */

	/**
	 * Thêm mới đơn hàng
	 */
	public void insert(Order order) {
		getCurrentSession().persist(order);
	}

	/*
	 * =====================================================
	 * UPDATE
	 * =====================================================
	 */

	/**
	 * Cập nhật thông tin đơn hàng
	 */
	public void update(Order order) {
		getCurrentSession().merge(order);
	}

	/*
	 * =====================================================
	 * SOFT DELETE / RESTORE
	 * =====================================================
	 */

	/**
	 * Xóa mềm đơn hàng (ẩn khỏi hệ thống)
	 */
	public void softDelete(Long id) {
		Order order = getCurrentSession().get(Order.class, id);
		if (order != null) {
			order.setIsDeleted(1);
		}
	}

	/**
	 * Khôi phục đơn hàng đã bị xóa mềm
	 */
	public void restore(Long id) {
		Order order = getCurrentSession().get(Order.class, id);
		if (order != null) {
			order.setIsDeleted(0);
		}
	}

	/*
	 * =====================================================
	 * UPDATE STATUS
	 * =====================================================
	 */

	/**
	 * Cập nhật trạng thái đơn hàng
	 */
	public void updateStatus(Long id, OrderStatus status) {
		Order order = getCurrentSession().get(Order.class, id);
		if (order != null) {
			order.setStatus(status);
		}
	}

	/*
	 * =====================================================
	 * FIND BY ID
	 * =====================================================
	 */

	/**
	 * Lấy chi tiết đơn hàng theo ID
	 * (fetch customer, staff, promotion)
	 */
	public Order findById(Long id) {
		return getCurrentSession().createQuery("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    LEFT JOIN FETCH o.promotion
				    WHERE o.id = :id
				""", Order.class)
				.setParameter("id", id)
				.uniqueResult();
	}

	/**
	 * Lấy đơn hàng theo mã đơn (orderNumber)
	 */
	public Order findByOrderNumber(String orderNumber) {
		return getCurrentSession().createQuery("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    LEFT JOIN FETCH o.promotion
				    WHERE o.orderNumber = :orderNumber
				""", Order.class)
				.setParameter("orderNumber", orderNumber)
				.uniqueResult();
	}

	/*
	 * =====================================================
	 * FIND LIST (PAGINATION)
	 * =====================================================
	 */

	/**
	 * Lấy danh sách đơn hàng (phân trang)
	 */
	public List<Order> findAll(int page, int size) {
		return getCurrentSession().createQuery("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    LEFT JOIN FETCH o.promotion
				    ORDER BY o.createdAt DESC
				""", Order.class)
				.setFirstResult((page - 1) * size)
				.setMaxResults(size)
				.getResultList();
	}

	/**
	 * Lấy đơn hàng theo khách hàng
	 */
	public List<Order> findByCustomerId(Long customerId, int page, int size) {
		return getCurrentSession().createQuery("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    LEFT JOIN FETCH o.promotion
				    WHERE o.customer.id = :customerId
				      AND o.isDeleted = 0
				    ORDER BY o.createdAt DESC
				""", Order.class)
				.setParameter("customerId", customerId)
				.setFirstResult((page - 1) * size)
				.setMaxResults(size)
				.getResultList();
	}

	/**
	 * Lấy đơn hàng theo nhân viên
	 */
	public List<Order> findByStaffId(Long staffId, int page, int size) {
		return getCurrentSession().createQuery("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    LEFT JOIN FETCH o.promotion
				    WHERE o.staff.id = :staffId
				    ORDER BY o.createdAt DESC
				""", Order.class)
				.setParameter("staffId", staffId)
				.setFirstResult((page - 1) * size)
				.setMaxResults(size)
				.getResultList();
	}

	/**
	 * Lấy đơn hàng theo trạng thái
	 */
	public List<Order> findByStatus(OrderStatus status, int page, int size) {
		return getCurrentSession().createQuery("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    LEFT JOIN FETCH o.promotion
				    WHERE o.status = :status
				    ORDER BY o.createdAt DESC
				""", Order.class)
				.setParameter("status", status)
				.setFirstResult((page - 1) * size)
				.setMaxResults(size)
				.getResultList();
	}

	/**
	 * Lấy đơn hàng theo khoảng thời gian
	 */
	public List<Order> findByDateRange(
			LocalDateTime startDate,
			LocalDateTime endDate,
			int page,
			int size) {

		return getCurrentSession().createQuery("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    LEFT JOIN FETCH o.promotion
				    WHERE o.createdAt BETWEEN :startDate AND :endDate
				    ORDER BY o.createdAt DESC
				""", Order.class)
				.setParameter("startDate", startDate)
				.setParameter("endDate", endDate)
				.setFirstResult((page - 1) * size)
				.setMaxResults(size)
				.getResultList();
	}

	/*
	 * =====================================================
	 * SEARCH + FILTER (BASIC)
	 * =====================================================
	 */

	/**
	 * Tìm kiếm đơn hàng theo keyword + filter cơ bản
	 */
	public List<Order> searchAndFilter(
			String keyword,
			OrderStatus status,
			Long customerId,
			Long staffId,
			int page,
			int size) {

		StringBuilder hql = new StringBuilder("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    LEFT JOIN FETCH o.promotion
				    WHERE 1=1
				""");

		if (keyword != null && !keyword.isBlank()) {
			hql.append("""
					    AND (
					        LOWER(o.orderNumber) LIKE :kw
					        OR LOWER(o.note) LIKE :kw
					    )
					""");
		}
		if (status != null)
			hql.append(" AND o.status = :status ");
		if (customerId != null)
			hql.append(" AND o.customer.id = :customerId ");
		if (staffId != null)
			hql.append(" AND o.staff.id = :staffId ");

		hql.append(" ORDER BY o.createdAt DESC ");

		Query<Order> query = getCurrentSession().createQuery(hql.toString(), Order.class);

		if (keyword != null && !keyword.isBlank())
			query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
		if (status != null)
			query.setParameter("status", status);
		if (customerId != null)
			query.setParameter("customerId", customerId);
		if (staffId != null)
			query.setParameter("staffId", staffId);

		return query
				.setFirstResult((page - 1) * size)
				.setMaxResults(size)
				.getResultList();
	}

	public List<Order> searchAndFilterAdvanced(
			String keyword,
			OrderStatus orderStatus,
			PaymentStatus paymentStatus,
			PaymentMethod paymentMethod,
			LocalDateTime startDate,
			LocalDateTime endDate,
			int page,
			int size) {

		StringBuilder hql = new StringBuilder("""
				    SELECT o
				    FROM Order o
				    LEFT JOIN FETCH o.customer
				    LEFT JOIN FETCH o.staff
				    WHERE 1=1
				""");

		if (keyword != null && !keyword.isBlank())
			hql.append(" AND LOWER(o.orderNumber) LIKE :kw");
		if (orderStatus != null)
			hql.append(" AND o.status = :orderStatus");
		if (paymentStatus != null)
			hql.append(" AND o.paymentStatus = :paymentStatus");
		if (paymentMethod != null)
			hql.append(" AND o.paymentMethod = :paymentMethod");
		if (startDate != null)
			hql.append(" AND o.createdAt >= :startDate");
		if (endDate != null)
			hql.append(" AND o.createdAt <= :endDate");

		hql.append(" ORDER BY o.createdAt DESC");

		Query<Order> query = getCurrentSession().createQuery(hql.toString(), Order.class);

		if (keyword != null && !keyword.isBlank())
			query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
		if (orderStatus != null)
			query.setParameter("orderStatus", orderStatus);
		if (paymentStatus != null)
			query.setParameter("paymentStatus", paymentStatus);
		if (paymentMethod != null)
			query.setParameter("paymentMethod", paymentMethod);
		if (startDate != null)
			query.setParameter("startDate", startDate);
		if (endDate != null)
			query.setParameter("endDate", endDate);

		return query
				.setFirstResult((page - 1) * size)
				.setMaxResults(size)
				.getResultList();
	}

	/*
	 * =====================================================
	 * COUNT
	 * =====================================================
	 */

	/**
	 * Đếm số đơn hàng theo trạng thái
	 */
	public long countByStatus(OrderStatus status) {
		return getCurrentSession().createQuery("""
				    SELECT COUNT(o)
				    FROM Order o
				    WHERE o.status = :status
				""", Long.class)
				.setParameter("status", status)
				.uniqueResult();
	}

	public long countSearchAndFilter(
			String keyword,
			OrderStatus status,
			Long customerId,
			Long staffId) {

		StringBuilder hql = new StringBuilder("""
				    SELECT COUNT(o)
				    FROM Order o
				    WHERE 1=1
				""");

		if (keyword != null && !keyword.isBlank())
			hql.append(" AND (LOWER(o.orderNumber) LIKE :kw OR LOWER(o.note) LIKE :kw)");
		if (status != null)
			hql.append(" AND o.status = :status");
		if (customerId != null)
			hql.append(" AND o.customer.id = :customerId");
		if (staffId != null)
			hql.append(" AND o.staff.id = :staffId");

		Query<Long> query = getCurrentSession().createQuery(hql.toString(), Long.class);

		if (keyword != null && !keyword.isBlank())
			query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
		if (status != null)
			query.setParameter("status", status);
		if (customerId != null)
			query.setParameter("customerId", customerId);
		if (staffId != null)
			query.setParameter("staffId", staffId);

		return query.uniqueResult();
	}

	public long countSearchAndFilterAdvanced(
			String keyword,
			OrderStatus orderStatus,
			PaymentStatus paymentStatus,
			PaymentMethod paymentMethod,
			LocalDateTime startDate,
			LocalDateTime endDate) {

		StringBuilder hql = new StringBuilder("""
				    SELECT COUNT(o)
				    FROM Order o
				    WHERE 1=1
				""");

		if (keyword != null && !keyword.isBlank())
			hql.append(" AND LOWER(o.orderNumber) LIKE :kw");
		if (orderStatus != null)
			hql.append(" AND o.status = :orderStatus");
		if (paymentStatus != null)
			hql.append(" AND o.paymentStatus = :paymentStatus");
		if (paymentMethod != null)
			hql.append(" AND o.paymentMethod = :paymentMethod");
		if (startDate != null)
			hql.append(" AND o.createdAt >= :startDate");
		if (endDate != null)
			hql.append(" AND o.createdAt <= :endDate");

		Query<Long> query = getCurrentSession().createQuery(hql.toString(), Long.class);

		if (keyword != null && !keyword.isBlank())
			query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
		if (orderStatus != null)
			query.setParameter("orderStatus", orderStatus);
		if (paymentStatus != null)
			query.setParameter("paymentStatus", paymentStatus);
		if (paymentMethod != null)
			query.setParameter("paymentMethod", paymentMethod);
		if (startDate != null)
			query.setParameter("startDate", startDate);
		if (endDate != null)
			query.setParameter("endDate", endDate);

		return query.uniqueResult();
	}

	/**
	 * Tính tổng doanh thu theo trạng thái đơn hàng
	 */
	public BigDecimal sumTotalAmountByStatus(OrderStatus status) {
		BigDecimal total = getCurrentSession().createQuery("""
				    SELECT COALESCE(SUM(o.totalAmount), 0)
				    FROM Order o
				    WHERE o.status = :status
				""", BigDecimal.class)
				.setParameter("status", status)
				.uniqueResult();

		return total != null ? total : BigDecimal.ZERO;
	}

	/**
	 * Tính doanh thu ngày hôm nay
	 */
	public BigDecimal getRevenueToday() {
		return getCurrentSession().createQuery("""
					SELECT COALESCE(SUM(o.totalAmount), 0)
					FROM Order o
					WHERE o.status = :status
					AND o.isDeleted = 0
					AND DATE(o.createdAt) = CURRENT_DATE
				""", BigDecimal.class)
				.setParameter("status", OrderStatus.DELIVERED)
				.uniqueResult();
	}

	/**
	 * Đếm số hóa đơn hôm nay
	 */
	public long countOrdersToday() {
		return getCurrentSession().createQuery("""
					SELECT COUNT(o)
					FROM Order o
					WHERE o.status = :status
					AND o.isDeleted = 0
					AND DATE(o.createdAt) = CURRENT_DATE
				""", Long.class)
				.setParameter("status", OrderStatus.DELIVERED)
				.uniqueResult();
	}

	/**
	 * Doanh thu theo tháng trong 1 năm
	 */
	public List<MonthlyRevenueDTO> getRevenueByMonth(int year) {
		return getCurrentSession().createQuery("""
				    SELECT new com.conveniencestore.DTO.MonthlyRevenueDTO(
				        YEAR(o.createdAt),
				        MONTH(o.createdAt),
				        SUM(o.totalAmount)
				    )
				    FROM Order o
				    WHERE o.status = :status
				      AND o.isDeleted = 0
				      AND YEAR(o.createdAt) = :year
				    GROUP BY YEAR(o.createdAt), MONTH(o.createdAt)
				    ORDER BY MONTH(o.createdAt)
				""", MonthlyRevenueDTO.class)
				.setParameter("status", OrderStatus.DELIVERED)
				.setParameter("year", year)
				.getResultList();
	}

}