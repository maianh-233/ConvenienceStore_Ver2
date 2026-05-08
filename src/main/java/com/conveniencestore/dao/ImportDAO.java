package com.conveniencestore.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.query.Query;

import com.conveniencestore.constant.ImportStatus;
import com.conveniencestore.entity.Import;
import com.conveniencestore.entity.User;

/**
 * ImportDAO
 * --------------------------------------------------
 * DAO thao tác dữ liệu phiếu nhập kho (Import)
 * - Chỉ làm việc với Hibernate Session
 * - Không quản lý Transaction (Service chịu trách nhiệm)
 * - Áp dụng soft delete thông qua field isDeleted
 */
public class ImportDAO extends BaseDAO {

    /* ================= INSERT ================= */

    /**
     * Thêm mới phiếu nhập kho
     *
     * @param importRecord entity Import cần lưu
     */
    public void insert(Import importRecord) {
        getCurrentSession().persist(importRecord);
    }

    /* ================= UPDATE ================= */

    /**
     * Cập nhật toàn bộ thông tin phiếu nhập
     *
     * @param importRecord entity Import đã tồn tại
     */
    public void update(Import importRecord) {
        getCurrentSession().merge(importRecord);
    }

    /* ================= SOFT DELETE ================= */

    /**
     * Xóa mềm phiếu nhập (isDeleted = 1)
     *
     * @param id ID phiếu nhập
     * @return true nếu thành công, false nếu không tồn tại
     */
    public boolean softDelete(Long id) {
        Import importRecord = getCurrentSession().get(Import.class, id);
        if (importRecord == null) return false;

        importRecord.setIsDeleted(1);
        return true;
    }

    /* ================= RESTORE ================= */

    /**
     * Khôi phục phiếu nhập đã bị xóa mềm
     *
     * @param id ID phiếu nhập
     * @return true nếu thành công, false nếu không tồn tại
     */
    public boolean restore(Long id) {
        Import importRecord = getCurrentSession().get(Import.class, id);
        if (importRecord == null) return false;

        importRecord.setIsDeleted(0);
        return true;
    }

    /* ================= UPDATE STATUS ================= */

    /**
     * Cập nhật trạng thái phiếu nhập
     *
     * @param id     ID phiếu nhập
     * @param status trạng thái mới
     */
    public boolean updateStatusAndApproveBy(Long id, ImportStatus status, Long userId) {
        Import importRecord = getCurrentSession().get(Import.class, id);
        if (importRecord == null) return false;
        User approveBy = new User();
        approveBy.setId(userId);
        importRecord.setApprovedBy(approveBy);
        importRecord.setStatus(status);
        return true;
    }

    /* ================= FIND BY ID ================= */

    /**
     * Lấy phiếu nhập theo ID
     * - Fetch Supplier & Staff
     * - Bao gồm cả bản ghi đã xóa mềm
     */
    public Import findById(Long id) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            WHERE i.id = :id
        """, Import.class)
        .setParameter("id", id)
        .uniqueResult();
    }

    /* ================= FIND BY IMPORT NUMBER ================= */

    /**
     * Lấy phiếu nhập theo mã phiếu
     */
    public Import findByImportNumber(String importNumber) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            WHERE i.importNumber = :importNumber
        """, Import.class)
        .setParameter("importNumber", importNumber)
        .uniqueResult();
    }

    /* ================= FIND ALL ================= */

    /**
     * Lấy danh sách phiếu nhập
     * Có phân trang
     */
    public List<Import> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            ORDER BY i.createdAt DESC
        """, Import.class)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= FIND BY SUPPLIER ================= */

    /**
     * Lấy danh sách phiếu nhập theo nhà cung cấp
     */
    public List<Import> findBySupplier(Long supplierId, int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            WHERE i.supplier.id = :supplierId
            ORDER BY i.createdAt DESC
        """, Import.class)
        .setParameter("supplierId", supplierId)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= FIND BY STAFF ================= */

    /**
     * Lấy danh sách phiếu nhập theo nhân viên
     */
    public List<Import> findByStaff(Long staffId, int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            WHERE i.staff.id = :staffId
            ORDER BY i.createdAt DESC
        """, Import.class)
        .setParameter("staffId", staffId)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= FIND BY STATUS ================= */

    /**
     * Lấy danh sách phiếu nhập theo trạng thái
     */
    public List<Import> findByStatus(ImportStatus status, int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            WHERE i.status = :status
            ORDER BY i.createdAt DESC
        """, Import.class)
        .setParameter("status", status)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= FIND BY DATE RANGE ================= */

    /**
     * Lấy danh sách phiếu nhập theo khoảng thời gian
     */
    public List<Import> findByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size) {

        return getCurrentSession().createQuery("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            WHERE i.createdAt BETWEEN :startDate AND :endDate
            ORDER BY i.createdAt DESC
        """, Import.class)
        .setParameter("startDate", startDate)
        .setParameter("endDate", endDate)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= SEARCH + FILTER ================= */

    /**
     * Tìm kiếm & lọc phiếu nhập theo nhiều tiêu chí
     */
    public List<Import> searchAndFilter(
            String keyword,
            ImportStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size) {

        StringBuilder hql = new StringBuilder("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            WHERE 1=1
        """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append(" AND LOWER(i.importNumber) LIKE :kw ");
        }
        if (status != null) {
            hql.append(" AND i.status = :status ");
        }
        if (startDate != null) {
            hql.append(" AND i.createdAt >= :startDate ");
        }
        if (endDate != null) {
            hql.append(" AND i.createdAt <= :endDate ");
        }

        hql.append(" ORDER BY i.createdAt DESC ");

        Query<Import> query = getCurrentSession().createQuery(hql.toString(), Import.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }
        if (status != null) query.setParameter("status", status);
        if (startDate != null) query.setParameter("startDate", startDate);
        if (endDate != null) query.setParameter("endDate", endDate);

        return query
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* ================= COUNT SEARCH ================= */

    /**
     * Đếm số phiếu nhập theo điều kiện tìm kiếm
     */
    public long countSearchAndFilter(
            String keyword,
            ImportStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        StringBuilder hql = new StringBuilder("""
            SELECT COUNT(i)
            FROM Import i
            WHERE 1 = 1
        """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append(" AND LOWER(i.importNumber) LIKE :kw ");
        }
        if (status != null) hql.append(" AND i.status = :status ");
        if (startDate != null) hql.append(" AND i.createdAt >= :startDate ");
        if (endDate != null) hql.append(" AND i.createdAt <= :endDate ");

        Query<Long> query = getCurrentSession().createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }
        if (status != null) query.setParameter("status", status);
        if (startDate != null) query.setParameter("startDate", startDate);
        if (endDate != null) query.setParameter("endDate", endDate);

        return query.uniqueResult();
    }

    /* ================= COUNT & STATISTIC ================= */

    /**
     * Đếm số phiếu nhập theo trạng thái
     */
    public long countByStatus(ImportStatus status) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(i)
            FROM Import i
            WHERE i.status = :status
              AND i.isDeleted = 0
        """, Long.class)
        .setParameter("status", status)
        .uniqueResult();
    }

    /**
     * Tính tổng tiền nhập theo trạng thái
     */
    public BigDecimal sumTotalAmountByStatus(ImportStatus status) {
        BigDecimal result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(i.totalAmount), 0)
            FROM Import i
            WHERE i.status = :status
              AND i.isDeleted = 0
        """, BigDecimal.class)
        .setParameter("status", status)
        .uniqueResult();

        return result != null ? result : BigDecimal.ZERO;
    }

    /**
     * Tính tổng tiền nhập theo nhà cung cấp
     */
    public BigDecimal sumTotalAmountBySupplier(Long supplierId) {
        BigDecimal result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(i.totalAmount), 0)
            FROM Import i
            WHERE i.supplier.id = :supplierId
              AND i.isDeleted = 0
        """, BigDecimal.class)
        .setParameter("supplierId", supplierId)
        .uniqueResult();

        return result != null ? result : BigDecimal.ZERO;
    }

    /* ================= ADMIN ================= */

    /**
     * Lấy toàn bộ phiếu nhập (kể cả đã xóa)
     */
    public List<Import> findAllIncludingDeleted(int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Import i
            LEFT JOIN FETCH i.supplier
            LEFT JOIN FETCH i.staff
            LEFT JOIN FETCH i.approvedBy
            ORDER BY i.createdAt DESC
        """, Import.class)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }
}
