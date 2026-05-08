package com.conveniencestore.dao;

import java.util.List;

import org.hibernate.query.Query;

import com.conveniencestore.DTO.LowInventoryDTO;
import com.conveniencestore.entity.Inventory;

/**
 * InventoryDAO
 * -------------------------
 * DAO thao tác dữ liệu tồn kho (Inventory)
 * - Chỉ làm việc với Hibernate Session
 * - Không xử lý Transaction (do Service quản lý)
 */
public class InventoryDAO extends BaseDAO {

    /* ================= INSERT ================= */

    /**
     * Thêm mới một bản ghi tồn kho
     *
     * @param inventory entity Inventory cần lưu
     */
    public void insert(Inventory inventory) {
        getCurrentSession().persist(inventory);
    }

    /* ================= UPDATE ================= */

    public int updateQuantityAtomic(Long productId, int delta) {
        return getCurrentSession().createQuery("""
            UPDATE Inventory i
            SET i.quantity = i.quantity + :delta
            WHERE i.product.id = :productId
            AND i.quantity + :delta >= 0
        """)
        .setParameter("delta", delta)
        .setParameter("productId", productId)
        .executeUpdate();
    }



    /* ================= UPDATE ================= */

    /**
     * Cập nhật toàn bộ thông tin tồn kho
     *
     * @param inventory entity Inventory đã tồn tại
     */
    public void update(Inventory inventory) {
        getCurrentSession().merge(inventory);
    }

    /* ================= UPDATE QUANTITY ================= */

    /**
     * Cập nhật số lượng tồn kho theo ID
     *
     * @param id          ID của Inventory
     * @param newQuantity số lượng mới
     * @return true nếu cập nhật thành công, false nếu không tìm thấy
     */
    public boolean updateQuantity(Long id, int newQuantity) {
        Inventory inventory = getCurrentSession().get(Inventory.class, id);
        if (inventory == null) return false;

        inventory.setQuantity(newQuantity);
        return true;
    }

    /* ================= FIND BY ID ================= */

    /**
     * Lấy tồn kho theo ID
     * - Fetch luôn Product để tránh LazyInitializationException
     *
     * @param id ID tồn kho
     */
    public Inventory findById(Long id) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Inventory i
            JOIN FETCH i.product
            WHERE i.id = :id
        """, Inventory.class)
        .setParameter("id", id)
        .uniqueResult();
    }

    /* ================= FIND BY PRODUCT ID ================= */

    /**
     * Lấy tồn kho theo ID sản phẩm
     *
     * @param productId ID sản phẩm
     */
    public Inventory findByProductId(Long productId) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Inventory i
            JOIN FETCH i.product
            WHERE i.product.id = :productId
        """, Inventory.class)
        .setParameter("productId", productId)
        .uniqueResult();
    }

    /* ================= FIND ALL ================= */

    /**
     * Lấy danh sách tồn kho có phân trang
     *
     * @param page trang hiện tại (bắt đầu từ 1)
     * @param size số bản ghi mỗi trang
     */
    public List<Inventory> findAll(int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Inventory i
            JOIN FETCH i.product
            ORDER BY i.updatedAt DESC
        """, Inventory.class)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= FIND BY QUANTITY RANGE ================= */

    /**
     * Lấy tồn kho theo khoảng số lượng
     *
     * @param min  số lượng tối thiểu
     * @param max  số lượng tối đa
     */
    public List<Inventory> findByQuantityRange(int min, int max, int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Inventory i
            JOIN FETCH i.product
            WHERE i.quantity BETWEEN :min AND :max
            ORDER BY i.quantity ASC
        """, Inventory.class)
        .setParameter("min", min)
        .setParameter("max", max)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= FIND LOW STOCK ================= */

    /**
     * Lấy danh sách sản phẩm sắp hết hàng
     *
     * @param threshold ngưỡng tồn kho
     */
    public List<Inventory> findLowStock(int threshold, int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Inventory i
            JOIN FETCH i.product
            WHERE i.quantity < :threshold
            ORDER BY i.quantity ASC
        """, Inventory.class)
        .setParameter("threshold", threshold)
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= SEARCH ================= */

    /**
     * Tìm kiếm tồn kho theo tên sản phẩm
     *
     * @param keyword từ khóa tìm kiếm
     */
    public List<Inventory> searchByProductName(String keyword, int page, int size) {
        return getCurrentSession().createQuery("""
            SELECT i
            FROM Inventory i
            JOIN FETCH i.product p
            WHERE LOWER(p.productName) LIKE :kw
            ORDER BY i.updatedAt DESC
        """, Inventory.class)
        .setParameter("kw", "%" + keyword.toLowerCase() + "%")
        .setFirstResult((page - 1) * size)
        .setMaxResults(size)
        .getResultList();
    }

    /* ================= COUNT ================= */

    /**
     * Đếm tổng số bản ghi tồn kho
     */
    public long count() {
        return getCurrentSession().createQuery("""
            SELECT COUNT(i)
            FROM Inventory i
        """, Long.class)
        .uniqueResult();
    }

    /* ================= COUNT LOW STOCK ================= */

    /**
     * Đếm số sản phẩm có tồn kho thấp hơn ngưỡng
     */
    public long countLowStock(int threshold) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(i)
            FROM Inventory i
            WHERE i.quantity < :threshold
        """, Long.class)
        .setParameter("threshold", threshold)
        .uniqueResult();
    }

    /* ================= COUNT SEARCH ================= */

    /**
     * Đếm tồn kho theo tên sản phẩm
     */
    public long countByProductName(String keyword) {
        return getCurrentSession().createQuery("""
            SELECT COUNT(i)
            FROM Inventory i
            WHERE LOWER(i.product.productName) LIKE :kw
        """, Long.class)
        .setParameter("kw", "%" + keyword.toLowerCase() + "%")
        .uniqueResult();
    }

    /**
     * Danh sách sản phẩm sắp hết hàng
     */


    public List<LowInventoryDTO> getLowInventoryProducts(int threshold) {
        return getCurrentSession().createQuery("""
            SELECT new com.conveniencestore.DTO.LowInventoryDTO(
                p.id,
                p.productName,
                i.quantity
            )
            FROM Product p
            JOIN p.inventory i
            WHERE p.isActive = 1
            AND i.quantity <= :threshold
            ORDER BY i.quantity ASC
        """, LowInventoryDTO.class)
        .setParameter("threshold", threshold)
        .getResultList();
    }

    
}