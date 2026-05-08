package com.conveniencestore.bus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.PromotionRequestDTO;
import com.conveniencestore.DTO.PromotionResponseDTO;
import com.conveniencestore.constant.CustomerTier;
import com.conveniencestore.constant.PromotionType;
import com.conveniencestore.dao.PromotionDAO;
import com.conveniencestore.entity.Promotion;
import com.conveniencestore.mapper.PromotionMapper;

public class PromotionBUS extends BaseBUS {

    private final PromotionDAO promotionDAO = new PromotionDAO();

    @Override
    protected void injectSession(Session session) {
        promotionDAO .setSession(session);
    }

    /* ================= CREATE ================= */
    public PromotionResponseDTO create(PromotionRequestDTO dto) {
        return execute(() -> {

            validatePromotion(dto, true);

            ensureTrue(
                promotionDAO.findByCode(dto.getCode()) == null,
                "Mã khuyến mãi đã tồn tại"
            );

            Promotion p = PromotionMapper.toEntity(dto);
            p.setIsActive(1);
            p.setCreatedAt(LocalDateTime.now());

            promotionDAO.insert(p);
            return PromotionMapper.toResponseDTO(promotionDAO.findById(p.getId()));

        }, "Lỗi khi tạo Promotion");
    }

    /* ================= UPDATE ================= */
    public PromotionResponseDTO update(PromotionRequestDTO dto) {
        return execute(() -> {

            validatePromotion(dto, false);

            Promotion p = promotionDAO.findById(dto.getId());
            ensureTrue(p != null, "Promotion không tồn tại");

            p.setName(dto.getName().trim());
            p.setNote(dto.getNote());
            p.setValue(dto.getValue());
            p.setType(dto.getType());
            p.setCustomerTier(dto.getCustomerTier());
            p.setMinOrderAmount(dto.getMinOrderAmount());
            p.setMaxUses(dto.getMaxUses());
            p.setStartAt(dto.getStartAt());
            p.setEndAt(dto.getEndAt());
            p.setUpdatedAt(LocalDateTime.now());

            promotionDAO.update(p);
            return PromotionMapper.toResponseDTO(p);

        }, "Lỗi khi cập nhật Promotion");
    }

    /* ================= ACTIVATE / DEACTIVATE ================= */
    public void activate(Long id) {
        executeVoid(() -> {
            ensureTrue(
                promotionDAO.activate(id),
                "Không thể kích hoạt Promotion"
            );
        }, "Lỗi khi kích hoạt Promotion");
    }

    public void deactivate(Long id) {
        executeVoid(() -> {
            ensureTrue(
                promotionDAO.deactivate(id),
                "Không thể vô hiệu hóa Promotion"
            );
        }, "Lỗi khi vô hiệu hóa Promotion");
    }

    /* ================= GET ================= */
    public PromotionResponseDTO getById(Long id) {
        return executeReadOnly(() -> {

            Promotion p = promotionDAO.findById(id);
            ensureTrue(p != null, "Promotion không tồn tại");

            return PromotionMapper.toResponseDTO(p);
        });
    }

    /* ================= LIST ================= */
    public List<PromotionResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
            promotionDAO.findAll(page, size)
                .stream()
                .map(PromotionMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    public List<PromotionResponseDTO> getAllIncludingInactive(int page, int size) {
        return executeReadOnly(() ->
            promotionDAO.findAllIncludingInactive(page, size)
                .stream()
                .map(PromotionMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================= SEARCH ================= */
    public List<PromotionResponseDTO> searchAndFilter(
            String keyword,
            PromotionType type,
            CustomerTier tier,
            int page,
            int size) {

        return executeReadOnly(() ->
            promotionDAO.searchAndFilter(keyword, type, tier, page, size)
                .stream()
                .map(PromotionMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================= PAGINATION ================= */
    public int getTotalPages(int size) {
        return executeReadOnly(() -> {
            long total = promotionDAO.countAll();
            return (int) Math.ceil((double) total / size);
        });
    }

    public int getTotalPagesSearch(
            String keyword,
            PromotionType type,
            CustomerTier tier,
            int size) {

        return executeReadOnly(() -> {
            long total = promotionDAO.countSearchAndFilter(keyword, type, tier);
            return (int) Math.ceil((double) total / size);
        });
    }

    /* ================= STATISTIC ================= */
    public long[] countPromotionStatus() {
        return executeReadOnly(() -> {

            Object[] result =
                promotionDAO.countPromotionStatus(LocalDateTime.now());

            long active   = result[0] != null ? (Long) result[0] : 0L;
            long inactive = result[1] != null ? (Long) result[1] : 0L;

            return new long[]{ active, inactive };
        });
    }

    /* ================= SYNC PROMOTION STATUS ================= */
    public int syncExpiredPromotions() {
        return execute(() ->
            promotionDAO.deactivateExpiredOrUsedUp(LocalDateTime.now()),
            "Lỗi khi đồng bộ trạng thái Promotion"
        );
    }

    /* ================= PROMOTION FOR SALE ================= */
    public List<PromotionResponseDTO> getValidPromotionsForSale(CustomerTier tier) {
        return executeReadOnly(() ->
            promotionDAO
                .findValidPromotionsByCustomerTier(tier, LocalDateTime.now())
                .stream()
                .map(PromotionMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    /* ================= VALIDATION ================= */
    private void validatePromotion(PromotionRequestDTO dto, boolean isCreate) {

        ensureTrue(dto != null, "Dữ liệu không hợp lệ");

        ensureTrue(
            dto.getName() != null && !dto.getName().isBlank(),
            "Tên không được trống"
        );

        ensureTrue(
            dto.getValue() != null
                && dto.getValue().compareTo(BigDecimal.ZERO) > 0,
            "Giá trị không hợp lệ"
        );

        if (dto.getType() == PromotionType.PERCENT) {
            ensureTrue(
                dto.getValue().compareTo(BigDecimal.valueOf(100)) <= 0,
                "Phần trăm không vượt quá 100"
            );
        }

        ensureTrue(
            dto.getStartAt() != null
                && dto.getEndAt() != null
                && dto.getStartAt().isBefore(dto.getEndAt()),
            "Thời gian không hợp lệ"
        );

        if (isCreate) {
            ensureTrue(
                !dto.getEndAt().isBefore(LocalDateTime.now()),
                "Khuyến mãi đã hết hạn"
            );
        }

        ensureTrue(
            dto.getCustomerTier() != null,
            "Hạng khách không hợp lệ"
        );
    }
    
    /**
     * Trừ 1 lượt sử dụng của Promotion
     * - NULL    -> không trừ (vô hạn)
     * - >0      -> trừ 1
     * - =0      -> throw exception
     */
    public void consumePromotion(Long promotionId) {
        executeVoid(() -> {

            ensureTrue(
                promotionId != null,
                "Promotion ID không hợp lệ"
            );

            boolean success = promotionDAO.consume(promotionId);

            ensureTrue(
                success,
                "Khuyến mãi đã hết lượt sử dụng"
            );

        }, "Lỗi khi trừ lượt sử dụng Promotion");
    }
}