package com.conveniencestore.dao;

import java.util.List;

import com.conveniencestore.entity.RolePermission;
import com.conveniencestore.entity.RolePermissionId;

/**
 * RolePermissionDAO
 * -------
 * DAO thao tác dữ liệu cho bảng RolePermission (phân quyền cho vai trò)
 * - Kế thừa BaseDAO để sử dụng Session hiện tại
 * - Không quản lý Transaction
 */
public class RolePermissionDAO extends BaseDAO {

    /* ================= ADD ================= */
    /**
     * Thêm mới một RolePermission
     */
    public void insert(RolePermission rolePermission) {
        getCurrentSession().persist(rolePermission);
    }

    /* ================= UPDATE ================= */
    /**
     * Cập nhật RolePermission
     */
    public void update(RolePermission rolePermission) {
        getCurrentSession().merge(rolePermission);
    }

    /* ================= DELETE ================= */
    /**
     * Xóa RolePermission theo Role ID và Permission ID
     */
    public boolean delete(Long roleId, Long permissionId) {
        RolePermissionId id = new RolePermissionId(roleId, permissionId);
        RolePermission rp = getCurrentSession().get(RolePermission.class, id);
        if (rp == null) return false;
        
        getCurrentSession().remove(rp);
        return true;
    }

    /* ================= FIND BY ID ================= */
    /**
     * Tìm RolePermission theo Role ID và Permission ID
     */
    public RolePermission findById(Long roleId, Long permissionId) {
        RolePermissionId id = new RolePermissionId(roleId, permissionId);
        return getCurrentSession().get(RolePermission.class, id);
    }

    /* ================= FIND BY ROLE ID ================= */
    /**
     * Lấy danh sách RolePermission theo Role ID
     */
    public List<RolePermission> findByRoleId(Long roleId) {
        return getCurrentSession().createQuery("""
            SELECT rp
            FROM RolePermission rp
            JOIN FETCH rp.permission
            WHERE rp.role.id = :roleId
            ORDER BY rp.permission.id ASC
        """, RolePermission.class)
        .setParameter("roleId", roleId)
        .getResultList();
    }

    /* ================= FIND BY ROLE ID AND STATUS ================= */
    /**
     * Lấy danh sách RolePermission theo Role ID và trạng thái active
     */
    public List<RolePermission> findByRoleIdAndStatus(Long roleId, int isActive) {
        return getCurrentSession().createQuery("""
            SELECT rp
            FROM RolePermission rp
            JOIN FETCH rp.permission
            WHERE rp.role.id = :roleId AND rp.isActive = :isActive
            ORDER BY rp.permission.id ASC
        """, RolePermission.class)
        .setParameter("roleId", roleId)
        .setParameter("isActive", isActive)
        .getResultList();
    }

    /* ================= DELETE ALL BY ROLE ID ================= */
    /**
     * Xóa tất cả RolePermission của một role
     */
    public void deleteByRoleId(Long roleId) {
        getCurrentSession().createMutationQuery("""
            DELETE FROM RolePermission rp
            WHERE rp.role.id = :roleId
        """)
        .setParameter("roleId", roleId)
        .executeUpdate();
    }

    /* ================= COUNT ================= */
    /**
     * Đếm số lượng RolePermission có trạng thái active
     */
    public long countActivePermissionsByRoleId(Long roleId) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(rp)
            FROM RolePermission rp
            WHERE rp.role.id = :roleId AND rp.isActive = 1
        """, Long.class)
        .setParameter("roleId", roleId)
        .uniqueResult();
    }
}
