package com.conveniencestore.bus;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.UnitRequestDTO;
import com.conveniencestore.DTO.UnitResponseDTO;
import com.conveniencestore.dao.UnitDAO;
import com.conveniencestore.entity.Unit;
import com.conveniencestore.mapper.UnitMapper;

public class UnitBUS extends BaseBUS {

    private final UnitDAO unitDAO;

    @Override
    protected void injectSession(Session session) {
        unitDAO .setSession(session);
    }

    public UnitBUS() {
        this.unitDAO = new UnitDAO();
    }

    /* =====================================================
       CREATE
    ===================================================== */

    public UnitResponseDTO create(UnitRequestDTO dto) {
        return execute(() -> {

            ensureTrue(dto != null, "Dữ liệu không hợp lệ");
            ensureTrue(dto.getName() != null && !dto.getName().trim().isEmpty(),
                    "Tên đơn vị không được để trống");

            Unit existed = unitDAO.findByName(dto.getName().trim());
            ensureTrue(existed == null, "Tên đơn vị đã tồn tại");

            Unit unit = UnitMapper.toEntity(dto);
            unitDAO.insert(unit);

            return UnitMapper.toResponseDTO(unitDAO.findById(unit.getId()));

        }, "Không thể tạo Unit");
    }

    /* =====================================================
       UPDATE
    ===================================================== */

    public UnitResponseDTO update(UnitRequestDTO dto) {
        return execute(() -> {

            Unit unit = getUnitOrThrow(dto.getId());

            unit.setName(dto.getName());
            unit.setDescription(dto.getDescription());

            Unit updated = unitDAO.update(unit);
            return UnitMapper.toResponseDTO(updated);

        }, "Không thể cập nhật Unit");
    }

    /* =====================================================
       SOFT DELETE / RESTORE
    ===================================================== */

    public void softDelete(Long id) {
        executeVoid(() ->
                ensureTrue(unitDAO.softDelete(id), "Unit không tồn tại"),
                "Không thể xóa Unit"
        );
    }

    public void restore(Long id) {
        executeVoid(() ->
                ensureTrue(unitDAO.restore(id), "Unit không tồn tại"),
                "Không thể khôi phục Unit"
        );
    }

    /* =====================================================
       GET BY ID
    ===================================================== */

    public UnitResponseDTO getById(Long id) {
        return executeReadOnly(() ->
                UnitMapper.toResponseDTO(getUnitOrThrow(id))
        );
    }

    /* =====================================================
       GET ALL
    ===================================================== */

    public List<UnitResponseDTO> getAll() {
        return executeReadOnly(() ->
                mapList(unitDAO.findAll())
        );
    }

    public List<UnitResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
                mapList(unitDAO.findAll(page, size))
        );
    }

    /* =====================================================
       SEARCH + PAGINATION
    ===================================================== */

    public List<UnitResponseDTO> search(String keyword, int page, int size) {
        return executeReadOnly(() ->
                mapList(unitDAO.searchAndFilter(keyword, page, size))
        );
    }

    public int getTotalPages(int size) {
        return executeReadOnly(() -> {
            long total = unitDAO.countSearchAndFilter(null);
            return calcTotalPages(total, size);
        });
    }

    public int getTotalPagesSearch(String keyword, int size) {
        return executeReadOnly(() -> {
            long total = unitDAO.countSearchAndFilter(keyword);
            return calcTotalPages(total, size);
        });
    }

    /* =====================================================
       ENTITY LOADER
    ===================================================== */

    private Unit getUnitOrThrow(Long id) {
        Unit unit = unitDAO.findById(id);
        if (unit == null)
            throw new RuntimeException("Unit không tồn tại");
        return unit;
    }

    /* =====================================================
       COMMON UTILS
    ===================================================== */

    private List<UnitResponseDTO> mapList(List<Unit> units) {
        return units.stream()
                .map(UnitMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    private int calcTotalPages(long total, int size) {
        return (int) Math.ceil((double) total / size);
    }
}