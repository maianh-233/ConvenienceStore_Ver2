package com.conveniencestore.DTO;

import com.conveniencestore.constant.PermissionAction;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * PermissionDTO
 * -----------------------
 * Dùng để truyền tải thông tin Permission cùng với trạng thái hoạt động của nó trong context của Role
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PermissionDTO {
    private Long id;
    private String name;
    private String description;
    private PermissionAction permissionAction;
    private String groupCode;      // Code của PermissionGroup
    private String groupName;      // Tên của PermissionGroup
    private int isActive;          // Trạng thái hoạt động trong context của Role (1 = hoạt động, 0 = không)
}
