package com.conveniencestore.dao;

import java.util.List;

import com.conveniencestore.entity.Role;

/**
 * RoleDAO
 * -------
 * DAO thao tác dữ liệu cho bảng Role (vai trò / quyền hạn)
 * - Kế thừa BaseDAO để sử dụng Session hiện tại
 * - Không quản lý Transaction
 */
public class RoleDAO extends BaseDAO {

    /* ================= ADD ================= */

    /**
     * Thêm mới một vai trò
     */
    public void insert(Role role) {
        getCurrentSession().persist(role);
    }

    /* ================= UPDATE ================= */

    /**
     * Cập nhật thông tin vai trò
     */
    public void update(Role role) {
        getCurrentSession().merge(role);
    }

    /* ================= SOFT DELETE ================= */

    /**
     * Vô hiệu hóa vai trò (xóa mềm)
     * isActive = 0
     */
    public boolean delete(Long id) {
        Role role = getCurrentSession().get(Role.class, id);
        if (role == null) return false;

        role.setIsActive(0);
        getCurrentSession().merge(role);
        return true;
    }

    /* ================= RESTORE ================= */

    /**
     * Khôi phục vai trò đã bị vô hiệu hóa
     * isActive = 1
     */
    public boolean restore(Long id) {
        Role role = getCurrentSession().get(Role.class, id);
        if (role == null) return false;

        role.setIsActive(1);
        getCurrentSession().merge(role);
        return true;
    }

    /* ================= FIND ================= */

    /**
     * Tìm vai trò theo ID
     */
    public Role findById(Long id) {
        return getCurrentSession().get(Role.class, id);
    }

    /**
     * Tìm vai trò theo tên
     * - Dùng để kiểm tra trùng tên role
     */
    public Role findByName(String name) {
        return getCurrentSession().createQuery("""
            SELECT r
            FROM Role r
            WHERE r.name = :name
        """, Role.class)
        .setParameter("name", name)
        .uniqueResult();
    }

    /* ================= GET ALL ================= */

    /**
     * Lấy danh sách tất cả vai trò
     */
    public List<Role> findAll() {
        return getCurrentSession().createQuery("""
            SELECT r
            FROM Role r
            ORDER BY r.id ASC
        """, Role.class)
        .getResultList();
    }

    /* ================= SEARCH ================= */

    /**
     * Tìm kiếm vai trò theo tên (LIKE)
     */
    public List<Role> search(String keyword) {
        return getCurrentSession().createQuery("""
            SELECT r
            FROM Role r
            WHERE LOWER(r.name) LIKE :kw
            ORDER BY r.id ASC
        """, Role.class)
        .setParameter("kw", "%" + keyword.toLowerCase() + "%")
        .getResultList();
    }

    /* ================= COUNT ================= */

    /**
     * Đếm tổng số vai trò
     */
    public long count() {
        return getCurrentSession().createQuery("""
            SELECT COUNT(r)
            FROM Role r
        """, Long.class)
        .uniqueResult();
    }
}