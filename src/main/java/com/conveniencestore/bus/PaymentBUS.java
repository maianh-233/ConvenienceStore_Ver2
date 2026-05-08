package com.conveniencestore.bus;

import java.math.BigDecimal;
import java.util.List;

import org.hibernate.Session;

import com.conveniencestore.DTO.PaymentRequestDTO;
import com.conveniencestore.DTO.PaymentResponseDTO;
import com.conveniencestore.constant.PaymentMethod;
import com.conveniencestore.constant.PaymentStatus;
import com.conveniencestore.dao.OrderDAO;
import com.conveniencestore.dao.PaymentDAO;
import com.conveniencestore.entity.Order;
import com.conveniencestore.entity.Payment;
import com.conveniencestore.mapper.PaymentMapper;

public class PaymentBUS extends BaseBUS {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    @Override
    protected void injectSession(Session session) {
        orderDAO.setSession(session);
        paymentDAO.setSession(session); 
    }

    /* ================= CREATE PAYMENT ================= */
    public PaymentResponseDTO createPayment(PaymentRequestDTO dto) {
        return execute(() -> {
            ensureTrue(dto != null && dto.getOrderId() != null,
                    "Payment data không hợp lệ");

            Order order = orderDAO.findById(dto.getOrderId());
            ensureTrue(order != null, "Không tìm thấy đơn hàng");

            Payment existed = paymentDAO.findByOrderId(order.getId());
            ensureTrue(existed == null, "Đơn hàng đã có thanh toán");

            Payment payment = PaymentMapper.toEntity(dto);
            payment.setOrder(order);

            paymentDAO.insert(payment);

            return PaymentMapper.toResponseDTO(payment);
        }, "Tạo thanh toán thất bại");
    }

    /* ================= UPDATE PAYMENT ================= */
    public PaymentResponseDTO updatePayment(Long id, PaymentRequestDTO dto) {
        return execute(() -> {
            Payment payment = paymentDAO.findById(id);
            ensureTrue(payment != null, "Không tìm thấy thanh toán");

            PaymentMapper.updateEntityFromDTO(dto, payment);
            paymentDAO.update(payment);

            return PaymentMapper.toResponseDTO(payment);
        }, "Cập nhật thanh toán thất bại");
    }

    /* ================= UPDATE STATUS ================= */
    public void updateStatus(Long id, PaymentStatus status) {
        executeVoid(() -> {
            ensureTrue(status != null, "Trạng thái không hợp lệ");

            Payment payment = paymentDAO.findById(id);
            ensureTrue(payment != null, "Không tìm thấy thanh toán");

            paymentDAO.updateStatus(id, status);
        }, "Cập nhật trạng thái thanh toán thất bại");
    }

    /* ================= FIND ================= */

    public PaymentResponseDTO getById(Long id) {
        return executeReadOnly(() -> {
            Payment payment = paymentDAO.findById(id);
            ensureTrue(payment != null, "Không tìm thấy thanh toán");
            return PaymentMapper.toResponseDTO(payment);
        });
    }

    public PaymentResponseDTO getByOrderId(Long orderId) {
        return executeReadOnly(() -> {
            Payment payment = paymentDAO.findByOrderId(orderId);
            ensureTrue(payment != null, "Không tìm thấy thanh toán");
            return PaymentMapper.toResponseDTO(payment);
        });
    }

    public PaymentResponseDTO getByTransactionRef(String transactionRef) {
        return executeReadOnly(() -> {
            Payment payment = paymentDAO.findByTransactionRef(transactionRef);
            ensureTrue(payment != null, "Không tìm thấy thanh toán");
            return PaymentMapper.toResponseDTO(payment);
        });
    }

    /* ================= LIST ================= */

    public List<PaymentResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
            PaymentMapper.toResponseDTOList(
                paymentDAO.findAll(page, size)
            )
        );
    }

    public List<PaymentResponseDTO> getByStatus(
            PaymentStatus status,
            int page,
            int size) {

        return executeReadOnly(() ->
            PaymentMapper.toResponseDTOList(
                paymentDAO.findByStatus(status, page, size)
            )
        );
    }

    public List<PaymentResponseDTO> getByMethod(
            PaymentMethod method,
            int page,
            int size) {

        return executeReadOnly(() ->
            PaymentMapper.toResponseDTOList(
                paymentDAO.findByMethod(method, page, size)
            )
        );
    }

    public List<PaymentResponseDTO> searchAndFilter(
            String keyword,
            PaymentStatus status,
            PaymentMethod method,
            int page,
            int size) {

        return executeReadOnly(() ->
            PaymentMapper.toResponseDTOList(
                paymentDAO.searchAndFilter(keyword, status, method, page, size)
            )
        );
    }

    /* ================= COUNT ================= */

    public long countSearchAndFilter(
            String keyword,
            PaymentStatus status,
            PaymentMethod method) {

        return executeReadOnly(() ->
            paymentDAO.countSearchAndFilter(keyword, status, method)
        );
    }

    /* ================= STATISTICS ================= */

    public long countByStatus(PaymentStatus status) {
        return executeReadOnly(() -> paymentDAO.countByStatus(status));
    }

    public long countByMethod(PaymentMethod method) {
        return executeReadOnly(() -> paymentDAO.countByMethod(method));
    }

    public BigDecimal sumAmountByStatus(PaymentStatus status) {
        return executeReadOnly(() -> paymentDAO.sumAmountByStatus(status));
    }
}