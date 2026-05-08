package com.conveniencestore.dao;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;

import com.conveniencestore.DTO.LowInventoryDTO;
import com.conveniencestore.DTO.ProductResponseDTO;
import com.conveniencestore.entity.Product;
import com.conveniencestore.util.HibernateUtil;

/**
 * ProductDAO
 * --------------------------------------------------
 * - Thực hiện CRUD + search + pagination cho Product
 * - Trả về Entity hoặc DTO tuỳ nghiệp vụ
 * - Chỉ làm việc với Hibernate Session
 * - KHÔNG quản lý Transaction (Transaction nằm ở BaseBUS)
 */

public class ProductDAO extends BaseDAO {

    /* =====================================================
     * INSERT
     * ===================================================== */

    /**
     * Thêm sản phẩm mới và tự động sinh:
     * - SKU     : SKU + id (ví dụ: SKU0200)
     * - Barcode : 893 + id (chuẩn EAN-13 Việt Nam)
     *
     * @return Product đã được gán SKU và Barcode
     */
    public Product insertAndGenerateSkuBarcode(Product product) {

        Session session = getCurrentSession();

        // 1. Persist để Hibernate sinh ID
        session.persist(product);
        session.flush();

        // 2. Sinh SKU
        String sku = "SKU" + String.format("%04d", product.getId());

        // 3. Sinh Barcode (EAN-13 VN)
        String barcode = "893" + String.format("%010d", product.getId());

        product.setSku(sku);
        product.setBarcode(barcode);

        return product;
    }

    /**
     * Thêm mới sản phẩm (không sinh SKU/Barcode)
     */
    public void insert(Product product) {
        getCurrentSession().persist(product);
    }

    /* =====================================================
     * UPDATE
     * ===================================================== */

    /**
     * Cập nhật toàn bộ thông tin sản phẩm
     */
    public void update(Product product) {
        getCurrentSession().merge(product);
    }


    /* =====================================================
     * ACTIVATE / DEACTIVATE
     * ===================================================== */

    /**
     * Cập nhật trạng thái bán của sản phẩm
     *
     * @param active 1 = đang bán, 0 = ngừng bán
     */
    public boolean updateActive(Long id, int active) {

        Session session = getCurrentSession();
        Product product = session.get(Product.class, id);

        if (product == null)
            return false;

        product.setIsActive(active);
        session.merge(product);
        return true;
    }

    /* =====================================================
     * UPDATE IMAGE
     * ===================================================== */

    /**
     * Cập nhật hình ảnh sản phẩm
     * Chỉ cho phép cập nhật nếu sản phẩm đang active
     */
    public boolean updateProductImage(Long productId, String imgUrl, String imgUrlID) {

        Session session = getCurrentSession();
        Product product = session.get(Product.class, productId);

        if (product == null || product.getIsActive() == 0)
            return false;

        product.setImageUrl(imgUrl);
        product.setImgUrlID(imgUrlID);
        session.merge(product);
        return true;
    }

    /* =====================================================
     * FIND ENTITY
     * ===================================================== */

    /**
     * Lấy Product entity theo ID
     * Dùng cho nghiệp vụ nội bộ
     */
    public Product findEntityById(Long id) {
        return getCurrentSession().get(Product.class, id);
    }

    /* =====================================================
     * FIND DTO
     * ===================================================== */

    /**
     * Lấy chi tiết sản phẩm theo ID (dạng DTO)
     */
    public ProductResponseDTO findById(Long id) {
        return getCurrentSession()
                .createQuery(HQL_DTO + " AND p.id = :id", ProductResponseDTO.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    /* =====================================================
     * PAGINATION
     * ===================================================== */

    /**
     * Lấy danh sách sản phẩm đang bán (isActive = 1)
     * Có phân trang
     */
    public List<ProductResponseDTO> findAll(int page, int size) {
        return getCurrentSession()
                .createQuery(
                    HQL_DTO + " ORDER BY p.createdAt DESC",
                    ProductResponseDTO.class
                )
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* =====================================================
     * SEARCH + FILTER
     * ===================================================== */

    /**
     * Tìm kiếm sản phẩm theo:
     * - Tên sản phẩm
     * - SKU
     * - Barcode
     * Có phân trang
     */
    public List<ProductResponseDTO> searchAndFilter(
            String keyword,
            int page,
            int size) {

        StringBuilder hql = new StringBuilder(HQL_DTO);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                AND (
                    LOWER(p.productName) LIKE :kw
                    OR LOWER(p.sku) LIKE :kw
                    OR p.barcode LIKE :kw
                )
            """);
        }

        hql.append(" ORDER BY p.createdAt DESC ");

        Query<ProductResponseDTO> query =
                getCurrentSession().createQuery(hql.toString(), ProductResponseDTO.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }

        return query
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    /* =====================================================
     * COUNT
     * ===================================================== */

    /**
     * Đếm số lượng sản phẩm thỏa điều kiện tìm kiếm
     * Dùng cho phân trang
     */
    public long countSearchAndFilter(String keyword) {

        StringBuilder hql = new StringBuilder("""
            SELECT COUNT(p)
            FROM Product p
            WHERE p.isActive = 1
        """);

        if (keyword != null && !keyword.isBlank()) {
            hql.append("""
                AND (
                    LOWER(p.productName) LIKE :kw
                    OR LOWER(p.sku) LIKE :kw
                    OR p.barcode LIKE :kw
                )
            """);
        }

        Query<Long> query =
                getCurrentSession().createQuery(hql.toString(), Long.class);

        if (keyword != null && !keyword.isBlank()) {
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
        }

        return query.uniqueResult();
    }

    /* =====================================================
     * COUNT PRODUCT BY SALE STATUS
     * ===================================================== */

    /**
     * Thống kê số lượng sản phẩm:
     * - Đang bán
     * - Ngừng bán
     *
     * @return Object[0] = active, Object[1] = inactive
     */
    public Object[] countProductSaleStatus() {
        return (Object[]) getCurrentSession()
            .createQuery("""
                SELECT
                    COUNT(
                        CASE WHEN p.isActive = 1 THEN 1 END
                    ),
                    COUNT(
                        CASE WHEN p.isActive = 0 THEN 1 END
                    )
                FROM Product p
            """)
            .uniqueResult();
    }

    /* =====================================================
     * SUGGEST PRODUCT (POS / IMPORT / EXPORT)
     * ===================================================== */

    /**
     * Gợi ý sản phẩm theo SKU / Barcode / Tên
     * Có kèm tồn kho (Inventory)
     * Dùng cho POS / nhập kho / xuất kho
     */
    public List<ProductResponseDTO> searchSkuOrBarcodeWithInventory(String keyword) {

        if (keyword == null || keyword.isBlank())
            return List.of();

        return getCurrentSession()
            .createQuery("""
                SELECT new com.conveniencestore.DTO.ProductResponseDTO(
                    p.id,
                    p.sku,
                    p.barcode,
                    p.productName,
                    p.price,
                    COALESCE(i.quantity, 0)
                )
                FROM Product p
                LEFT JOIN Inventory i
                    ON i.product.id = p.id
                WHERE p.isActive = 1
                  AND (
                       LOWER(p.sku) LIKE :kw
                    OR p.barcode LIKE :kw
                    OR LOWER(p.productName) LIKE :kw
                  )
                ORDER BY p.productName
            """, ProductResponseDTO.class)
            .setParameter("kw", "%" + keyword.toLowerCase() + "%")
            .setMaxResults(8)
            .getResultList();
    }

    /* =====================================================
     * FIND BY SUPPLIER
     * ===================================================== */

    /**
     * Lấy toàn bộ sản phẩm theo nhà cung cấp
     * Không phân trang
     */
    public List<ProductResponseDTO> findAllBySupplierId(Long supplierId) {

        return getCurrentSession()
            .createQuery(
                HQL_DTO + " AND s.id = :supplierId ORDER BY p.createdAt DESC",
                ProductResponseDTO.class
            )
            .setParameter("supplierId", supplierId)
            .getResultList();
    }

    /* =====================================================
     * BASE HQL DTO
     * ===================================================== */

    /**
     * HQL base dùng để map Product -> ProductResponseDTO
     * Đã join:
     * - Category
     * - Supplier
     * - Unit
     * - Inventory
     */
    private static final String HQL_DTO = """
        SELECT new com.conveniencestore.DTO.ProductResponseDTO(
            p.id,
            p.sku,
            p.barcode,
            p.productName,
            c.id,
            c.name,
            s.id,
            s.name,
            u.id,
            u.name,
            p.price,
            p.cost,
            p.description,
            p.imageUrl,
            p.imgUrlID,
            p.isActive,
            p.createdAt,
            p.updatedAt,
            COALESCE(i.quantity, 0),
            i.updatedAt
        )
        FROM Product p
        JOIN p.category c
        JOIN p.supplier s
        JOIN p.unit u
        LEFT JOIN p.inventory i
        WHERE p.isActive = 1
    """;
}