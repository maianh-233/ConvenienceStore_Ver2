package com.conveniencestore.bus;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.CustomerRequestDTO;
import com.conveniencestore.DTO.CustomerResponseDTO;
import com.conveniencestore.constant.CustomerTier;
import com.conveniencestore.dao.CustomerDAO;
import com.conveniencestore.entity.Customer;
import com.conveniencestore.mapper.CustomerMapper;

public class CustomerBUS extends BaseBUS {

    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void injectSession(Session session) {
        customerDAO .setSession(session);
        
    }

    /* ================== CREATE ================== */
    public CustomerResponseDTO create(CustomerRequestDTO requestDTO) {
        return execute(() -> {

            ensureTrue(requestDTO != null, "Dữ liệu không hợp lệ");

            // Check email
            if (requestDTO.getEmail() != null) {
                ensureTrue(
                    customerDAO.findByEmail(requestDTO.getEmail()) == null,
                    "Email đã tồn tại"
                );
            }

            // Check phone
            if (requestDTO.getPhone() != null) {
                ensureTrue(
                    customerDAO.findByPhone(requestDTO.getPhone()) == null,
                    "Số điện thoại đã tồn tại"
                );
            }

            Customer customer = CustomerMapper.toEntityAdd(requestDTO);
            customerDAO.insert(customer);

            return CustomerMapper.toResponseDTO(customerDAO.findById(customer.getId()));

        }, "Lỗi khi tạo Customer");
    }

    /* ================== UPDATE ================== */
    public CustomerResponseDTO update(CustomerRequestDTO requestDTO) {
        return execute(() -> {

            ensureTrue(requestDTO != null, "Dữ liệu không hợp lệ");

            Customer customer = customerDAO.findById(requestDTO.getId());
            ensureTrue(customer != null, "Customer không tồn tại");

            // Check email trùng (chỉ khi thay đổi)
            if (requestDTO.getEmail() != null &&
                !requestDTO.getEmail().equals(customer.getEmail())) {

                Customer existed = customerDAO.findByEmailExceptId(
                    requestDTO.getEmail(),
                    customer.getId()
                );
                ensureTrue(existed == null, "Email đã tồn tại");
            }

            // Check phone trùng (chỉ khi thay đổi)
            if (requestDTO.getPhone() != null &&
                !requestDTO.getPhone().equals(customer.getPhone())) {

                Customer existed = customerDAO.findByPhoneExceptId(
                    requestDTO.getPhone(),
                    customer.getId()
                );
                ensureTrue(existed == null, "Số điện thoại đã tồn tại");
            }

            customer.setFullName(requestDTO.getFullName());
            customer.setDateOfBirth(requestDTO.getDateOfBirth());
            customer.setEmail(requestDTO.getEmail());
            customer.setPhone(requestDTO.getPhone());
            customer.setAddress(requestDTO.getAddress());
            customer.setGender(requestDTO.getGender());
     

            customerDAO.update(customer);
            return CustomerMapper.toResponseDTO(customer);

        }, "Lỗi khi cập nhật Customer");
    }

    /* ================== SOFT DELETE ================== */
    public void softDelete(Long id) {
        executeVoid(() -> {
            ensureTrue(
                customerDAO.softDelete(id),
                "Customer không tồn tại"
            );
        }, "Lỗi khi xóa Customer");
    }

    /* ================== RESTORE ================== */
    public void restore(Long id) {
        executeVoid(() -> {
            ensureTrue(
                customerDAO.restore(id),
                "Customer không tồn tại"
            );
        }, "Lỗi khi khôi phục Customer");
    }

    /* ================== GET BY ID ================== */
    public CustomerResponseDTO getById(Long id) {
        return executeReadOnly(() -> {

            Customer customer = customerDAO.findById(id);
            ensureTrue(customer != null, "Customer không tồn tại");

            return CustomerMapper.toResponseDTO(customer);
        });
    }

    /* ================== PAGINATION ================== */
    public List<CustomerResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
            customerDAO.findAll(page, size)
                .stream()
                .map(CustomerMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    public int getTotalPages(int size) {
        return executeReadOnly(() -> {
            long total = customerDAO.countSearchAndFilter(null, null);
            return (int) Math.ceil((double) total / size);
        });
    }

    /* ================== SEARCH + FILTER ================== */
    public List<CustomerResponseDTO> searchAndFilter(
            String keyword,
            CustomerTier tier,
            int page,
            int size) {

        return executeReadOnly(() ->
            customerDAO.searchAndFilter(keyword, tier, page, size)
                .stream()
                .map(CustomerMapper::toResponseDTO)
                .collect(Collectors.toList())
        );
    }

    public int getTotalPagesSearch(
            String keyword,
            CustomerTier tier,
            int size) {

        return executeReadOnly(() -> {
            long total = customerDAO.countSearchAndFilter(keyword, tier);
            return (int) Math.ceil((double) total / size);
        });
    }

    /* ================== COUNT CUSTOMER STATISTIC ================== */
    public Object[] countCustomerStatistic() {
        return executeReadOnly(() ->
            customerDAO.countCustomerByTier()
        );
    }

    /* ================== FIND BY PHONE ================== */
    public CustomerResponseDTO findByPhone(String phone) {
        return executeReadOnly(() -> {

            Customer customer = customerDAO.findByPhone(phone);
            ensureTrue(customer != null, "Customer không tồn tại");

            return CustomerMapper.toResponseDTO(customer);
        });
    }

    /* ================== FIND BY EMAIL ================== */
    public CustomerResponseDTO findByEmail(String email) {
        return executeReadOnly(() -> {

            Customer customer = customerDAO.findByEmail(email);
            ensureTrue(customer != null, "Customer không tồn tại");

            return CustomerMapper.toResponseDTO(customer);
        });
    }
}