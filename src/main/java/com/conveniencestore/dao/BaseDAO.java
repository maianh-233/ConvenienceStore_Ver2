package com.conveniencestore.dao;

import org.hibernate.Session;

/**
 * BaseDAO
 * - KHÔNG tự tạo Session
 * - Session được inject từ BUS
 */
public abstract class BaseDAO {

    private Session session;

    public void setSession(Session session) {
        this.session = session;
    }

    protected Session getCurrentSession() {
        if (session == null) {
            throw new IllegalStateException(
                "Session chưa được inject vào DAO"
            );
        }
        return session;
    }
}