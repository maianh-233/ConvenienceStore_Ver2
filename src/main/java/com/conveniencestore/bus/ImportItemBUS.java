package com.conveniencestore.bus;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.ImportItemRequestDTO;
import com.conveniencestore.DTO.ImportItemResponseDTO;
import com.conveniencestore.dao.ImportDAO;
import com.conveniencestore.dao.ImportItemDAO;
import com.conveniencestore.entity.Import;
import com.conveniencestore.mapper.ImportItemMapper;

public class ImportItemBUS extends BaseBUS {

    private final ImportItemDAO importItemDAO = new ImportItemDAO();
    private final ImportDAO importDAO = new ImportDAO();

    /* =====================================================
       SESSION INJECTION
    ===================================================== */

    @Override
    protected void injectSession(Session session) {
        importItemDAO.setSession(session);
        importDAO.setSession(session);
    }



    /* =====================================================
       READ ONLY
    ===================================================== */

    public ImportItemResponseDTO getById(Long id) {
        return executeReadOnly(() ->
            ImportItemMapper.toResponseDTO(
                importItemDAO.findById(id)
            )
        );
    }

    public List<ImportItemResponseDTO> getByImport(Long importId) {
        return executeReadOnly(() ->
            importItemDAO.findByImportId(importId)
                    .stream()
                    .map(ImportItemMapper::toResponseDTO)
                    .collect(Collectors.toList())
        );
    }

    public List<ImportItemRequestDTO> getByImportReturnRequest(Long importId) {
        return executeReadOnly(() ->
            importItemDAO.findByImportId(importId)
                    .stream()
                    .map(ImportItemMapper::toRequestDTO)
                    .collect(Collectors.toList())
        );
    }

    public List<ImportItemResponseDTO> getByProduct(Long productId) {
        return executeReadOnly(() ->
            importItemDAO.findByProductId(productId)
                    .stream()
                    .map(ImportItemMapper::toResponseDTO)
                    .collect(Collectors.toList())
        );
    }

    public List<ImportItemResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
            importItemDAO.findAll(page, size)
                    .stream()
                    .map(ImportItemMapper::toResponseDTO)
                    .collect(Collectors.toList())
        );
    }

    /* =====================================================
       COUNT & STATISTICS
    ===================================================== */

    public long countByImport(Long importId) {
        return executeReadOnly(() ->
            importItemDAO.countByImportId(importId)
        );
    }

    public long countByProduct(Long productId) {
        return executeReadOnly(() ->
            importItemDAO.countByProductId(productId)
        );
    }

    public long sumQuantityByImport(Long importId) {
        return executeReadOnly(() ->
            importItemDAO.sumQuantityByImport(importId)
        );
    }

    public BigDecimal sumTotalPriceByImport(Long importId) {
        return executeReadOnly(() ->
            importItemDAO.sumTotalPriceByImport(importId)
        );
    }

    public long sumQuantityByProduct(Long productId) {
        return executeReadOnly(() ->
            importItemDAO.sumQuantityImportedByProduct(productId)
        );
    }

    public BigDecimal sumImportCostByProduct(Long productId) {
        return executeReadOnly(() ->
            importItemDAO.sumImportCostByProduct(productId)
        );
    }

    /* =====================================================
       DELETE ALL ITEMS OF IMPORT
    ===================================================== */

    public void deleteByImport(Long importId) {
        executeVoid(() -> {
            importItemDAO.deleteByImportId(importId);
            recalcImportTotal(importId);
        }, "Lỗi xóa toàn bộ chi tiết phiếu nhập");
    }

    /* =====================================================
       PRIVATE HELPER
    ===================================================== */

    private void recalcImportTotal(Long importId) {
        BigDecimal total = importItemDAO.sumTotalPriceByImport(importId);

        Import importRecord = importDAO.findById(importId);
        if (importRecord != null) {
            importRecord.setTotalAmount(total);
            importDAO.update(importRecord);
        }
    }
}