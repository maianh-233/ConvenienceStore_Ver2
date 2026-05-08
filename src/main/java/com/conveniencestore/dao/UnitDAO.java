package com.conveniencestore.dao;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;
import com.conveniencestore.entity.Unit;

/**
 * UnitDAO
 * --------------------------------------------------
 * - Thực hiện các thao tác CRUD + search + pagination cho Unit
 * - CHỈ làm việc với Hibernate Session
 * - KHÔNG quản lý Transaction (Transaction nằm ở BaseBUS)
 */
public class UnitDAO extends BaseDAO {

    /* ================= FIND ALL (NOT DELETED) ================= */
    /**
     * Lấy toàn bộ đơn vị tính CHƯA bị xóa (isDeleted = 0)
     * Sắp xếp theo thời gian tạo mới nhất
     */
    public List<Unit> findAll() {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT u
                    FROM Unit u
                    WHERE u.isDeleted = 0
                    ORDER BY u.createdAt DESC
                """, Unit.class).getResultList();
    }

    /* ================= ADD ================= */
    /**
     * Thêm mới đơn vị tính
     */
    public void insert(Unit unit) {
        Session session = getCurrentSession();
        session.persist(unit);
    }

    /* ================= UPDATE ================= */
    /**
     * Cập nhật thông tin đơn vị tính
     */
    public Unit update(Unit unit) {
        Session session = getCurrentSession();
        return (Unit) session.merge(unit);
    }

    /* ================= SOFT DELETE ================= */
    /**
     * Xóa mềm đơn vị tính (isDeleted = 1)
     */
    public boolean softDelete(Long id) {
        Session session = getCurrentSession();

        Unit unit = session.get(Unit.class, id);
        if (unit == null)
            return false;

        unit.setIsDeleted(1);
        session.merge(unit);
        return true;
    }

    /* ================= RESTORE ================= */
    /**
     * Khôi phục đơn vị tính đã bị xóa mềm (isDeleted = 0)
     */
    public boolean restore(Long id) {
        Session session = getCurrentSession();

        Unit unit = session.get(Unit.class, id);
        if (unit == null)
            return false;

        unit.setIsDeleted(0);
        session.merge(unit);
        return true;
    }

    /* ================= FIND BY ID ================= */
    /**
     * Tìm đơn vị tính theo ID
     * (Có thể lấy cả đã xóa – tùy BUS xử lý)
     */
    public Unit findById(Long id) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT u
                    FROM Unit u
                    WHERE u.id = :id
                """, Unit.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    /* ================= FIND BY NAME ================= */
    /**
     * Tìm đơn vị tính theo ID
     * (Có thể lấy cả đã xóa – tùy BUS xử lý)
     */
    public Unit findByName(String name) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT u
                    FROM Unit u
                    WHERE u.name = :name
                """, Unit.class)
                .setParameter("name", name)
                .uniqueResult();
    }

    /* ================= PAGINATION ================= */
    /**
     * Lấy danh sách đơn vị tính (chưa xóa) theo phân trang
     *
     * @param page trang hiện tại (bắt đầu từ 1)
     * @param size số phần tử mỗi trang
     */
    public List<Unit> findAll(int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT u
                    FROM Unit u
                    WHERE u.isDeleted = 0
                    ORDER BY u.createdAt DESC
                """, Unit.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= SEARCH + FILTER ================= */
    /**
     * Tìm kiếm đơn vị tính theo tên
     * Có hỗ trợ phân trang
     */
    public List<Unit> searchAndFilter(String keyword, int page, int size) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
                    SELECT u
                    FROM Unit u
                    WHERE u.isDeleted = 0
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append(" AND LOWER(u.name) LIKE :kw ");
        }

        hql.append(" ORDER BY u.createdAt DESC ");

        Query<Unit> query = session.createQuery(hql.toString(), Unit.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }

        return query
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= COUNT ================= */
    /**
     * Đếm số lượng đơn vị tính thỏa điều kiện tìm kiếm
     * Dùng cho phân trang
     */
    public long countSearchAndFilter(String keyword) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
                    SELECT COUNT(u)
                    FROM Unit u
                    WHERE u.isDeleted = 0
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append(" AND LOWER(u.name) LIKE :kw ");
        }

        Query<Long> query = session.createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }

        return query.uniqueResult();
    }
}
