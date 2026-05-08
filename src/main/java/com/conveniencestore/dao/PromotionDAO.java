package com.conveniencestore.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;
import com.conveniencestore.constant.CustomerTier;
import com.conveniencestore.constant.PromotionType;
import com.conveniencestore.entity.Promotion;
import com.conveniencestore.util.HibernateUtil;

/**
 * PromotionDAO
 * --------------------------------------------------
 * - Thực hiện CRUD + search + filter + thống kê cho Promotion
 * - Chỉ làm việc với Hibernate Session
 * - KHÔNG quản lý Transaction (Transaction nằm ở BaseBUS)
 */
public class PromotionDAO extends BaseDAO {

    /* ================= INSERT ================= */
    /**
     * Thêm mới chương trình khuyến mãi
     */
    public void insert(Promotion promotion) {
        Session session = getCurrentSession();
        session.persist(promotion);
    }

    /* ================= UPDATE ================= */
    /**
     * Cập nhật thông tin chương trình khuyến mãi
     */
    public Promotion update(Promotion promotion) {
        Session session = getCurrentSession();
        return (Promotion) session.merge(promotion);
    }

    /* ================= ACTIVATE / DEACTIVATE ================= */
    /**
     * Kích hoạt chương trình khuyến mãi
     */
    public boolean activate(Long id) {
        Session session = getCurrentSession();

        Promotion promotion = session.get(Promotion.class, id);
        if (promotion == null)
            return false;

        promotion.setIsActive(1);
        session.merge(promotion);
        return true;
    }

    /**
     * Ngừng kích hoạt chương trình khuyến mãi
     */
    public boolean deactivate(Long id) {
        Session session = getCurrentSession();

        Promotion promotion = session.get(Promotion.class, id);
        if (promotion == null)
            return false;

        promotion.setIsActive(0);
        session.merge(promotion);
        return true;
    }

    /* ================= FIND ================= */
    /**
     * Tìm khuyến mãi theo ID
     */
    public Promotion findById(Long id) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT p
                    FROM Promotion p
                    WHERE p.id = :id
                """, Promotion.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    /**
     * Tìm khuyến mãi theo mã code
     */
    public Promotion findByCode(String code) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT p
                    FROM Promotion p
                    WHERE p.code = :code
                """, Promotion.class)
                .setParameter("code", code)
                .uniqueResult();
    }

    /* ================= LIST ================= */
    /**
     * Lấy danh sách khuyến mãi đang được kích hoạt (isActive = 1)
     * Có phân trang
     */
    public List<Promotion> findAll(int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT p
                    FROM Promotion p
                    WHERE p.isActive = 1
                    ORDER BY p.createdAt DESC
                """, Promotion.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Lấy danh sách khuyến mãi đang hiệu lực tại thời điểm hiện tại
     */
    public List<Promotion> findActivePromotion(LocalDateTime now, int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT p
                    FROM Promotion p
                    WHERE p.isActive = 1
                      AND p.startAt <= :now
                      AND p.endAt >= :now
                    ORDER BY p.createdAt DESC
                """, Promotion.class)
                .setParameter("now", now)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Lấy danh sách khuyến mãi theo loại
     */
    public List<Promotion> findByType(PromotionType type, int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT p
                    FROM Promotion p
                    WHERE p.type = :type
                      AND p.isActive = 1
                    ORDER BY p.createdAt DESC
                """, Promotion.class)
                .setParameter("type", type)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Lấy danh sách khuyến mãi theo hạng khách hàng
     * (bao gồm cả khuyến mãi áp dụng cho tất cả)
     */
    public List<Promotion> findByCustomerTier(CustomerTier tier, int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT p
                    FROM Promotion p
                    WHERE (p.customerTier = :tier OR p.customerTier IS NULL)
                    ORDER BY p.createdAt DESC
                """, Promotion.class)
                .setParameter("tier", tier)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= SEARCH + FILTER ================= */
    /**
     * Tìm kiếm & lọc khuyến mãi theo:
     * - Từ khóa (code, name)
     * - Loại khuyến mãi
     * - Hạng khách hàng
     * Có phân trang
     */
    public List<Promotion> searchAndFilter(
            String keyword,
            PromotionType type,
            CustomerTier tier,
            int page,
            int size) {

        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
                    SELECT p
                    FROM Promotion p
                    WHERE 1 = 1
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                        AND (
                            LOWER(p.code) LIKE :kw
                            OR LOWER(p.name) LIKE :kw
                        )
                    """);
        }
        if (type != null) {
            hql.append(" AND p.type = :type ");
        }
        if (tier != null) {
            hql.append(" AND (p.customerTier = :tier OR p.customerTier IS NULL) ");
        }

        hql.append(" ORDER BY p.createdAt DESC ");

        Query<Promotion> query = session.createQuery(hql.toString(), Promotion.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }
        if (type != null) {
            query.setParameter("type", type);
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
     * Đếm số lượng khuyến mãi thỏa điều kiện tìm kiếm
     * Dùng cho phân trang
     */
    public long countSearchAndFilter(String keyword, PromotionType type, CustomerTier tier) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
                    SELECT COUNT(p)
                    FROM Promotion p
                    WHERE 1 = 1
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                        AND (
                            LOWER(p.code) LIKE :kw
                            OR LOWER(p.name) LIKE :kw
                        )
                    """);
        }
        if (type != null) {
            hql.append(" AND p.type = :type ");
        }
        if (tier != null) {
            hql.append(" AND (p.customerTier = :tier OR p.customerTier IS NULL) ");
        }

        Query<Long> query = session.createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }
        if (type != null) {
            query.setParameter("type", type);
        }
        if (tier != null) {
            query.setParameter("tier", tier);
        }

        return query.uniqueResult();
    }

    /**
     * Đếm tổng số khuyến mãi (cả active & inactive)
     */
    public long countAll() {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT COUNT(p)
                    FROM Promotion p
                """, Long.class).uniqueResult();
    }

    /* ================= INCLUDING INACTIVE ================= */
    /**
     * Lấy toàn bộ khuyến mãi (kể cả chưa kích hoạt)
     * Dùng cho màn hình quản trị
     */
    public List<Promotion> findAllIncludingInactive(int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT p
                    FROM Promotion p
                    ORDER BY p.createdAt DESC
                """, Promotion.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= STATISTIC ================= */
    /**
     * Thống kê số lượng khuyến mãi:
     * - Đang hiệu lực
     * - Không hiệu lực (hết hạn / chưa bắt đầu / hết lượt / bị tắt)
     *
     * @return Object[0] = active, Object[1] = inactive
     */
    public Object[] countPromotionStatus(LocalDateTime now) {
        Session session = getCurrentSession();

        return (Object[]) session.createQuery("""
                    SELECT
                        COUNT(
                            CASE
                                WHEN p.isActive = 1
                                 AND p.startAt <= :now
                                 AND p.endAt >= :now
                                 AND (p.maxUses IS NULL OR p.maxUses > 0)
                                THEN 1
                            END
                        ),
                        COUNT(
                            CASE
                                WHEN p.isActive = 0
                                  OR p.startAt > :now
                                  OR p.endAt < :now
                                  OR p.maxUses = 0
                                THEN 1
                            END
                        )
                    FROM Promotion p
                """)
                .setParameter("now", now)
                .uniqueResult();
    }

    /* ================= AUTO DEACTIVATE ================= */
    /**
     * Tự động tắt các khuyến mãi đã hết hạn hoặc hết lượt sử dụng
     *
     * @return số lượng khuyến mãi bị tắt
     */
    public int deactivateExpiredOrUsedUp(LocalDateTime now) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    UPDATE Promotion p
                    SET p.isActive = 0
                    WHERE p.isActive = 1
                      AND (
                           p.endAt < :now
                        OR p.maxUses = 0
                      )
                """)
                .setParameter("now", now)
                .executeUpdate();
    }

    /* ================= VALID PROMOTION FOR SALE ================= */
    /**
     * Lấy danh sách khuyến mãi hợp lệ cho bán hàng
     * - Đang active
     * - Trong thời gian hiệu lực
     * - Còn lượt sử dụng
     * - Phù hợp hạng khách hàng
     */
    public List<Promotion> findValidPromotionsByCustomerTier(
            CustomerTier tier,
            LocalDateTime now) {

        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT p
                    FROM Promotion p
                    WHERE p.isActive = 1
                      AND p.startAt <= :now
                      AND p.endAt >= :now
                      AND (p.maxUses IS NULL OR p.maxUses > 0)
                      AND (p.customerTier = :tier OR p.customerTier IS NULL)
                    ORDER BY p.createdAt DESC
                """, Promotion.class)
                .setParameter("now", now)
                .setParameter("tier", tier)
                .getResultList();
    }

    /**
     * Trừ lượt sử dụng promotion
     * - NULL    -> không trừ (vô hạn)
     * - >0      -> trừ 1
     * - =0      -> fail
     */
    public boolean consume(Long promotionId) {
        Session session = getCurrentSession();

        int updated = session.createQuery("""
            UPDATE Promotion p
            SET p.maxUses =
                CASE
                    WHEN p.maxUses IS NULL THEN NULL
                    ELSE p.maxUses - 1
                END
            WHERE p.id = :id
            AND (p.maxUses IS NULL OR p.maxUses > 0)
        """)
        .setParameter("id", promotionId)
        .executeUpdate();

        return updated > 0;
    }

}
