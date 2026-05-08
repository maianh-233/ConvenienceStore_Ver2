package com.conveniencestore.bus;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;


import com.conveniencestore.dao.PermissionDAO;


public class PermissionBUS extends BaseBUS {

    private final PermissionDAO permissionDAO = new PermissionDAO();

        @Override
    protected void injectSession(Session session) {
        permissionDAO .setSession(session);
        
    }

    
}