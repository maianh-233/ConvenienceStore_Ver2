package com.conveniencestore.DTO;
import com.conveniencestore.constant.PermissionAction;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter

public class SidebarPermissionDTO {
    private String groupCode;        // SALE, PRODUCT, EMPLOYEE
    private String groupName;        // QL Sale
    private PermissionAction action; // VIEW, CREATE, PRINT
    private int isActive;  
     
    public SidebarPermissionDTO(
            String groupCode,
            String groupName,
            PermissionAction action,
            int isActive
    ) {
        this.groupCode = groupCode;
        this.groupName = groupName;
        this.action = action;
        this.isActive = isActive;
    }  
}
