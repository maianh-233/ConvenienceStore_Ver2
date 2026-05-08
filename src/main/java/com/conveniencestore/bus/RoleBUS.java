package com.conveniencestore.bus;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.RoleRequestDTO;
import com.conveniencestore.DTO.RoleResponseDTO;
import com.conveniencestore.dao.RoleDAO;
import com.conveniencestore.entity.Role;
import com.conveniencestore.mapper.RoleMapper;


public class RoleBUS extends BaseBUS {

    private final RoleDAO roleDAO = new RoleDAO();

    @Override
    protected void injectSession(Session session) {
        roleDAO.setSession(session);
    }

    /* ================= CREATE ================= */
    public RoleResponseDTO create(RoleRequestDTO dto) {
        return execute(() -> {
            ensureTrue(dto != null, "Dữ liệu không hợp lệ");
            ensureTrue(dto.getName() != null && !dto.getName().isBlank(),
                    "Tên role không được để trống");

            // kiểm tra trùng tên
            Role existing = roleDAO.findByName(dto.getName());
            ensureTrue(existing == null, "Tên role đã tồn tại");

            Role role = RoleMapper.toEntity(dto);
            role.setIsActive(1);
            roleDAO.insert(role);

            return RoleMapper.toResponseDTO(roleDAO.findById(role.getId()));
        }, "Lỗi khi tạo role");
    }

    /* ================= UPDATE ================= */
    public RoleResponseDTO update(RoleRequestDTO dto) {
        return execute(() -> {
            ensureTrue(dto != null && dto.getId() != null, "Dữ liệu không hợp lệ");

            Role role = roleDAO.findById(dto.getId());
            ensureTrue(role != null, "Role không tồn tại");

            if (dto.getName() != null && !dto.getName().isBlank()) {
                Role other = roleDAO.findByName(dto.getName());
                if (other != null && !other.getId().equals(role.getId())) {
                    throw new RuntimeException("Tên role đã tồn tại");
                }
                role.setName(dto.getName());
            }

            roleDAO.update(role);
            return RoleMapper.toResponseDTO(role);
        }, "Lỗi khi cập nhật role");
    }

    /* ================= SOFT DELETE ================= */
    public void delete(Long id) {
        executeVoid(() -> {
            ensureTrue(roleDAO.delete(id), "Role không tồn tại");
        }, "Lỗi khi xóa role");
    }

    /* ================= RESTORE ================= */
    public void restore(Long id) {
        executeVoid(() -> {
            ensureTrue(roleDAO.restore(id), "Role không tồn tại");
        }, "Lỗi khi khôi phục role");
    }

    /* ================= FIND ================= */
    public RoleResponseDTO getById(Long id) {
        return executeReadOnly(() -> {
            Role r = roleDAO.findById(id);
            ensureTrue(r != null, "Role không tồn tại");
            return RoleMapper.toResponseDTO(r);
        });
    }

    /* ================= GET ALL ================= */
    public List<RoleResponseDTO> getAll() {
        return executeReadOnly(() ->
            roleDAO.findAll()
                   .stream()
                   .map(RoleMapper::toResponseDTO)
                   .collect(Collectors.toList())
        );
    }

    /* ================= SEARCH ================= */
    public List<RoleResponseDTO> search(String keyword) {
        return executeReadOnly(() ->
            roleDAO.search(keyword)
                   .stream()
                   .map(RoleMapper::toResponseDTO)
                   .collect(Collectors.toList())
        );
    }

    /* ================= COUNT / PAGINATION ================= */
    public long count() {
        return executeReadOnly(() -> roleDAO.count());
    }

    public int getTotalPages(int size) {
        return executeReadOnly(() -> {
            long total = roleDAO.count();
            return (int) Math.ceil((double) total / size);
        });
    }

    public int getTotalPagesSearch(String keyword, int size) {
        return executeReadOnly(() -> {
            long total = roleDAO.search(keyword).size();
            return (int) Math.ceil((double) total / size);
        });
    }
}
