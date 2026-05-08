package com.conveniencestore.bus;

import java.util.List;

import org.hibernate.Session;

import com.conveniencestore.DTO.SidebarPermissionDTO;
import com.conveniencestore.dao.PermissionGroupDAO;

public class PermissionGroupBUS extends BaseBUS {

    private final PermissionGroupDAO permissionGroupDAO = new PermissionGroupDAO();

    @Override
    protected void injectSession(Session session) {
        permissionGroupDAO.setSession(session);
    }

    /**
     * Lấy danh sách quyền hiển thị sidebar theo Role
     */
    public List<SidebarPermissionDTO> getSidebarPermissionsByRole(Long roleId) {
        return executeReadOnly(() -> {

            // Validate nghiệp vụ
            ensureTrue(roleId != null, "RoleId không được null");

            return permissionGroupDAO.getSidebarPermissionsByRole(roleId);
        });
    }
}