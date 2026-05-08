package com.conveniencestore.bus;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import com.conveniencestore.DTO.SupplierRequestDTO;
import com.conveniencestore.DTO.SupplierResponseDTO;
import com.conveniencestore.dao.SupplierDAO;
import com.conveniencestore.entity.Supplier;
import com.conveniencestore.mapper.SupplierMapper;
import com.conveniencestore.util.ValidationUtil;
import org.hibernate.Session;

public class SupplierBUS extends BaseBUS {

    private final SupplierDAO supplierDAO = new SupplierDAO();
    
    @Override
    protected void injectSession(Session session) {
        supplierDAO .setSession(session);
    }

    /* ================== CREATE ================== */
    public SupplierResponseDTO create(SupplierRequestDTO dto) {
        return execute(() -> {

            validateCreate(dto);

            Supplier supplier = SupplierMapper.toEntity(dto);
            supplierDAO.insert(supplier);

            return SupplierMapper.toResponseDTO(supplierDAO.findById(supplier.getId()));

        }, "Lỗi khi tạo Supplier");
    }

    /* ================== UPDATE ================== */
    public SupplierResponseDTO update(SupplierRequestDTO dto) {
        return execute(() -> {

            Supplier supplier = supplierDAO.findById(dto.getId());
            ensureTrue(supplier != null, "Supplier không tồn tại");

            validateUpdate(supplier, dto);

            supplier.setName(dto.getName());
            supplier.setEmail(dto.getEmail());
            supplier.setPhone(dto.getPhone());
            supplier.setAddress(dto.getAddress());
            supplier.setNote(dto.getNote());

            supplierDAO.update(supplier);

            return SupplierMapper.toResponseDTO(supplier);

        }, "Lỗi khi cập nhật Supplier");
    }

    /* ================== SOFT DELETE ================== */
    public void softDelete(Long id) {
        executeVoid(() -> {
            ensureTrue(
                supplierDAO.softDelete(id),
                "Không thể xóa Supplier"
            );
        }, "Lỗi khi xóa Supplier");
    }

    /* ================== RESTORE ================== */
    public void restore(Long id) {
        executeVoid(() -> {
            ensureTrue(
                supplierDAO.restore(id),
                "Không thể khôi phục Supplier"
            );
        }, "Lỗi khi khôi phục Supplier");
    }

    /* ================== GET BY ID ================== */
    public SupplierResponseDTO getById(Long id) {
        return executeReadOnly(() -> {

            Supplier supplier = supplierDAO.findById(id);
            ensureTrue(supplier != null, "Supplier không tồn tại");

            return SupplierMapper.toResponseDTO(supplier);
        });
    }

    /* ================== GET ALL ================== */
    public List<SupplierResponseDTO> getAll() {
        return executeReadOnly(() ->
            supplierDAO.findAll()
                .stream()
                .map(SupplierMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================== PAGINATION ================== */
    public List<SupplierResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
            supplierDAO.findAll(page, size)
                .stream()
                .map(SupplierMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================== SEARCH ================== */
    public List<SupplierResponseDTO> search(String keyword, int page, int size) {
        return executeReadOnly(() ->
            supplierDAO.searchAndFilter(keyword, page, size)
                .stream()
                .map(SupplierMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================== PAGINATION META ================== */
    public int getTotalPages(int size) {
        return executeReadOnly(() -> {
            long total = supplierDAO.countSearchAndFilter(null);
            return (int) Math.ceil((double) total / size);
        });
    }

    public int getTotalPagesSearch(String keyword, int size) {
        return executeReadOnly(() -> {
            long total = supplierDAO.countSearchAndFilter(keyword);
            return (int) Math.ceil((double) total / size);
        });
    }

    /* ================== VALIDATION ================== */
    private void validateCreate(SupplierRequestDTO dto) {

        ensureTrue(
            ValidationUtil.isValidEmail(dto.getEmail()),
            "Mail không hợp lệ"
        );
        ensureFalse(
            supplierDAO.existsByEmail(dto.getEmail()),
            "Mail đã có người sử dụng"
        );

        ensureTrue(
            ValidationUtil.isValidPhoneVN(dto.getPhone()),
            "Số điện thoại không hợp lệ"
        );
        ensureFalse(
            supplierDAO.existsByPhone(dto.getPhone()),
            "Số điện thoại đã có người sử dụng"
        );
    }

    private void validateUpdate(Supplier supplier, SupplierRequestDTO dto) {

        if (!Objects.equals(supplier.getEmail(), dto.getEmail())) {
            ensureTrue(
                ValidationUtil.isValidEmail(dto.getEmail()),
                "Mail không hợp lệ"
            );
            ensureFalse(
                supplierDAO.existsByEmail(dto.getEmail()),
                "Mail đã có người sử dụng"
            );
        }

        if (!Objects.equals(supplier.getPhone(), dto.getPhone())) {
            ensureTrue(
                ValidationUtil.isValidPhoneVN(dto.getPhone()),
                "Số điện thoại không hợp lệ"
            );
            ensureFalse(
                supplierDAO.existsByPhone(dto.getPhone()),
                "Số điện thoại đã có người sử dụng"
            );
        }
    }
}