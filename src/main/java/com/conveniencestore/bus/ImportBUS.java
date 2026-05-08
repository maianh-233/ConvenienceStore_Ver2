package com.conveniencestore.bus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.ArrayList;
import org.hibernate.Session;
import com.conveniencestore.DTO.ImportItemRequestDTO;
import com.conveniencestore.DTO.ImportRequestDTO;
import com.conveniencestore.DTO.ImportResponseDTO;
import com.conveniencestore.constant.ImportStatus;
import com.conveniencestore.dao.ImportDAO;
import com.conveniencestore.dao.InventoryDAO;
import com.conveniencestore.dao.SupplierDAO;
import com.conveniencestore.entity.Import;
import com.conveniencestore.entity.ImportItem;
import com.conveniencestore.entity.Supplier;
import com.conveniencestore.entity.User;
import com.conveniencestore.mapper.ImportItemMapper;
import com.conveniencestore.mapper.ImportMapper;

import java.util.UUID;

import com.conveniencestore.dao.ImportItemDAO;
import com.conveniencestore.dao.UserDAO;
import com.conveniencestore.entity.Product;

public class ImportBUS extends BaseBUS {

    private final ImportDAO importDAO = new ImportDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final ImportItemDAO importItemDAO = new ImportItemDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void injectSession(Session session) {
        importDAO.setSession(session);
        inventoryDAO.setSession(session);
        importItemDAO.setSession(session);
        supplierDAO.setSession(session);
        userDAO.setSession(session);
    }

    /* ================= CREATE IMPORT ================= */
    public ImportResponseDTO createImport(
            ImportRequestDTO dto,
            List<ImportItemRequestDTO> itemDtos) {
        return execute(() -> {

            ensureTrue(dto != null, "Dữ liệu phiếu nhập không hợp lệ");

            ensureTrue(itemDtos != null && !itemDtos.isEmpty(), "Phiếu nhập phải có ít nhất một sản phẩm");

            if (dto.getImportNumber() == null || dto.getImportNumber().isBlank()) {

                dto.setImportNumber(generateImportNumber());
            }

            /* ---------- MAP & INSERT IMPORT ---------- */
            Import importEntity = new Import();
            importEntity = ImportMapper.toEntity(dto);


            // set supplier
            if (dto.getSupplierId() != null) {
                Supplier supplier = supplierDAO.findById(dto.getSupplierId());
                importEntity.setSupplier(supplier);
            }

            // set staff
            if (dto.getStaffId() != null) {
                User staff = userDAO.findById(dto.getStaffId());
                importEntity.setStaff(staff);
            }

            importDAO.insert(importEntity);

         
            List<ImportItem> items = new ArrayList<>();

            for (ImportItemRequestDTO itemDto : itemDtos) {

                ensureTrue(itemDto.getProductId() != null,
                        "Sản phẩm không hợp lệ");

                ensureTrue(itemDto.getQuantity() > 0,
                        "Số lượng nhập phải > 0");

                ImportItem item = new ImportItem();
                item = ImportItemMapper.toEntity(itemDto);
                item.setImportRecord(importEntity);

                // set product
                Product product = new Product();
                product.setId(itemDto.getProductId());

                item.setProduct(product);


                items.add(item);
            }

            importItemDAO.insertBatch(items);
            

            /* ---------- RETURN RESPONSE ---------- */
            return ImportMapper.toResponseDTO(importDAO.findById(importEntity.getId()));

        }, "Tạo phiếu nhập thất bại");
    }

    public ImportResponseDTO approveImport(
            Long id,
            List<ImportItemRequestDTO> itemDtos,
            ImportStatus newStatus,
            Long userId) {

        String message = (newStatus == ImportStatus.COMPLETED)
                ? "Duyệt phiếu thất bại"
                : "Hủy phiếu thất bại";

        return execute(() -> {

            ensureTrue(id != null, "ID không hợp lệ");

            Import importEntity = importDAO.findById(id);
            ensureTrue(importEntity != null, "Phiếu nhập không tồn tại");

            ImportStatus currentStatus = importEntity.getStatus();

            
            ensureTrue(currentStatus == ImportStatus.PENDING,
                    "Phiếu nhập đã được xử lý");

            if (newStatus == ImportStatus.COMPLETED) {

                ensureTrue(itemDtos != null && !itemDtos.isEmpty(),
                        "Danh sách sản phẩm trống");

                for (ImportItemRequestDTO itemDto : itemDtos) {

                    int updated = inventoryDAO.updateQuantityAtomic(
                            itemDto.getProductId(),
                            itemDto.getQuantity());

                    ensureTrue(updated == 1,
                            "Không thể cập nhật tồn kho cho sản phẩm id "
                                    + itemDto.getProductId());
                }
            }

            // CANCELLED → KHÔNG ĐỤNG INVENTORY

            ensureTrue(
                    importDAO.updateStatusAndApproveBy(id, newStatus, userId),
                    "Không thể cập nhật trạng thái");

            return ImportMapper.toResponseDTO(
                    importDAO.findById(id));

        }, message);
    }

    /* ================= SOFT DELETE ================= */

    public void deleteImport(Long id) {
        executeVoid(() -> {
            ensureTrue(importDAO.softDelete(id), "Phiếu nhập không tồn tại");
        }, "Xóa phiếu nhập thất bại");
    }

    /* ================= RESTORE ================= */

    public void restoreImport(Long id) {
        executeVoid(() -> {
            ensureTrue(importDAO.restore(id), "Phiếu nhập không tồn tại");
        }, "Khôi phục phiếu nhập thất bại");
    }



    /* ================= READ ONLY ================= */

    public ImportResponseDTO getById(Long id) {
        return executeReadOnly(() -> ImportMapper.toResponseDTO(importDAO.findById(id)));
    }

    public ImportResponseDTO getByImportNumber(String importNumber) {
        return executeReadOnly(() -> ImportMapper.toResponseDTO(importDAO.findByImportNumber(importNumber)));
    }

    public List<ImportResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() -> importDAO.findAll(page, size)
                .stream()
                .map(ImportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<ImportResponseDTO> getBySupplier(Long supplierId, int page, int size) {
        return executeReadOnly(() -> importDAO.findBySupplier(supplierId, page, size)
                .stream()
                .map(ImportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<ImportResponseDTO> getByStaff(Long staffId, int page, int size) {
        return executeReadOnly(() -> importDAO.findByStaff(staffId, page, size)
                .stream()
                .map(ImportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<ImportResponseDTO> getByStatus(ImportStatus status, int page, int size) {
        return executeReadOnly(() -> importDAO.findByStatus(status, page, size)
                .stream()
                .map(ImportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<ImportResponseDTO> getByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size) {
        return executeReadOnly(() -> importDAO.findByDateRange(startDate, endDate, page, size)
                .stream()
                .map(ImportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<ImportResponseDTO> searchAndFilter(
            String keyword,
            ImportStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size) {
        return executeReadOnly(() -> importDAO.searchAndFilter(
                keyword, status, startDate, endDate, page, size)
                .stream()
                .map(ImportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public long countSearchAndFilter(
            String keyword,
            ImportStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        return executeReadOnly(() -> importDAO.countSearchAndFilter(keyword, status, startDate, endDate));
    }

    /* ================= STATISTICS ================= */

    public long countByStatus(ImportStatus status) {
        return executeReadOnly(() -> importDAO.countByStatus(status));
    }

    public BigDecimal sumTotalByStatus(ImportStatus status) {
        return executeReadOnly(() -> importDAO.sumTotalAmountByStatus(status));
    }

    public BigDecimal sumTotalBySupplier(Long supplierId) {
        return executeReadOnly(() -> importDAO.sumTotalAmountBySupplier(supplierId));
    }

    /* ================= ADMIN ================= */

    public List<ImportResponseDTO> getAllIncludingDeleted(int page, int size) {
        return executeReadOnly(() -> importDAO.findAllIncludingDeleted(page, size)
                .stream()
                .map(ImportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    /* ================= IMPORT NUMBER ================= */

    public String generateImportNumber() {
        return "ORD-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}