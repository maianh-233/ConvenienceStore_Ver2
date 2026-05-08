package com.conveniencestore.bus;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.PermissionDTO;
import com.conveniencestore.dao.PermissionDAO;
import com.conveniencestore.dao.RolePermissionDAO;
import com.conveniencestore.entity.Permission;
import com.conveniencestore.entity.Role;
import com.conveniencestore.entity.RolePermission;
import com.conveniencestore.entity.RolePermissionId;

/**
 * RolePermissionBUS
 * -------
 * Business logic layer cho việc quản lý phân quyền của Role
 * - Kế thừa BaseBUS để sử dụng Session hiện tại
 * - Quản lý Transaction
 */
public class RolePermissionBUS extends BaseBUS {

    private final RolePermissionDAO rolePermissionDAO = new RolePermissionDAO();
    private final PermissionDAO permissionDAO = new PermissionDAO();

    @Override
    protected void injectSession(Session session) {
        rolePermissionDAO.setSession(session);
        permissionDAO.setSession(session);
    }

    /* ================= GET PERMISSIONS FOR ROLE ================= */
    /**
     * Lấy danh sách tất cả permission cùng với trạng thái hoạt động của chúng trong context của role
     */
    public List<PermissionDTO> getPermissionsForRole(Long roleId) {
        return execute(() -> {
            // Lấy toàn bộ permission
            List<Permission> allPermissions = permissionDAO.findAll();
            
            // Lấy toàn bộ role_permission của role này
            List<RolePermission> rolePermissions = rolePermissionDAO.findByRoleId(roleId);
            
            // Tạo map để lookup nhanh isActive status
            var rolePermissionMap = rolePermissions.stream()
                .collect(Collectors.toMap(
                    rp -> rp.getPermission().getId(),
                    rp -> rp.getIsActive()
                ));
            
            // Convert sang PermissionDTO
            return allPermissions.stream()
                .map(p -> new PermissionDTO(
                    p.getId(),
                    p.getName(),
                    p.getDescription(),
                    p.getPermissionAction(),
                    p.getGroup().getCode(),
                    p.getGroup().getName(),
                    rolePermissionMap.getOrDefault(p.getId(), 0)
                ))
                .collect(Collectors.toList());
        }, "Lỗi khi lấy danh sách permission");
    }

    /* ================= GET PERMISSIONS BY GROUP CODE ================= */
    /**
     * Lấy danh sách permission theo group code cùng với trạng thái hoạt động trong context của role
     */
    public List<PermissionDTO> getPermissionsByGroupCode(Long roleId, String groupCode) {
        return execute(() -> {
            // Lấy toàn bộ permission của group này
            List<Permission> groupPermissions = permissionDAO.findByGroupCode(groupCode);
            
            // Lấy toàn bộ role_permission của role này
            List<RolePermission> rolePermissions = rolePermissionDAO.findByRoleId(roleId);
            
            // Tạo map để lookup nhanh isActive status
            var rolePermissionMap = rolePermissions.stream()
                .collect(Collectors.toMap(
                    rp -> rp.getPermission().getId(),
                    rp -> rp.getIsActive()
                ));
            
            // Convert sang PermissionDTO
            return groupPermissions.stream()
                .map(p -> new PermissionDTO(
                    p.getId(),
                    p.getName(),
                    p.getDescription(),
                    p.getPermissionAction(),
                    p.getGroup().getCode(),
                    p.getGroup().getName(),
                    rolePermissionMap.getOrDefault(p.getId(), 0)
                ))
                .collect(Collectors.toList());
        }, "Lỗi khi lấy danh sách permission theo group");
    }

    /* ================= SAVE OR UPDATE ROLE PERMISSIONS ================= */
    /**
     * Lưu hoặc cập nhật role permission
     * - Xóa toàn bộ role_permission cũ
     * - Thêm role_permission mới dựa trên danh sách permission đã chọn
     */
    public void saveOrUpdateRolePermissions(Role role, List<Long> activePermissionIds) {
        executeVoid(() -> {
            ensureTrue(role != null && role.getId() != null, "Role không hợp lệ");
            
            // Xóa toàn bộ role_permission cũ
            rolePermissionDAO.deleteByRoleId(role.getId());
            
            // Lấy toàn bộ permission để thêm mới
            List<Permission> allPermissions = permissionDAO.findAll();
            
            // Thêm role_permission mới
            for (Permission permission : allPermissions) {
                RolePermission rp = new RolePermission();
                rp.setId(new RolePermissionId(role.getId(), permission.getId()));
                rp.setRole(role);
                rp.setPermission(permission);
                
                // Nếu permission này có trong danh sách được chọn thì isActive = 1, ngược lại = 0
                rp.setIsActive(activePermissionIds.contains(permission.getId()) ? 1 : 0);
                
                rolePermissionDAO.insert(rp);
            }
        }, "Lỗi khi lưu phân quyền");
    }

    /* ================= DELETE ROLE PERMISSIONS ================= */
    /**
     * Xóa toàn bộ role_permission của một role
     */
    public void deleteRolePermissions(Long roleId) {
        executeVoid(() -> {
            ensureTrue(roleId != null, "Role ID không hợp lệ");
            rolePermissionDAO.deleteByRoleId(roleId);
        }, "Lỗi khi xóa phân quyền");
    }

    /* ================= COUNT ACTIVE PERMISSIONS ================= */
    /**
     * Đếm số lượng permission được kích hoạt cho một role
     */
    public long countActivePermissions(Long roleId) {
        return executeReadOnly(() -> {
            ensureTrue(roleId != null, "Role ID không hợp lệ");
            return rolePermissionDAO.countActivePermissionsByRoleId(roleId);
        });
    }
}
