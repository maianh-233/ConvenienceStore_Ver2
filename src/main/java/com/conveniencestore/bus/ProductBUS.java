package com.conveniencestore.bus;

import java.io.File;
import java.math.BigDecimal;
import java.util.List;

import com.conveniencestore.entity.Supplier;

import org.hibernate.Session;

import com.conveniencestore.DTO.ImageUploadResultDTO;
import com.conveniencestore.DTO.LowInventoryDTO;
import com.conveniencestore.DTO.ProductRequestDTO;
import com.conveniencestore.DTO.ProductResponseDTO;
import com.conveniencestore.dao.CategoryDAO;
import com.conveniencestore.dao.InventoryDAO;
import com.conveniencestore.dao.ProductDAO;
import com.conveniencestore.dao.SupplierDAO;
import com.conveniencestore.dao.UnitDAO;
import com.conveniencestore.entity.Category;
import com.conveniencestore.entity.Inventory;
import com.conveniencestore.entity.Product;
import com.conveniencestore.entity.Unit;
import com.conveniencestore.mapper.ProductMapper;
import com.conveniencestore.service.ImageUploadService;

public class ProductBUS extends BaseBUS {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final UnitDAO unitDAO = new UnitDAO();

    @Override
    protected void injectSession(Session session) {
            productDAO .setSession(session);
            categoryDAO  .setSession(session);
            supplierDAO .setSession(session);
            inventoryDAO  .setSession(session);
            unitDAO .setSession(session);
           
    }

    /* =====================================================
       CREATE
    ===================================================== */
    public ProductResponseDTO create(ProductRequestDTO requestDTO) {

        validateCreateRequest(requestDTO);

        return execute(() -> {

            Product product = ProductMapper.toEntity(requestDTO);
            product.setIsActive(1);



            Category category = categoryDAO.findById(requestDTO.getCategoryId());
            product.setCategory(category);

            Supplier supplier = supplierDAO.findById(requestDTO.getSupplierId());
            product.setSupplier(supplier);

            Unit unit = unitDAO.findById(requestDTO.getUnitId());
            product.setUnit(unit);

            Product savedProduct = productDAO.insertAndGenerateSkuBarcode(product);

            Inventory inventory = new Inventory();
            inventory.setProduct(savedProduct);
            inventory.setQuantity(0);
            
            inventoryDAO.insert(inventory);

            

            return ProductMapper.toResponseDTO(productDAO.findEntityById(product.getId()));

        }, "Lỗi khi tạo sản phẩm");
    }

    /* =====================================================
       UPDATE INFO
    ===================================================== */
    public ProductResponseDTO updateInfor(ProductRequestDTO requestDTO) {

        validateCreateRequest(requestDTO);

        return execute(() -> {

            Product product =
                    productDAO.findEntityById(requestDTO.getId());
            ensureTrue(product != null, "Sản phẩm không tồn tại");

            product.setProductName(requestDTO.getProductName());
            product.setPrice(requestDTO.getPrice());
            product.setCost(requestDTO.getCost());
            product.setDescription(requestDTO.getDescription());

            if (!product.getCategory().getId().equals(requestDTO.getCategoryId())) {
                Category category = new Category ();
                category.setId(requestDTO.getCategoryId());

                product.setCategory(category);
            }

            if (!product.getSupplier().getId().equals(requestDTO.getSupplierId())) {
                Supplier supplier = new Supplier();
                supplier.setId(requestDTO.getSupplierId());

                product.setSupplier(supplier); 
            }

            if (!product.getUnit().getId().equals(requestDTO.getUnitId())) {
                Unit unit = new Unit ();
                unit.setId(requestDTO.getUnitId());

                product.setUnit(unit);
            }

            productDAO.update(product);
            return ProductMapper.toResponseDTO(productDAO.findEntityById(product.getId()));

        }, "Lỗi khi cập nhật sản phẩm");
    }

    /* =====================================================
       UPDATE IMAGE
    ===================================================== */
    public boolean updateProductImage(
            File imageFile,
            Long productId,
            String oldPublicId) {

        ImageUploadService imageService = new ImageUploadService();

        return execute(() -> {
            ImageUploadResultDTO uploadResult = imageService.upload(imageFile);

            boolean updated = productDAO.updateProductImage(
                    productId,
                    uploadResult.getUrl(),
                    uploadResult.getPublicId());

            ensureTrue(updated,
                    "Sản phẩm không tồn tại hoặc đã bị khóa");

            if (oldPublicId != null && !oldPublicId.isBlank()) {
                imageService.delete(oldPublicId);
            }

            return true;
        }, "Cập nhật hình ảnh thất bại");
    }

    /* =====================================================
       ACTIVATE / DEACTIVATE
    ===================================================== */
    public void activate(Long id) {
        executeVoid(() ->
            ensureTrue(
                productDAO.updateActive(id, 1),
                "Không thể kích hoạt sản phẩm"
            ),
            "Lỗi kích hoạt sản phẩm"
        );
    }

    public void deactivate(Long id) {
        executeVoid(() ->
            ensureTrue(
                productDAO.updateActive(id, 0),
                "Không thể ngừng bán sản phẩm"
            ),
            "Lỗi ngừng bán sản phẩm"
        );
    }

    /* =====================================================
       READ ONLY
    ===================================================== */
    public ProductResponseDTO getById(Long id) {
        return executeReadOnly(() -> {
            ProductResponseDTO dto = productDAO.findById(id);
            ensureTrue(dto != null, "Sản phẩm không tồn tại");
            return dto;
        });
    }

    public List<ProductResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
            productDAO.findAll(page, size)
        );
    }

    public List<ProductResponseDTO> searchAndFilter(
            String keyword, int page, int size) {

        return executeReadOnly(() ->
            productDAO.searchAndFilter(keyword, page, size)
        );
    }

    public long countSearchAndFilter(String keyword) {
        return executeReadOnly(() ->
            productDAO.countSearchAndFilter(keyword)
        );
    }

    public Object[] countProductSaleStatus() {
        return executeReadOnly(() ->
            productDAO.countProductSaleStatus()
        );
    }

    /* =====================================================
       SUGGEST PRODUCT
    ===================================================== */
    public List<ProductResponseDTO> searchSkuOrBarcode(String keyword) {
        return executeReadOnly(() -> {
            if (keyword == null || keyword.isBlank())
                return List.of();
            return productDAO.searchSkuOrBarcodeWithInventory(keyword);
        });
    }

    /* =====================================================
       FIND BY SUPPLIER
    ===================================================== */
    public List<ProductResponseDTO> getAllBySupplierId(Long supplierId) {

        ensureTrue(supplierId != null, "Supplier ID không hợp lệ");

        return executeReadOnly(() ->
            productDAO.findAllBySupplierId(supplierId)
        );
    }

    /* =====================================================
       VALIDATION
    ===================================================== */
    private void validateCreateRequest(ProductRequestDTO dto) {

        ensureTrue(dto != null, "Dữ liệu gửi lên không hợp lệ");

        ensureTrue(
            dto.getProductName() != null && !dto.getProductName().isBlank(),
            "Tên sản phẩm không được để trống"
        );

        ensureTrue(
            dto.getPrice() != null
                && dto.getPrice().compareTo(BigDecimal.ZERO) > 0,
            "Giá bán không hợp lệ"
        );

        ensureTrue(
            dto.getCost() != null
                && dto.getCost().compareTo(BigDecimal.ZERO) >= 0,
            "Giá vốn không hợp lệ"
        );

        ensureTrue(
            dto.getCost().compareTo(dto.getPrice()) <= 0,
            "Giá vốn không được lớn hơn giá bán"
        );
    }
}