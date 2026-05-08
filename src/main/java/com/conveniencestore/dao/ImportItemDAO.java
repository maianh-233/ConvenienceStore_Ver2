package com.conveniencestore.dao;

import java.math.BigDecimal;
import java.util.List;

import com.conveniencestore.entity.ImportItem;

/**
 * ImportItemDAO
 * --------------------------------------------------
 * DAO thao tác dữ liệu chi tiết phiếu nhập (ImportItem)
 * - Chỉ làm việc với Hibernate Session
 * - Không quản lý Transaction
 * - Dùng chung Transaction với Import (ở Service)
 */
public class ImportItemDAO extends BaseDAO {

    /* ================= INSERT ================= */

    /**
     * Thêm mới một dòng chi tiết phiếu nhập
     *
     * @param importItem ImportItem cần lưu
     */
    public void insert(ImportItem importItem) {
        getCurrentSession().persist(importItem);
    }

        /* ================= INSERT ================= */

    /**
     * Thêm mới mộtList  dòng chi tiết phiếu nhập
     *
     *
     */

    /* ================= INSERT LIST (BATCH) ================= */

    /**
     * Thêm mới danh sách dòng chi tiết phiếu nhập (batch insert)
     */
    public void insertBatch(List<ImportItem> importItems) {
        int batchSize = 50;

        for (int i = 0; i < importItems.size(); i++) {
            getCurrentSession().persist(importItems.get(i));

            if (i > 0 && i % batchSize == 0) {
                getCurrentSession().flush();
                getCurrentSession().clear();
            }
        }
    }
  
    /* ================= UPDATE ================= */

    /**
     * Cập nhật thông tin chi tiết phiếu nhập
     *
     * @param importItem ImportItem đã tồn tại
     */
    public void update(ImportItem importItem) {
        getCurrentSession().merge(importItem);
    }

    /* ================= DELETE ================= */

    /**
     * Xóa một dòng chi tiết phiếu nhập theo ID
     *
     * @param id ID ImportItem
     * @return true nếu xóa thành công, false nếu không tồn tại
     */
    public boolean delete(Long id) {
        ImportItem importItem = getCurrentSession().get(ImportItem.class, id);
        if (importItem == null) return false;

        getCurrentSession().remove(importItem);
        return true;
    }

    /* ================= FIND BY ID ================= */

    /**
     * Lấy chi tiết phiếu nhập theo ID
     * - Fetch Import
     * - Fetch Product
     */
    public ImportItem findById(Long id) {
        return getCurrentSession().createQuery("""
            SELECT ii
            FROM ImportItem ii
            JOIN FETCH ii.importRecord
            JOIN FETCH ii.product
            WHERE ii.id = :id
        """, ImportItem.class)
        .setParameter("id", id)
        .uniqueResult();
    }

    /* ================= FIND BY IMPORT ID ================= */

    /**
     * Lấy danh sách chi tiết theo phiếu nhập
     *
     * @param importId ID phiếu nhập
     */
    public List<ImportItem> findByImportId(Long importId) {
        return getCurrentSession().createQuery("""
            SELECT ii
            FROM ImportItem ii
            JOIN FETCH ii.importRecord
            JOIN FETCH ii.product
            WHERE ii.importRecord.id = :importId
            ORDER BY ii.id ASC
        """, ImportItem.class)
        .setParameter("importId", importId)
        .getResultList();
    }

    /* ================= FIND BY PRODUCT ID ================= */

    /**
     * Lấy danh sách chi tiết nhập theo sản phẩm
     */
    public List<ImportItem> findByProductId(Long productId) {
        return getCurrentSession().createQuery("""
            SELECT ii
            FROM ImportItem ii
            JOIN FETCH ii.importRecord
            JOIN FETCH ii.product
            WHERE ii.product.id = :productId
            ORDER BY ii.importRecord.createdAt DESC
        """, ImportItem.class)
        .setParameter("productId", productId)
        .getResultList();
    }

    /* ================= FIND ALL ================= */

    /**
     * Lấy toàn bộ chi tiết phiếu nhập (có phân trang)
     */
    public List<ImportItem> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT ii
            FROM ImportItem ii
            JOIN FETCH ii.importRecord
            JOIN FETCH ii.product
            ORDER BY ii.id DESC
        """, ImportItem.class)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= COUNT ================= */

    /**
     * Đếm số dòng chi tiết theo phiếu nhập
     */
    public long countByImportId(Long importId) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(ii)
            FROM ImportItem ii
            WHERE ii.importRecord.id = :importId
        """, Long.class)
        .setParameter("importId", importId)
        .uniqueResult();
    }

    /**
     * Đếm số dòng chi tiết theo sản phẩm
     */
    public long countByProductId(Long productId) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(ii)
            FROM ImportItem ii
            WHERE ii.product.id = :productId
        """, Long.class)
        .setParameter("productId", productId)
        .uniqueResult();
    }

    /* ================= STATISTICS ================= */

    /**
     * Tổng số lượng nhập của một phiếu
     */
    public long sumQuantityByImport(Long importId) {
        Long result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(ii.quantity), 0)
            FROM ImportItem ii
            WHERE ii.importRecord.id = :importId
        """, Long.class)
        .setParameter("importId", importId)
        .uniqueResult();

        return result != null ? result : 0;
    }

    /**
     * Tổng tiền nhập của một phiếu
     */
    public BigDecimal sumTotalPriceByImport(Long importId) {
        BigDecimal result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(ii.totalPrice), 0)
            FROM ImportItem ii
            WHERE ii.importRecord.id = :importId
        """, BigDecimal.class)
        .setParameter("importId", importId)
        .uniqueResult();

        return result != null ? result : BigDecimal.ZERO;
    }

    /**
     * Tổng số lượng nhập của một sản phẩm
     */
    public long sumQuantityImportedByProduct(Long productId) {
        Long result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(ii.quantity), 0)
            FROM ImportItem ii
            WHERE ii.product.id = :productId
        """, Long.class)
        .setParameter("productId", productId)
        .uniqueResult();

        return result != null ? result : 0;
    }

    /**
     * Tổng chi phí nhập của một sản phẩm
     */
    public BigDecimal sumImportCostByProduct(Long productId) {
        BigDecimal result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(ii.totalPrice), 0)
            FROM ImportItem ii
            WHERE ii.product.id = :productId
        """, BigDecimal.class)
        .setParameter("productId", productId)
        .uniqueResult();

        return result != null ? result : BigDecimal.ZERO;
    }

    /* ================= DELETE BY IMPORT ================= */

    /**
     * Xóa toàn bộ chi tiết của một phiếu nhập
     *
     * @param importId ID phiếu nhập
     */
    public void deleteByImportId(Long importId) {
        getCurrentSession().createMutationQuery("""
            DELETE FROM ImportItem ii
            WHERE ii.importRecord.id = :importId
        """)
        .setParameter("importId", importId)
        .executeUpdate();
    }
}