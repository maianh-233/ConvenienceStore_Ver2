package com.conveniencestore.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.conveniencestore.entity.Permission;

/**
 * PermissionDAO
 * --------------------------------------------------
 * - Thao tác dữ liệu cho entity Permission
 * - Kế thừa BaseDAO để dùng Session hiện tại
 * - Mỗi phương thức tự quản lý Transaction
 * - Không truy cập trực tiếp HibernateUtil
 */
public class PermissionDAO extends BaseDAO {

    /* ================= ADD ================= */
    /**
     * Thêm mới Permission
     */
    public boolean insert(Permission permission) {
        Transaction tx = null;
        try {
            Session session = getCurrentSession();
            tx = session.beginTransaction();

            session.persist(permission);

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    /* ================= UPDATE ================= */
    /**
     * Cập nhật Permission
     */
    public boolean update(Permission permission) {
        Transaction tx = null;
        try {
            Session session = getCurrentSession();
            tx = session.beginTransaction();

            session.merge(permission);

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    /* ================= DELETE ================= */
    /**
     * Xóa Permission theo ID
     */
    public boolean delete(Long id) {
        Transaction tx = null;
        try {
            Session session = getCurrentSession();
            tx = session.beginTransaction();

            Permission permission = session.get(Permission.class, id);
            if (permission == null) return false;

            session.remove(permission);

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    /* ================= FIND BY ID ================= */
    /**
     * Lấy Permission theo ID (fetch PermissionGroup)
     */
    public Permission findById(Long id) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Permission p
            JOIN FETCH p.group
            WHERE p.id = :id
        """, Permission.class)
        .setParameter("id", id)
        .uniqueResult();
    }

    /* ================= FIND BY NAME ================= */
    /**
     * Lấy Permission theo tên
     */
    public Permission findByName(String name) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Permission p
            JOIN FETCH p.group
            WHERE p.name = :name
        """, Permission.class)
        .setParameter("name", name)
        .uniqueResult();
    }

    /* ================= GET ALL ================= */
    /**
     * Lấy danh sách toàn bộ Permission
     */
    public List<Permission> findAll() {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Permission p
            JOIN FETCH p.group
            ORDER BY p.id ASC
        """, Permission.class)
        .getResultList();
    }

    /* ================= FIND BY GROUP ID ================= */
    /**
     * Lấy Permission theo PermissionGroup ID
     */
    public List<Permission> findByGroupId(Long groupId) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Permission p
            JOIN FETCH p.group
            WHERE p.group.id = :groupId
            ORDER BY p.id ASC
        """, Permission.class)
        .setParameter("groupId", groupId)
        .getResultList();
    }

    /* ================= SEARCH ================= */
    /**
     * Tìm kiếm Permission theo tên hoặc mô tả
     */
    public List<Permission> search(String keyword) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Permission p
            JOIN FETCH p.group
            WHERE LOWER(p.name) LIKE :kw
               OR LOWER(p.description) LIKE :kw
            ORDER BY p.id ASC
        """, Permission.class)
        .setParameter("kw", "%" + keyword.toLowerCase() + "%")
        .getResultList();
    }

    /* ================= SEARCH BY GROUP ================= */
    /**
     * Tìm kiếm Permission theo group
     */
    public List<Permission> searchByGroup(String keyword, Long groupId) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Permission p
            JOIN FETCH p.group
            WHERE p.group.id = :groupId
              AND (LOWER(p.name) LIKE :kw
               OR LOWER(p.description) LIKE :kw)
            ORDER BY p.id ASC
        """, Permission.class)
        .setParameter("groupId", groupId)
        .setParameter("kw", "%" + keyword.toLowerCase() + "%")
        .getResultList();
    }

    /* ================= COUNT ================= */
    /**
     * Đếm tổng số Permission
     */
    public long count() {
        return getCurrentSession().createQuery("""
            SELECT COUNT(p)
            FROM Permission p
        """, Long.class)
        .uniqueResult();
    }

    /* ================= FIND BY GROUP CODE ================= */
    /**
     * Lấy Permission theo PermissionGroup code
     */
    public List<Permission> findByGroupCode(String groupCode) {
        return getCurrentSession().createQuery("""
            SELECT p
            FROM Permission p
            JOIN FETCH p.group
            WHERE p.group.code = :groupCode
            ORDER BY p.id ASC
        """, Permission.class)
        .setParameter("groupCode", groupCode)
        .getResultList();
    }

    /* ================= COUNT BY GROUP ================= */
    /**
     * Đếm Permission theo PermissionGroup
     */
    public long countByGroup(Long groupId) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(p)
            FROM Permission p
            WHERE p.group.id = :groupId
        """, Long.class)
        .setParameter("groupId", groupId)
        .uniqueResult();
    }


}