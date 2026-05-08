package com.conveniencestore.dao;

import java.math.BigDecimal;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.query.Query;
import com.conveniencestore.constant.CustomerTier;
import com.conveniencestore.entity.Customer;

/**
 * CustomerDAO
 * - Thao tác dữ liệu cho bảng Customer
 * - KHÔNG quản lý Transaction
 * - Sử dụng getCurrentSession() từ BaseDAO
 */
public class CustomerDAO extends BaseDAO {

    /* ================= FIND ALL (NOT DELETED) ================= */
    /**
     * Lấy danh sách toàn bộ khách hàng chưa bị xóa
     * Sắp xếp theo ngày tạo mới nhất
     */
    public List<Customer> findAll() {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT c
                    FROM Customer c
                    WHERE c.isDeleted = 0
                    ORDER BY c.createdAt DESC
                """, Customer.class).getResultList();
    }

    /* ================= INSERT ================= */
    /**
     * Thêm mới khách hàng
     */
    public void insert(Customer customer) {
        getCurrentSession().persist(customer);
    }

    /* ================= UPDATE ================= */
    /**
     * Cập nhật thông tin khách hàng
     */
    public Customer update(Customer customer) {
        return (Customer) getCurrentSession().merge(customer);
    }

    /* ================= SOFT DELETE ================= */
    /**
     * Xóa mềm khách hàng (isDeleted = 1)
     */
    public boolean softDelete(Long id) {
        Session session = getCurrentSession();

        Customer customer = session.get(Customer.class, id);
        if (customer == null)
            return false;

        customer.setIsDeleted(1);
        session.merge(customer);
        return true;
    }

    /* ================= RESTORE ================= */
    /**
     * Khôi phục khách hàng đã bị xóa mềm (isDeleted = 0)
     */
    public boolean restore(Long id) {
        Session session = getCurrentSession();

        Customer customer = session.get(Customer.class, id);
        if (customer == null)
            return false;

        customer.setIsDeleted(0);
        session.merge(customer);
        return true;
    }

    /* ================= FIND BY ID ================= */
    /**
     * Tìm khách hàng theo ID (chỉ lấy khách chưa bị xóa)
     */
    public Customer findById(Long id) {
        return getCurrentSession().createQuery("""
                    SELECT c
                    FROM Customer c
                    WHERE c.id = :id
                      AND c.isDeleted = 0
                """, Customer.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    /* ================= FIND BY EMAIL ================= */
    /**
     * Tìm khách hàng theo email
     * Dùng để kiểm tra trùng email
     */
    public Customer findByEmail(String email) {
        return getCurrentSession().createQuery("""
                    SELECT c
                    FROM Customer c
                    WHERE c.email = :email
                """, Customer.class)
                .setParameter("email", email)
                .uniqueResult();
    }

    /* ================= FIND BY EMAIL EXCEPT ID ================= */
    /**
     * Kiểm tra email đã tồn tại hay chưa
     * Loại trừ customer hiện tại (dùng cho UPDATE)
     */
    public Customer findByEmailExceptId(String email, Long id) {
        return getCurrentSession().createQuery("""
                    SELECT c
                    FROM Customer c
                    WHERE c.email = :email
                    AND c.id <> :id
                """, Customer.class)
                .setParameter("email", email)
                .setParameter("id", id)
                .uniqueResult();
    }

    /* ================= FIND BY PHONE ================= */
    /**
     * Tìm khách hàng theo số điện thoại
     * Dùng để kiểm tra trùng phone
     */
    public Customer findByPhone(String phone) {
        return getCurrentSession().createQuery("""
                    SELECT c
                    FROM Customer c
                    WHERE c.phone = :phone
                """, Customer.class)
                .setParameter("phone", phone)
                .uniqueResult();
    }

    /* ================= FIND BY PHONE EXCEPT ID ================= */
    /**
     * Kiểm tra phone đã tồn tại hay chưa
     * Loại trừ customer hiện tại (dùng cho UPDATE)
     */
    public Customer findByPhoneExceptId(String phone, Long id) {
        return getCurrentSession().createQuery("""
                    SELECT c
                    FROM Customer c
                    WHERE c.phone = :phone
                    AND c.id <> :id
                """, Customer.class)
                .setParameter("phone", phone)
                .setParameter("id", id)
                .uniqueResult();
    }

    /* ================= PAGINATION ================= */
    /**
     * Lấy danh sách khách hàng chưa bị xóa theo phân trang
     *
     * @param page trang hiện tại (bắt đầu từ 1)
     * @param size số bản ghi mỗi trang
     */
    public List<Customer> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
                    SELECT c
                    FROM Customer c
                    WHERE c.isDeleted = 0
                    ORDER BY c.createdAt DESC
                """, Customer.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= SEARCH + FILTER ================= */
    /**
     * Tìm kiếm khách hàng theo:
     * - Từ khóa (tên, email, phone)
     * - Hạng khách hàng (tier)
     * Có phân trang
     */
    public List<Customer> searchAndFilter(
            String keyword,
            CustomerTier tier,
            int page,
            int size) {
        StringBuilder hql = new StringBuilder("""
                    SELECT c
                    FROM Customer c
                    WHERE c.isDeleted = 0
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                        AND (
                            LOWER(c.fullName) LIKE :kw
                            OR LOWER(c.email) LIKE :kw
                            OR c.phone LIKE :kw
                        )
                    """);
        }

        if (tier != null) {
            hql.append(" AND c.tier = :tier ");
        }

        hql.append(" ORDER BY c.createdAt DESC ");

        Query<Customer> query = getCurrentSession().createQuery(hql.toString(), Customer.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }
        if (tier != null) {
            query.setParameter("tier", tier);
        }

        return query
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= COUNT ================= */
    /**
     * Đếm số lượng khách hàng thỏa điều kiện tìm kiếm
     * Dùng cho phân trang
     */
    public long countSearchAndFilter(String keyword, CustomerTier tier) {
        StringBuilder hql = new StringBuilder("""
                    SELECT COUNT(c)
                    FROM Customer c
                    WHERE c.isDeleted = 0
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                        AND (
                            LOWER(c.fullName) LIKE :kw
                            OR LOWER(c.email) LIKE :kw
                            OR c.phone LIKE :kw
                        )
                    """);
        }

        if (tier != null) {
            hql.append(" AND c.tier = :tier ");
        }

        Query<Long> query = getCurrentSession().createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }
        if (tier != null) {
            query.setParameter("tier", tier);
        }

        return query.uniqueResult();
    }

    /* ================= INCLUDING DELETED ================= */
    /**
     * Lấy danh sách khách hàng bao gồm cả đã xóa
     * Dùng cho màn hình quản trị
     */
    public List<Customer> findAllIncludingDeleted(int page, int size) {
        return getCurrentSession().createQuery("""
                    SELECT c
                    FROM Customer c
                    ORDER BY c.createdAt DESC
                """, Customer.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= COUNT CUSTOMER BY TIER ================= */
    /**
     * Thống kê số lượng khách hàng theo từng hạng
     *
     * @return Object[]:
     *         [0] Tổng số khách
     *         [1] VIP
     *         [2] REGULAR
     *         [3] PREMIUM
     */
    public Object[] countCustomerByTier() {
        return (Object[]) getCurrentSession().createQuery("""
                    SELECT
                        COUNT(c),
                        COUNT(CASE WHEN c.tier = com.conveniencestore.constant.CustomerTier.VIP THEN 1 END),
                        COUNT(CASE WHEN c.tier = com.conveniencestore.constant.CustomerTier.REGULAR THEN 1 END),
                        COUNT(CASE WHEN c.tier = com.conveniencestore.constant.CustomerTier.PREMIUM THEN 1 END)
                    FROM Customer c
                    WHERE c.isDeleted = 0
                """).uniqueResult();
    }

    /**
     * Tích điểm và tự động nâng hạng cho khách hàng
     *
     * @param customerId  ID khách hàng
     * @param finalAmount Tổng tiền đơn hàng (sau khuyến mãi)
     * @return true nếu có cập nhật, false nếu không đủ điều kiện tích điểm
     */
    public boolean accumulatePointsAndUpgradeTier(
            Long customerId,
            BigDecimal finalAmount) {

        if (customerId == null || finalAmount == null) {
            return false;
        }

        // Không đủ điều kiện tích điểm
        if (finalAmount.compareTo(BigDecimal.valueOf(100_000)) < 0) {
            return false;
        }

        int earnedPoints = finalAmount
                .divide(BigDecimal.valueOf(10_000), java.math.RoundingMode.DOWN)
                .intValue();

        Session session = getCurrentSession();

        int updated = session
                .createQuery(
                        """
                                    UPDATE Customer c
                                    SET
                                        c.points = c.points + :earnedPoints,
                                        c.tier =
                                            CASE
                                                WHEN (c.points + :earnedPoints) >= 5000 THEN com.conveniencestore.constant.CustomerTier.PREMIUM
                                                WHEN (c.points + :earnedPoints) >= 1000 THEN com.conveniencestore.constant.CustomerTier.VIP
                                                ELSE com.conveniencestore.constant.CustomerTier.REGULAR
                                            END
                                    WHERE c.id = :customerId
                                      AND c.isDeleted = 0
                                """)
                .setParameter("earnedPoints", earnedPoints)
                .setParameter("customerId", customerId)
                .executeUpdate();

        return updated > 0;
    }
}
