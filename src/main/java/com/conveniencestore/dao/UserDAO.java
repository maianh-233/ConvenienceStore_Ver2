package com.conveniencestore.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.conveniencestore.entity.User;
import com.conveniencestore.util.HibernateUtil;

/**
 * UserDAO
 * - DAO xử lý các nghiệp vụ liên quan đến User
 * - TỰ QUẢN LÝ Transaction (khác với các DAO CRUD đơn giản)
 * - Kế thừa BaseDAO để dùng getCurrentSession()
 */
public class UserDAO extends BaseDAO {

    /* ================= INSERT ================= */

    /**
     * Thêm mới User và sinh username theo format:
     * NV<YEAR>-<ID>
     * Ví dụ: NV2026-00001
     *
     */
    public User insertAndGenerateUsername(User user) {
        Session session = getCurrentSession();

        // 1. Set username tạm để không bị NULL
        user.setUsername("TEMP");

        session.persist(user);
        session.flush(); // sinh ID

        // 2. Sinh username thật
        int year = LocalDate.now().getYear();
        String username = "NV" + year + "-" + String.format("%05d", user.getId());
        user.setUsername(username);

        return user;
    }

    /**
     * Thêm mới User (không sinh username)
     */
    public void insert(User user) {
        getCurrentSession().persist(user);
    }

    /* ================= UPDATE ================= */

    /**
     * Cập nhật thông tin User
     */
    public User update(User user) {
        return (User) getCurrentSession().merge(user);
    }

    /* ================= SOFT DELETE ================= */

    /**
     * Vô hiệu hóa User (active = 0)
     */
    public boolean softDelete(Long id) {
        Session session = getCurrentSession();

        User user = session.get(User.class, id);
        if (user == null)
            return false;

        user.setActive(0);
        session.merge(user);
        return true;
    }

    /* ================= RESTORE ================= */

    /**
     * Kích hoạt lại User đã bị vô hiệu hóa (active = 1)
     */
    public boolean restore(Long id) {
        Session session = getCurrentSession();

        User user = session.get(User.class, id);
        if (user == null)
            return false;

        user.setActive(1);
        session.merge(user);
        return true;
    }

    /* ================= FIND BY ID ================= */

    /**
     * Lấy User theo ID
     * JOIN FETCH role để tránh LazyInitializationException
     */
    public User findById(Long id) {
        return getCurrentSession().createQuery("""
                    SELECT u
                    FROM User u
                    JOIN FETCH u.role
                    WHERE u.id = :id
                """, User.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    /* ================= PAGINATION ================= */

    /**
     * Lấy danh sách User theo phân trang
     */
    public List<User> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
                    SELECT u
                    FROM User u
                    JOIN FETCH u.role
                    ORDER BY u.createdAt DESC
                """, User.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= SEARCH + FILTER ================= */

    /**
     * Tìm kiếm User theo:
     * - keyword (username, fullname, email, phone)
     * - trạng thái active
     * - roleId
     * Có phân trang
     */
    public List<User> searchAndFilter(
            String keyword,
            Integer active,
            Long roleId,
            int page,
            int size) {

        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
                    SELECT u
                    FROM User u
                    JOIN FETCH u.role
                    WHERE 1=1
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                        AND (
                            LOWER(u.username) LIKE :kw
                            OR LOWER(u.fullName) LIKE :kw
                            OR LOWER(u.email) LIKE :kw
                            OR u.phone LIKE :kw
                        )
                    """);
        }

        if (active != null)
            hql.append(" AND u.active = :active ");

        if (roleId != null)
            hql.append(" AND u.role.id = :roleId ");

        hql.append(" ORDER BY u.createdAt DESC ");

        Query<User> query = session.createQuery(hql.toString(), User.class);

        if (keyword != null && !keyword.isBlank())
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");

        if (active != null)
            query.setParameter("active", active);

        if (roleId != null)
            query.setParameter("roleId", roleId);

        return query
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= COUNT ================= */

    /**
     * Đếm số lượng User theo điều kiện tìm kiếm
     * Dùng cho phân trang
     */
    public long countSearchAndFilter(String keyword, Integer active, Long roleId) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("""
                    SELECT COUNT(u)
                    FROM User u
                    WHERE 1=1
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                        AND (
                            LOWER(u.username) LIKE :kw
                            OR LOWER(u.fullName) LIKE :kw
                            OR LOWER(u.email) LIKE :kw
                            OR u.phone LIKE :kw
                        )
                    """);
        }

        if (active != null)
            hql.append(" AND u.active = :active ");

        if (roleId != null)
            hql.append(" AND u.role.id = :roleId ");

        Query<Long> query = session.createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank())
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");

        if (active != null)
            query.setParameter("active", active);

        if (roleId != null)
            query.setParameter("roleId", roleId);

        return query.uniqueResult();
    }

    /* ================= EXISTS CHECK ================= */

    /**
     * Kiểm tra email đã tồn tại chưa
     */
    public boolean existsByEmail(String email) {
        Long count = getCurrentSession().createQuery("""
                    SELECT COUNT(u.id)
                    FROM User u
                    WHERE u.email = :email
                """, Long.class)
                .setParameter("email", email)
                .uniqueResult();

        return count != null && count > 0;
    }

    /**
     * Kiểm tra số điện thoại đã tồn tại chưa
     */
    public boolean existsByPhone(String phone) {
        Long count = getCurrentSession().createQuery("""
                    SELECT COUNT(u.id)
                    FROM User u
                    WHERE u.phone = :phone
                """, Long.class)
                .setParameter("phone", phone)
                .uniqueResult();

        return count != null && count > 0;
    }

    /**
     * Kiểm tra username đã tồn tại chưa
     */
    public boolean existsByUsername(String username) {
        Long count = getCurrentSession().createQuery("""
                    SELECT COUNT(u.id)
                    FROM User u
                    WHERE u.username = :username
                """, Long.class)
                .setParameter("username", username)
                .uniqueResult();

        return count != null && count > 0;
    }

    /* ================= UPDATE AVATAR ================= */

    /**
     * Cập nhật ảnh đại diện cho User
     * Chỉ cập nhật nếu User đang active
     */
    public User updateUserAvatar(Long userId, String imgUrl, String imgUrlID) {
        Session session = getCurrentSession();

        User user = session.createQuery("""
                    SELECT u
                    FROM User u
                    LEFT JOIN FETCH u.role
                    WHERE u.id = :id
                """, User.class)
                .setParameter("id", userId)
                .uniqueResult();

        if (user == null || user.getActive() == 0)
            return null;

        user.setImgUrl(imgUrl);
        user.setImgUrlID(imgUrlID);

        session.merge(user);
        return user;
    }

    /* ================= COUNT USER STATUS ================= */

    /**
     * Thống kê số lượng User:
     * - active
     * - inactive
     */
    public Object[] countUserStatus() {
        return (Object[]) getCurrentSession().createQuery("""
                    SELECT
                        COUNT(CASE WHEN u.active = 1 THEN 1 END),
                        COUNT(CASE WHEN u.active = 0 THEN 1 END)
                    FROM User u
                """).uniqueResult();
    }
}
