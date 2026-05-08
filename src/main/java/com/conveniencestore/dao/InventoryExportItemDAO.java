package com.conveniencestore.dao;

import java.util.List;

import com.conveniencestore.entity.InventoryExportItem;

/**
 * InventoryExportItemDAO
 * ----------------------
 * DAO xử lý các dòng chi tiết xuất kho
 * - Kế thừa BaseDAO để dùng Session hiện tại
 * - Không quản lý Transaction
 */
public class InventoryExportItemDAO extends BaseDAO {

    /* ================= ADD ================= */

    /**
     * Thêm mới một dòng chi tiết xuất kho
     */
    public void insert(InventoryExportItem exportItem) {
        getCurrentSession().persist(exportItem);
    }

    /* ================= ADD ================= */

    /**
     * Thêm mới danh sách dòng chi tiết xuất kho (batch insert)
     */
    public void insertBatch(List<InventoryExportItem> exportItems) {
        int batchSize = 50;

        for (int i = 0; i < exportItems.size(); i++) {
            getCurrentSession().persist(exportItems.get(i));

            if (i > 0 && i % batchSize == 0) {
                getCurrentSession().flush();
                getCurrentSession().clear();
            }
        }
    }


    /* ================= UPDATE ================= */

    /**
     * Cập nhật thông tin dòng chi tiết xuất kho
     */
    public void update(InventoryExportItem exportItem) {
        getCurrentSession().merge(exportItem);
    }

    /* ================= DELETE ================= */

    /**
     * Xóa cứng một dòng chi tiết xuất kho theo ID
     */
    public boolean delete(Long id) {
        InventoryExportItem exportItem =
                getCurrentSession().get(InventoryExportItem.class, id);

        if (exportItem == null) return false;

        getCurrentSession().remove(exportItem);
        return true;
    }

    /* ================= FIND ================= */

    /**
     * Tìm chi tiết xuất kho theo ID
     * - Fetch export và product
     */
    public InventoryExportItem findById(Long id) {
        return getCurrentSession().createQuery("""
            SELECT iei
            FROM InventoryExportItem iei
            JOIN FETCH iei.export
            JOIN FETCH iei.product
            WHERE iei.id = :id
        """, InventoryExportItem.class)
        .setParameter("id", id)
        .uniqueResult();
    }

    /**
     * Lấy danh sách chi tiết theo phiếu xuất kho
     */
    public List<InventoryExportItem> findByExportId(Long exportId) {
        return getCurrentSession().createQuery("""
            SELECT iei
            FROM InventoryExportItem iei
            JOIN FETCH iei.export
            JOIN FETCH iei.product
            WHERE iei.export.id = :exportId
            ORDER BY iei.id ASC
        """, InventoryExportItem.class)
        .setParameter("exportId", exportId)
        .getResultList();
    }

    /**
     * Lấy danh sách chi tiết xuất kho theo sản phẩm
     */
    public List<InventoryExportItem> findByProductId(Long productId) {
        return getCurrentSession().createQuery("""
            SELECT iei
            FROM InventoryExportItem iei
            JOIN FETCH iei.export
            JOIN FETCH iei.product
            WHERE iei.product.id = :productId
            ORDER BY iei.export.createdAt DESC
        """, InventoryExportItem.class)
        .setParameter("productId", productId)
        .getResultList();
    }

    /**
     * Lấy toàn bộ chi tiết xuất kho (phân trang)
     */
    public List<InventoryExportItem> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT iei
            FROM InventoryExportItem iei
            JOIN FETCH iei.export
            JOIN FETCH iei.product
            ORDER BY iei.id DESC
        """, InventoryExportItem.class)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= COUNT ================= */

    /**
     * Đếm số dòng chi tiết theo phiếu xuất kho
     */
    public long countByExportId(Long exportId) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(iei)
            FROM InventoryExportItem iei
            WHERE iei.export.id = :exportId
        """, Long.class)
        .setParameter("exportId", exportId)
        .uniqueResult();
    }

    /**
     * Đếm số dòng chi tiết theo sản phẩm
     */
    public long countByProductId(Long productId) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(iei)
            FROM InventoryExportItem iei
            WHERE iei.product.id = :productId
        """, Long.class)
        .setParameter("productId", productId)
        .uniqueResult();
    }

    /* ================= SUM ================= */

    /**
     * Tính tổng số lượng xuất kho của một phiếu
     */
    public long sumQuantityByExport(Long exportId) {
        Long result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(iei.quantity), 0)
            FROM InventoryExportItem iei
            WHERE iei.export.id = :exportId
        """, Long.class)
        .setParameter("exportId", exportId)
        .uniqueResult();

        return result != null ? result : 0;
    }

    /**
     * Tính tổng số lượng đã xuất của một sản phẩm
     */
    public long sumQuantityExportedByProduct(Long productId) {
        Long result = getCurrentSession().createQuery("""
            SELECT COALESCE(SUM(iei.quantity), 0)
            FROM InventoryExportItem iei
            WHERE iei.product.id = :productId
        """, Long.class)
        .setParameter("productId", productId)
        .uniqueResult();

        return result != null ? result : 0;
    }

    /* ================= DELETE BY EXPORT ================= */

    /**
     * Xóa toàn bộ chi tiết của một phiếu xuất kho
     */
    public void deleteByExportId(Long exportId) {
        getCurrentSession().createMutationQuery("""
            DELETE FROM InventoryExportItem iei
            WHERE iei.export.id = :exportId
        """)
        .setParameter("exportId", exportId)
        .executeUpdate();
    }

    /* ================= FIND BY EXPORT + PRODUCT ================= */

    /**
     * Tìm chi tiết xuất kho theo phiếu + sản phẩm
     * - Dùng để kiểm tra sản phẩm đã tồn tại trong phiếu hay chưa
     */
    public InventoryExportItem findByExportAndProduct(
            Long exportId,
            Long productId) {

        return getCurrentSession().createQuery("""
            SELECT iei
            FROM InventoryExportItem iei
            JOIN FETCH iei.export
            JOIN FETCH iei.product
            WHERE iei.export.id = :exportId
              AND iei.product.id = :productId
        """, InventoryExportItem.class)
        .setParameter("exportId", exportId)
        .setParameter("productId", productId)
        .uniqueResult();
    }
}