package com.conveniencestore.bus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

import org.hibernate.Session;

import java.util.UUID;

import com.conveniencestore.DTO.InventoryExportItemRequestDTO;
import com.conveniencestore.DTO.InventoryExportRequestDTO;
import com.conveniencestore.DTO.InventoryExportResponseDTO;
import com.conveniencestore.constant.ExportStatus;
import com.conveniencestore.constant.ExportType;
import com.conveniencestore.dao.InventoryDAO;
import com.conveniencestore.dao.InventoryExportDAO;
import com.conveniencestore.dao.InventoryExportItemDAO;
import com.conveniencestore.dao.UserDAO;
import com.conveniencestore.entity.InventoryExport;
import com.conveniencestore.entity.InventoryExportItem;
import com.conveniencestore.entity.Product;
import com.conveniencestore.entity.User;
import com.conveniencestore.mapper.InventoryExportMapper;

public class InventoryExportBUS extends BaseBUS {

    private final InventoryExportDAO exportDAO = new InventoryExportDAO();
    private final UserDAO userDAO = new UserDAO();
    private final InventoryExportItemDAO exportitemDAO = new InventoryExportItemDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    @Override
    protected void injectSession(Session session) {
        exportDAO.setSession(session);
        userDAO.setSession(session);
        exportitemDAO.setSession(session);
        inventoryDAO.setSession(session);
    }

    public InventoryExportResponseDTO approveExport(
            Long id,
            List<InventoryExportItemRequestDTO> itemDtos,
            ExportStatus newStatus,
            Long userId) {

        String message = (newStatus == ExportStatus.SUCCESS)
                ? "Duyệt phiếu xuất thất bại"
                : "Hủy phiếu xuất thất bại";

        return execute(() -> {

            ensureTrue(id != null, "ID không hợp lệ");

            InventoryExport exportEntity = exportDAO.findById(id);
            ensureTrue(exportEntity != null, "Phiếu xuất không tồn tại");

            ExportStatus currentStatus = exportEntity.getStatus();

    
            ensureTrue(currentStatus == ExportStatus.PENDING,
                    "Phiếu xuất đã được xử lý");

            if (newStatus == ExportStatus.SUCCESS) {

                ensureTrue(itemDtos != null && !itemDtos.isEmpty(),
                        "Danh sách sản phẩm trống");

                for (InventoryExportItemRequestDTO itemDto : itemDtos) {

                    int updated = inventoryDAO.updateQuantityAtomic(
                            itemDto.getProductId(),
                            -itemDto.getQuantity()
                    );

                    ensureTrue(updated == 1,
                            "Không đủ tồn kho cho sản phẩm id "
                                    + itemDto.getProductId());
                }
            }

            // CANCELLED → KHÔNG ĐỤNG INVENTORY

            ensureTrue(
                    exportDAO.updateStatusAndApproveBy(id, newStatus, userId),
                    "Không thể cập nhật trạng thái phiếu xuất");

            return InventoryExportMapper.toResponseDTO(
                    exportDAO.findById(exportEntity.getId()));

        }, message);
    }

    /* ================= CREATE IMPORT ================= */
    public InventoryExportResponseDTO createExport(
            InventoryExportRequestDTO dto,
            List<InventoryExportItemRequestDTO> itemDtos) {
        return execute(() -> {

            ensureTrue(dto != null, "Dữ liệu phiếu xuất không hợp lệ");

            ensureTrue(itemDtos != null && !itemDtos.isEmpty(), "Phiếu xuất phải có ít nhất một sản phẩm");

            if (dto.getCode() == null || dto.getCode().isBlank()) {

                dto.setCode(generateExportNumber());
            }

            /* ---------- MAP & INSERT IMPORT ---------- */
            InventoryExport exportEntity = InventoryExportMapper.toEntity(dto);

            // set staff
            if (dto.getCreatedById() != null) {
                User staff = userDAO.findById(dto.getCreatedById());
                exportEntity.setCreatedBy(staff);
            }

            exportDAO.insert(exportEntity);

            /* ---------- HANDLE IMPORT ITEMS & INVENTORY ---------- */
            List<InventoryExportItem> items = new ArrayList<>();

            for (InventoryExportItemRequestDTO itemDto : itemDtos) {

                ensureTrue(itemDto.getProductId() != null,
                        "Sản phẩm không hợp lệ");

                ensureTrue(itemDto.getQuantity() > 0,
                        "Số lượng nhập phải > 0");

                InventoryExportItem item = new InventoryExportItem();

                item.setExport(exportEntity);

                item.setQuantity(itemDto.getQuantity());

                item.setNote(itemDto.getNote());

                // set product
                Product product = new Product();
                product.setId(itemDto.getProductId());
                item.setProduct(product);

                items.add(item);
            }

            exportitemDAO.insertBatch(items);
            // Fetch dữ liệu cần thiết TRƯỚC KHI kết thúc action để đảm bảo session còn mở
            InventoryExport finalEntity = exportDAO.findById(exportEntity.getId());

            /* ---------- RETURN RESPONSE ---------- */
            return InventoryExportMapper.toResponseDTO(finalEntity);

        }, "Tạo phiếu xuất thất bại");
    }

    /* ================= SOFT DELETE ================= */

    public void delete(Long id) {
        executeVoid(() -> {

            ensureTrue(exportDAO.softDelete(id),
                    "Xóa phiếu xuất thất bại");

        }, "Xóa phiếu xuất thất bại");
    }

    /* ================= RESTORE ================= */

    public void restore(Long id) {
        executeVoid(() -> {

            ensureTrue(exportDAO.restore(id),
                    "Khôi phục phiếu xuất thất bại");

        }, "Khôi phục phiếu xuất thất bại");
    }

    /* ================= FIND BY ID ================= */

    public InventoryExportResponseDTO findById(Long id) {
        return executeReadOnly(() -> {

            InventoryExport export = exportDAO.findById(id);
            ensureTrue(export != null, "Không tìm thấy phiếu xuất");

            return InventoryExportMapper.toResponseDTO(export);
        });
    }

    /* ================= FIND BY CODE ================= */

    public InventoryExportResponseDTO findByCode(String code) {
        return executeReadOnly(() -> {

            InventoryExport export = exportDAO.findByCode(code);
            ensureTrue(export != null, "Không tìm thấy phiếu xuất");

            return InventoryExportMapper.toResponseDTO(export);
        });
    }

    /* ================= FIND LIST ================= */

    public List<InventoryExportResponseDTO> findAll(int page, int size) {
        return executeReadOnly(() -> exportDAO.findAll(page, size)
                .stream()
                .map(InventoryExportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<InventoryExportResponseDTO> findByType(
            ExportType type, int page, int size) {

        return executeReadOnly(() -> exportDAO.findByType(type, page, size)
                .stream()
                .map(InventoryExportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<InventoryExportResponseDTO> findByStatus(
            ExportStatus status, int page, int size) {

        return executeReadOnly(() -> exportDAO.findByStatus(status, page, size)
                .stream()
                .map(InventoryExportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<InventoryExportResponseDTO> findByCreatedBy(
            Long userId, int page, int size) {

        return executeReadOnly(() -> exportDAO.findByCreatedBy(userId, page, size)
                .stream()
                .map(InventoryExportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    public List<InventoryExportResponseDTO> findByDateRange(
            LocalDateTime start, LocalDateTime end,
            int page, int size) {

        ensureFalse(start != null && end != null && start.isAfter(end),
                "Khoảng thời gian không hợp lệ");

        return executeReadOnly(() -> exportDAO.findByDateRange(start, end, page, size)
                .stream()
                .map(InventoryExportMapper::toResponseDTO)
                .collect(Collectors.toList()));
    }

    /* ================= SEARCH + FILTER ================= */

    public List<InventoryExportResponseDTO> findList(
            String keyword,
            ExportType type,
            ExportStatus status,
            Long createdById,
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size) {

        return executeReadOnly(() -> exportDAO.findList(
                keyword,
                type,
                status,
                createdById,
                startDate,
                endDate,
                page,
                size).stream()
                .map(InventoryExportMapper::toResponseDTO)
                .toList());
    }

    public long countList(
            String keyword,
            ExportType type,
            ExportStatus status,
            Long createdById,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        return executeReadOnly(() -> exportDAO.countList(
                keyword,
                type,
                status,
                createdById,
                startDate,
                endDate));
    }

    /* ================= COUNT ================= */

    public long countByStatus(ExportStatus status) {
        return executeReadOnly(() -> exportDAO.countByStatus(status));
    }

    public long countByType(ExportType type) {
        return executeReadOnly(() -> exportDAO.countByType(type));
    }

    /* ================= INVENTORY EXPORT NUMBER ================= */

    public String generateExportNumber() {
        return "ORD-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}