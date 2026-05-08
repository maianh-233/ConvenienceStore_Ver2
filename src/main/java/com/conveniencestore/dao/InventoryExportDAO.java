package com.conveniencestore.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.query.Query;

import com.conveniencestore.constant.ExportStatus;
import com.conveniencestore.constant.ExportType;
import com.conveniencestore.entity.InventoryExport;
import com.conveniencestore.entity.User;

/**
 * InventoryExportDAO
 * - Thao tác dữ liệu xuất kho
 * - Kế thừa BaseDAO để dùng Session hiện tại
 */
public class InventoryExportDAO extends BaseDAO {

    /* ================= ADD ================= */

    /**
     * Thêm mới phiếu xuất kho
     */
    public void insert(InventoryExport export) {
        getCurrentSession().persist(export);
    }

    /* ================= UPDATE ================= */

    /**
     * Cập nhật thông tin phiếu xuất kho
     */
    public void update(InventoryExport export) {
        getCurrentSession().merge(export);
    }

    /* ================= SOFT DELETE ================= */

    /**
     * Xóa mềm phiếu xuất kho (isDeleted = 1)
     */
    public boolean softDelete(Long id) {
        InventoryExport export = getCurrentSession().get(InventoryExport.class, id);
        if (export == null)
            return false;

        export.setIsDeleted(1);
        getCurrentSession().merge(export);
        return true;
    }

    /* ================= RESTORE ================= */

    /**
     * Khôi phục phiếu xuất kho đã bị xóa mềm
     */
    public boolean restore(Long id) {
        InventoryExport export = getCurrentSession().get(InventoryExport.class, id);
        if (export == null)
            return false;

        export.setIsDeleted(0);
        getCurrentSession().merge(export);
        return true;
    }

    /* ================= UPDATE STATUS ================= */

    /**
     * Cập nhật trạng thái phiếu xuất kho
     */
    public boolean updateStatusAndApproveBy(Long id, ExportStatus status, Long userId) {
        InventoryExport export = getCurrentSession().get(InventoryExport.class, id);
        if (export == null)
            return false;
        User approveBy = new User();
        approveBy.setId(userId);
        export.setApprovedBy(approveBy);
        export.setStatus(status);
        getCurrentSession().merge(export);
        return true;
    }

    /* ================= FIND ================= */

    /**
     * Tìm phiếu xuất kho theo ID
     */
    public InventoryExport findById(Long id) {
        return getCurrentSession().createQuery("""
                    SELECT ie
                    FROM InventoryExport ie
                    LEFT JOIN FETCH ie.createdBy
                    LEFT JOIN FETCH ie.approvedBy
                    WHERE ie.id = :id
                """, InventoryExport.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    /**
     * Tìm phiếu xuất kho theo mã code
     */
    public InventoryExport findByCode(String code) {
        return getCurrentSession().createQuery("""
                    SELECT ie
                    FROM InventoryExport ie
                    LEFT JOIN FETCH ie.createdBy
                    LEFT JOIN FETCH ie.approvedBy
                    WHERE ie.code = :code
                """, InventoryExport.class)
                .setParameter("code", code)
                .uniqueResult();
    }

    /* ================= GET LIST ================= */

    /**
     * Lấy danh sách phiếu xuất kho (phân trang)
     */
    public List<InventoryExport> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
                    SELECT ie
                    FROM InventoryExport ie
                    LEFT JOIN FETCH ie.createdBy
                    LEFT JOIN FETCH ie.approvedBy
                    ORDER BY ie.createdAt DESC
                """, InventoryExport.class)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Lọc theo loại xuất kho
     */
    public List<InventoryExport> findByType(ExportType type, int page, int size) {
        return getCurrentSession().createQuery("""
                    SELECT ie
                    FROM InventoryExport ie
                    LEFT JOIN FETCH ie.createdBy
                    LEFT JOIN FETCH ie.approvedBy
                    WHERE ie.type = :type
                    ORDER BY ie.createdAt DESC
                """, InventoryExport.class)
                .setParameter("type", type)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Lọc theo trạng thái
     */
    public List<InventoryExport> findByStatus(ExportStatus status, int page, int size) {
        return getCurrentSession().createQuery("""
                    SELECT ie
                    FROM InventoryExport ie
                    LEFT JOIN FETCH ie.createdBy
                    LEFT JOIN FETCH ie.approvedBy
                    WHERE ie.status = :status
                    ORDER BY ie.createdAt DESC
                """, InventoryExport.class)
                .setParameter("status", status)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Lọc theo người tạo
     */
    public List<InventoryExport> findByCreatedBy(Long userId, int page, int size) {
        return getCurrentSession().createQuery("""
                    SELECT ie
                    FROM InventoryExport ie
                    LEFT JOIN FETCH ie.createdBy
                    LEFT JOIN FETCH ie.approvedBy
                    WHERE ie.createdBy.id = :userId
                    ORDER BY ie.createdAt DESC
                """, InventoryExport.class)
                .setParameter("userId", userId)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /**
     * Lọc theo khoảng thời gian
     */
    public List<InventoryExport> findByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size) {

        return getCurrentSession().createQuery("""
                    SELECT ie
                    FROM InventoryExport ie
                    LEFT JOIN FETCH ie.createdBy
                    LEFT JOIN FETCH ie.approvedBy
                    WHERE ie.createdAt BETWEEN :start AND :end
                    ORDER BY ie.createdAt DESC
                """, InventoryExport.class)
                .setParameter("start", startDate)
                .setParameter("end", endDate)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= COUNT ================= */

    /**
     * Đếm số phiếu theo trạng thái
     */
    public long countByStatus(ExportStatus status) {
        return getCurrentSession().createQuery("""
                    SELECT COUNT(ie)
                    FROM InventoryExport ie
                    WHERE ie.status = :status
                      AND ie.isDeleted = 0
                """, Long.class)
                .setParameter("status", status)
                .uniqueResult();
    }

    /**
     * Đếm số phiếu theo loại
     */
    public long countByType(ExportType type) {
        return getCurrentSession().createQuery("""
                    SELECT COUNT(ie)
                    FROM InventoryExport ie
                    WHERE ie.type = :type
                      AND ie.isDeleted = 0
                """, Long.class)
                .setParameter("type", type)
                .uniqueResult();
    }

    

    /* ================= SEARCH WITH CONDITION ================= */

    public List<InventoryExport> findList(
            String keyword,
            ExportType type,
            ExportStatus status,
            Long createdById,
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size) {
        StringBuilder hql = new StringBuilder("""
                    SELECT DISTINCT ie
                    FROM InventoryExport ie
                    LEFT JOIN FETCH ie.createdBy cb
                    LEFT JOIN FETCH ie.approvedBy
                    WHERE 1=1
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append(" AND ie.code LIKE :keyword ");
        }
        if (type != null) {
            hql.append(" AND ie.type = :type ");
        }
        if (status != null) {
            hql.append(" AND ie.status = :status ");
        }
        if (createdById != null) {
            hql.append(" AND cb.id = :createdById ");
        }
        if (startDate != null) {
            hql.append(" AND ie.createdAt >= :startDate ");
        }
        if (endDate != null) {
            hql.append(" AND ie.createdAt <= :endDate ");
        }

        hql.append(" ORDER BY ie.createdAt DESC ");

        Query<InventoryExport> query = getCurrentSession().createQuery(hql.toString(), InventoryExport.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("keyword", "%" + keyword + "%");
        }
        if (type != null) {
            query.setParameter("type", type);
        }
        if (status != null) {
            query.setParameter("status", status);
        }
        if (createdById != null) {
            query.setParameter("createdById", createdById);
        }
        if (startDate != null) {
            query.setParameter("startDate", startDate);
        }
        if (endDate != null) {
            query.setParameter("endDate", endDate);
        }

        return query
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    public long countList(
            String keyword,
            ExportType type,
            ExportStatus status,
            Long createdById,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        StringBuilder hql = new StringBuilder("""
                    SELECT COUNT(DISTINCT ie.id)
                    FROM InventoryExport ie
                    LEFT JOIN ie.createdBy cb
                    WHERE 1=1
                """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append(" AND ie.code LIKE :keyword ");
        }
        if (type != null) {
            hql.append(" AND ie.type = :type ");
        }
        if (status != null) {
            hql.append(" AND ie.status = :status ");
        }
        if (createdById != null) {
            hql.append(" AND cb.id = :createdById ");
        }
        if (startDate != null) {
            hql.append(" AND ie.createdAt >= :startDate ");
        }
        if (endDate != null) {
            hql.append(" AND ie.createdAt <= :endDate ");
        }

        Query<Long> query = getCurrentSession().createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("keyword", "%" + keyword + "%");
        }
        if (type != null) {
            query.setParameter("type", type);
        }
        if (status != null) {
            query.setParameter("status", status);
        }
        if (createdById != null) {
            query.setParameter("createdById", createdById);
        }
        if (startDate != null) {
            query.setParameter("startDate", startDate);
        }
        if (endDate != null) {
            query.setParameter("endDate", endDate);
        }

        return query.uniqueResult();
    }

}
