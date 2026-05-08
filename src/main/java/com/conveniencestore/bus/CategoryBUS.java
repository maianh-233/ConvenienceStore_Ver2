package com.conveniencestore.bus;

import com.conveniencestore.DTO.CategoryRequestDTO;
import com.conveniencestore.DTO.CategoryResponseDTO;
import com.conveniencestore.dao.CategoryDAO;
import com.conveniencestore.entity.Category;
import com.conveniencestore.mapper.CategoryMapper;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

public class CategoryBUS extends BaseBUS {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void injectSession(Session session) {
        categoryDAO.setSession(session);
        
    }

    /* ================= CREATE ================= */
    public CategoryResponseDTO create(CategoryRequestDTO dto) {
        return execute(() -> {

            ensureTrue(dto != null, "Dữ liệu không hợp lệ");
            ensureTrue(dto.getName() != null && !dto.getName().isBlank(),
                    "Tên Category không được trống");

            Category category = CategoryMapper.toEntity(dto);
            categoryDAO.insert(category);

            return CategoryMapper.toResponseDTO(categoryDAO.findById(category.getId()));

        }, "Lỗi khi tạo Category");
    }

    /* ================= UPDATE ================= */
    public CategoryResponseDTO update(CategoryRequestDTO dto) {
        return execute(() -> {

            ensureTrue(dto != null, "Dữ liệu không hợp lệ");

            Category category = categoryDAO.findById(dto.getId());
            ensureTrue(category != null, "Category không tồn tại");

            ensureTrue(dto.getName() != null && !dto.getName().isBlank(),
                    "Tên Category không được trống");

            category.setName(dto.getName());
            category.setDescription(dto.getDescription());

            categoryDAO.update(category);
            return CategoryMapper.toResponseDTO(category);

        }, "Lỗi khi cập nhật Category");
    }

    /* ================= SOFT DELETE ================= */
    public void softDelete(Long id) {
        executeVoid(() -> {
            ensureTrue(
                categoryDAO.softDelete(id),
                "Không thể xóa Category"
            );
        }, "Lỗi khi xóa Category");
    }

    /* ================= RESTORE ================= */
    public void restore(Long id) {
        executeVoid(() -> {
            ensureTrue(
                categoryDAO.restore(id),
                "Không thể khôi phục Category"
            );
        }, "Lỗi khi khôi phục Category");
    }

    /* ================= GET BY ID ================= */
    public CategoryResponseDTO getById(Long id) {
        return executeReadOnly(() -> {

            Category category = categoryDAO.findById(id);
            ensureTrue(category != null, "Category không tồn tại");

            return CategoryMapper.toResponseDTO(category);
        });
    }

    /* ================= GET ALL ================= */
    public List<CategoryResponseDTO> getAll() {
        return executeReadOnly(() ->
            categoryDAO.findAll()
                .stream()
                .map(CategoryMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================= PAGINATION ================= */
    public List<CategoryResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
            categoryDAO.findAll(page, size)
                .stream()
                .map(CategoryMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================= SEARCH ================= */
    public List<CategoryResponseDTO> search(String keyword, int page, int size) {
        return executeReadOnly(() ->
            categoryDAO.searchAndFilter(keyword, page, size)
                .stream()
                .map(CategoryMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================= COUNT ================= */
    public int getTotalPages(int size) {
        return executeReadOnly(() -> {
            long total = categoryDAO.countSearchAndFilter(null);
            return (int) Math.ceil((double) total / size);
        });
    }

    public int getTotalPagesSearch(String keyword, int size) {
        return executeReadOnly(() -> {
            long total = categoryDAO.countSearchAndFilter(keyword);
            return (int) Math.ceil((double) total / size);
        });
    }
}