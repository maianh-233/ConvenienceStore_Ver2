package com.conveniencestore.dao;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;
import com.conveniencestore.entity.Supplier;

/**
 * SupplierDAO
 * --------------------------------------------------
 * - Thực hiện các thao tác CRUD + search + pagination cho Supplier
 * - Chỉ làm việc với Hibernate Session
 * - KHÔNG quản lý Transaction (Transaction nằm ở BaseBUS)
 */
public class SupplierDAO extends BaseDAO  {

    /* ================= FIND ALL (NOT DELETED) ================= */
    /**
     * Lấy toàn bộ nhà cung cấp CHƯA bị xóa (isDeleted = 0)
     * Sắp xếp theo thời gian tạo mới nhất
     */
    public List<Supplier> findAll() {
        Session session = getCurrentSession();

        return session.createQuery("""
            SELECT s
            FROM Supplier s
            WHERE s.isDeleted = 0
            ORDER BY s.createdAt DESC
        """, Supplier.class).getResultList();
    }

    /* ================= INSERT ================= */
    /**
     * Thêm mới nhà cung cấp
     */
    public void insert(Supplier supplier) {
        Session session = getCurrentSession();
        session.persist(supplier);
    }

    /* ================= UPDATE ================= */
    /**
     * Cập nhật thông tin nhà cung cấp
     */
    public Supplier update(Supplier supplier) {
        Session session = getCurrentSession();
        return (Supplier) session.merge(supplier);
    }

    /* ================= SOFT DELETE ================= */
    /**
     * Xóa mềm nhà cung cấp (isDeleted = 1)
     */
    public boolean softDelete(Long id) {
        Session session = getCurrentSession();

        Supplier supplier = session.get(Supplier.class, id);
        if (supplier == null)
            return false;

        supplier.setIsDeleted(1);
        session.merge(supplier);
        return true;
    }

    /* ================= RESTORE ================= */
    /**
     * Khôi phục nhà cung cấp đã bị xóa mềm (isDeleted = 0)
     */
    public boolean restore(Long id) {
        Session session = getCurrentSession();

        Supplier supplier = session.get(Supplier.class, id);
        if (supplier == null)
            return false;

        supplier.setIsDeleted(0);
        session.merge(supplier);
        return true;
    }

    /* ================= FIND BY ID ================= */
    /**
     * Tìm nhà cung cấp theo ID
     * (Có thể lấy cả bản ghi đã xóa – tùy BUS xử lý)
     */
    public Supplier findById(Long id) {
        Session session = getCurrentSession();

        return session.createQuery("""
            SELECT s
            FROM Supplier s
            WHERE s.id = :id
        """, Supplier.class)
        .setParameter("id", id)
        .uniqueResult();
    }

    /* ================= EXISTS BY EMAIL ================= */
    /**
     * Kiểm tra email nhà cung cấp đã tồn tại hay chưa
     * Dùng khi thêm / cập nhật
     */
    public boolean existsByEmail(String email) {
        Session session = getCurrentSession();

        Long count = session.createQuery("""
            SELECT COUNT(s.id)
            FROM Supplier s
            WHERE s.email = :email
        """, Long.class)
        .setParameter("email", email)
        .uniqueResult();

        return count != null && count > 0;
    }

    /* ================= EXISTS BY PHONE ================= */
    /**
     * Kiểm tra số điện thoại nhà cung cấp đã tồn tại hay chưa
     */
    public boolean existsByPhone(String phone) {
        Session session = getCurrentSession();

        Long count = session.createQuery("""
            SELECT COUNT(s.id)
            FROM Supplier s
            WHERE s.phone = :phone
        """, Long.class)
        .setParameter("phone", phone)
        .uniqueResult();

        return count != null && count > 0;
    }

    /* ================= PAGINATION ================= */
    /**
     * Lấy danh sách nhà cung cấp (chưa xóa) theo phân trang
     *
     * @param page trang hiện tại (bắt đầu từ 1)
     * @param size số phần tử mỗi trang
     */
    public List<Supplier> findAll(int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
            SELECT s
            FROM Supplier s
            WHERE s.isDeleted = 0
            ORDER BY s.createdAt DESC
        """, Supplier.class)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= SEARCH + FILTER ================= */
    /**
     * Tìm kiếm nhà cung cấp theo từ khóa:
     * - Tên
     * - Email
     * - Số điện thoại
     * - Địa chỉ
     * Có hỗ trợ phân trang
     */
    public List<Supplier> searchAndFilter(String keyword, int page, int size) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
            SELECT s
            FROM Supplier s
            WHERE s.isDeleted = 0
        """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                AND (
                    LOWER(s.name) LIKE :kw
                    OR LOWER(s.email) LIKE :kw
                    OR s.phone LIKE :kw
                    OR LOWER(s.address) LIKE :kw
                )
            """);
        }

        hql.append(" ORDER BY s.createdAt DESC ");

        Query<Supplier> query = session.createQuery(hql.toString(), Supplier.class);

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
     * Đếm số lượng nhà cung cấp thỏa điều kiện tìm kiếm
     * Dùng cho phân trang
     */
    public long countSearchAndFilter(String keyword) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
            SELECT COUNT(s)
            FROM Supplier s
            WHERE s.isDeleted = 0
        """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                AND (
                    LOWER(s.name) LIKE :kw
                    OR LOWER(s.email) LIKE :kw
                    OR s.phone LIKE :kw
                    OR LOWER(s.address) LIKE :kw
                )
            """);
        }

        Query<Long> query = session.createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }

        return query.uniqueResult();
    }
}
