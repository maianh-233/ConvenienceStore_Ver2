package com.conveniencestore.dao;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;
import com.conveniencestore.entity.Category;

/**
 * CategoryDAO
 * - Thực hiện các thao tác CRUD + search + pagination cho Category
 * - Chỉ làm việc với Session, KHÔNG quản lý Transaction
 */
public class CategoryDAO extends BaseDAO {

    /* ================= FIND ALL (NOT DELETED) ================= */
    /**
     * Lấy toàn bộ danh mục CHƯA bị xóa (isDeleted = 0)
     * Sắp xếp theo thời gian tạo mới nhất
     */
    public List<Category> findAll() {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT c
                    FROM Category c
                    WHERE c.isDeleted = 0
                    ORDER BY c.createdAt DESC
                """, Category.class).getResultList();
    }

    /* ================= PAGINATION ================= */
    /**
     * Lấy danh sách danh mục (chưa xóa) theo phân trang
     *
     * @param page trang hiện tại (bắt đầu từ 1)
     * @param size số phần tử mỗi trang
     */
    public List<Category> findAll(int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT c
                    FROM Category c
                    WHERE c.isDeleted = 0
                    ORDER BY c.createdAt DESC
                """, Category.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= FIND BY ID ================= */
    /**
     * Tìm danh mục theo ID (chỉ lấy nếu chưa bị xóa)
     */
    public Category findById(Long id) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT c
                    FROM Category c
                    WHERE c.id = :id
                      AND c.isDeleted = 0
                """, Category.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    /* ================= ADD ================= */
    /**
     * Thêm mới danh mục
     */
    public void insert(Category category) {
        Session session = getCurrentSession();
        session.persist(category);
    }

    /* ================= UPDATE ================= */
    /**
     * Cập nhật thông tin danh mục
     */
    public Category update(Category category) {
        Session session = getCurrentSession();
        return (Category) session.merge(category);
    }

    /* ================= SOFT DELETE ================= */
    /**
     * Xóa mềm danh mục (isDeleted = 1)
     */
    public boolean softDelete(Long id) {
        Session session = getCurrentSession();

        Category category = session.get(Category.class, id);
        if (category == null)
            return false;

        category.setIsDeleted(1);
        session.merge(category);
        return true;
    }

    /* ================= RESTORE ================= */
    /**
     * Khôi phục danh mục đã xóa mềm (isDeleted = 0)
     */
    public boolean restore(Long id) {
        Session session = getCurrentSession();

        Category category = session.get(Category.class, id);
        if (category == null)
            return false;

        category.setIsDeleted(0);
        session.merge(category);
        return true;
    }

    /* ================= SEARCH + FILTER ================= */
    /**
     * Tìm kiếm danh mục theo từ khóa (name, description)
     * Có phân trang
     */
    public List<Category> searchAndFilter(String keyword, int page, int size) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
                    SELECT c
                    FROM Category c
                    WHERE c.isDeleted = 0
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                        AND (
                            LOWER(c.name) LIKE :kw
                            OR LOWER(c.description) LIKE :kw
                        )
                    """);
        }

        hql.append(" ORDER BY c.createdAt DESC ");

        Query<Category> query = session.createQuery(hql.toString(), Category.class);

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
     * Đếm số lượng danh mục thỏa điều kiện tìm kiếm
     * Dùng cho phân trang
     */
    public long countSearchAndFilter(String keyword) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
                    SELECT COUNT(c)
                    FROM Category c
                    WHERE c.isDeleted = 0
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                        AND (
                            LOWER(c.name) LIKE :kw
                            OR LOWER(c.description) LIKE :kw
                        )
                    """);
        }

        Query<Long> query = session.createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }

        return query.uniqueResult();
    }

    /* ================= INCLUDING DELETED ================= */
    /**
     * Lấy toàn bộ danh mục (kể cả đã xóa)
     * Dùng cho màn hình quản trị
     */
    public List<Category> findAllIncludingDeleted(int page, int size) {
        Session session = getCurrentSession();

        return session.createQuery("""
                    SELECT c
                    FROM Category c
                    ORDER BY c.createdAt DESC
                """, Category.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }
}
