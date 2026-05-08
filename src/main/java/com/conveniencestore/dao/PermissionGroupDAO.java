package com.conveniencestore.dao;

import java.util.List;

import com.conveniencestore.DTO.SidebarPermissionDTO;
import com.conveniencestore.entity.PermissionGroup;

/**
 * PermissionGroupDAO
 * ------------------
 * DAO thao tác dữ liệu cho bảng PermissionGroup
 * (Nhóm quyền – ví dụ: USER_MANAGEMENT, INVENTORY, REPORT...)
 *
 * Quy ước:
 * - Kế thừa BaseDAO để dùng Session hiện tại
 * - Không quản lý Transaction (Service sẽ xử lý)
 */
public class PermissionGroupDAO extends BaseDAO {

    /* ================= ADD ================= */

    /**
     * Thêm mới một nhóm quyền
     */
    public void insert(PermissionGroup permissionGroup) {
        getCurrentSession().persist(permissionGroup);
    }

    /* ================= UPDATE ================= */

    /**
     * Cập nhật thông tin nhóm quyền
     */
    public void update(PermissionGroup permissionGroup) {
        getCurrentSession().merge(permissionGroup);
    }

    /* ================= DELETE ================= */

    /**
     * Xóa nhóm quyền khỏi hệ thống (xóa cứng)
     * ⚠ Lưu ý: chỉ nên dùng nếu không có ràng buộc FK
     */
    public boolean delete(Long id) {
        PermissionGroup permissionGroup =
                getCurrentSession().get(PermissionGroup.class, id);

        if (permissionGroup == null) return false;

        getCurrentSession().remove(permissionGroup);
        return true;
    }

    /* ================= FIND ================= */

    /**
     * Tìm nhóm quyền theo ID
     */
    public PermissionGroup findById(Long id) {
        return getCurrentSession().get(PermissionGroup.class, id);
    }

    /**
     * Tìm nhóm quyền theo code
     * - Dùng để kiểm tra trùng code
     * - Ví dụ: INVENTORY, USER, REPORT
     */
    public PermissionGroup findByCode(String code) {
        return getCurrentSession().createQuery("""
            SELECT pg
            FROM PermissionGroup pg
            WHERE pg.code = :code
        """, PermissionGroup.class)
        .setParameter("code", code)
        .uniqueResult();
    }

    /* ================= GET ALL ================= */

    /**
     * Lấy danh sách toàn bộ nhóm quyền
     */
    public List<PermissionGroup> findAll() {
        return getCurrentSession().createQuery("""
            SELECT pg
            FROM PermissionGroup pg
            ORDER BY pg.id ASC
        """, PermissionGroup.class)
        .getResultList();
    }

    /* ================= SEARCH ================= */

    /**
     * Tìm kiếm nhóm quyền theo code hoặc tên
     */
    public List<PermissionGroup> search(String keyword) {
        return getCurrentSession().createQuery("""
            SELECT pg
            FROM PermissionGroup pg
            WHERE LOWER(pg.code) LIKE :kw
               OR LOWER(pg.name) LIKE :kw
            ORDER BY pg.id ASC
        """, PermissionGroup.class)
        .setParameter("kw", "%" + keyword.toLowerCase() + "%")
        .getResultList();
    }

    /* ================= COUNT ================= */

    /**
     * Đếm tổng số nhóm quyền
     */
    public long count() {
        return getCurrentSession().createQuery("""
            SELECT COUNT(pg)
            FROM PermissionGroup pg
        """, Long.class)
        .uniqueResult();
    }

    public List<SidebarPermissionDTO> getSidebarPermissionsByRole(Long roleId) {

        return getCurrentSession().createQuery("""
            SELECT new com.conveniencestore.DTO.SidebarPermissionDTO(
                pg.code,
                pg.name,
                p.permissionAction,
                rp.isActive
            )
            FROM RolePermission rp
            JOIN rp.permission p
            JOIN p.group pg
            WHERE rp.role.id = :roleId
            ORDER BY pg.id, p.permissionAction
        """, SidebarPermissionDTO.class)
        .setParameter("roleId", roleId)
        .getResultList();
    }

    
}