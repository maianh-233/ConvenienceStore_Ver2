package com.conveniencestore.bus;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.InventoryExportItemRequestDTO;
import com.conveniencestore.DTO.InventoryExportItemResponseDTO;
import com.conveniencestore.dao.InventoryExportDAO;
import com.conveniencestore.dao.InventoryExportItemDAO;
import com.conveniencestore.dao.ProductDAO;
import com.conveniencestore.entity.InventoryExportItem;
import com.conveniencestore.mapper.InventoryExportItemMapper;

public class InventoryExportItemBUS extends BaseBUS {

    private final InventoryExportItemDAO exportItemDAO = new InventoryExportItemDAO();
    private final InventoryExportDAO exportDAO = new InventoryExportDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void injectSession(Session session) {
        exportItemDAO  .setSession(session);
        exportDAO  .setSession(session);
        productDAO .setSession(session);
    }




    /* ================= DELETE ================= */

    public void delete(Long itemId) {
        executeVoid(() -> {
            boolean deleted = exportItemDAO.delete(itemId);
            ensureTrue(deleted, "Xóa chi tiết phiếu xuất thất bại");
        }, "Lỗi xóa chi tiết phiếu xuất");
    }

    /* ================= DELETE ALL BY EXPORT ================= */

    public void deleteByExport(Long exportId) {
        executeVoid(() -> {
            exportItemDAO.deleteByExportId(exportId);
        }, "Xóa danh sách chi tiết phiếu xuất thất bại");
    }

    /* ================= FIND ================= */

    public InventoryExportItemResponseDTO findById(Long id) {
        return executeReadOnly(() -> {

            InventoryExportItem item = exportItemDAO.findById(id);
            ensureTrue(item != null, "Không tìm thấy chi tiết phiếu xuất");

            return InventoryExportItemMapper.toResponseDTO(item);
        });
    }

    public List<InventoryExportItemResponseDTO> findByExport(Long exportId) {
        return executeReadOnly(() ->
            exportItemDAO.findByExportId(exportId)
                    .stream()
                    .map(InventoryExportItemMapper::toResponseDTO)
                    .collect(Collectors.toList())
        );
    }

    public List<InventoryExportItemRequestDTO> findByExportReturnRequest(Long exportId) {
        return executeReadOnly(() ->
            exportItemDAO.findByExportId(exportId)
                    .stream()
                    .map(InventoryExportItemMapper::toRequestDTO)
                    .collect(Collectors.toList())
        );
    }

    public List<InventoryExportItemResponseDTO> findByProduct(Long productId) {
        return executeReadOnly(() ->
            exportItemDAO.findByProductId(productId)
                    .stream()
                    .map(InventoryExportItemMapper::toResponseDTO)
                    .collect(Collectors.toList())
        );
    }

    public List<InventoryExportItemResponseDTO> findAll(int page, int size) {
        return executeReadOnly(() ->
            exportItemDAO.findAll(page, size)
                    .stream()
                    .map(InventoryExportItemMapper::toResponseDTO)
                    .collect(Collectors.toList())
        );
    }

    /* ================= COUNT ================= */

    public long countByExport(Long exportId) {
        return executeReadOnly(() ->
            exportItemDAO.countByExportId(exportId)
        );
    }

    public long countByProduct(Long productId) {
        return executeReadOnly(() ->
            exportItemDAO.countByProductId(productId)
        );
    }

    /* ================= SUM ================= */

    public long sumQuantityByExport(Long exportId) {
        return executeReadOnly(() ->
            exportItemDAO.sumQuantityByExport(exportId)
        );
    }

    public long sumQuantityByProduct(Long productId) {
        return executeReadOnly(() ->
            exportItemDAO.sumQuantityExportedByProduct(productId)
        );
    }

    private static class InventoryExportItemResquestDTO {

        public InventoryExportItemResquestDTO() {
        }
    }
}