package com.conveniencestore.bus;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;

import com.conveniencestore.DTO.SupplierResponseDTO;
import com.conveniencestore.dao.SupplierDAO;
import com.conveniencestore.entity.Supplier;
import com.conveniencestore.mapper.SupplierMapper;

/**
 * SupplierImportValidator
 * -----------------------
 * Business logic layer để validate và import Supplier từ Excel
 * 
 * Quy trình:
 * 1. Đọc dữ liệu từ Excel file
 * 2. Validate từng dòng:
 *    - Kiểm tra tên supplier (bắt buộc, độ dài)
 *    - Kiểm tra email (format, unique)
 *    - Kiểm tra phone (format, unique)
 *    - Kiểm tra address (độ dài)
 * 3. Dòng hợp lệ → lưu vào DB
 * 4. Dòng không hợp lệ → lưu vào list errors để hiển thị cho user
 * 
 * Format Excel mong đợi:
 * | Dòng 1 (Header): | Tên | Email | Phone | Địa Chỉ | Ghi Chú |
 * | Dòng 2+:        | ... |  ...  |  ...  |   ...   |   ...   |
 */
public class SupplierImportValidator extends BaseBUS {

    private final SupplierDAO supplierDAO = new SupplierDAO();

    @Override
    protected void injectSession(Session session) {
        supplierDAO.setSession(session);
    }

    /* ========== IMPORT RESULT CLASSES ========== */
    /**
     * Kết quả validate của một dòng import
     */
    public static class ImportRowResult {
        public int rowNumber;              // Số dòng
        public String supplierName;        // Tên supplier
        public boolean isValid;            // Có hợp lệ không
        public String errorMessage;        // Thông báo lỗi (nếu không hợp lệ)
        public SupplierResponseDTO savedSupplier; // Supplier đã lưu (nếu hợp lệ)

        /**
         * Constructor cho dòng lỗi
         */
        public ImportRowResult(int rowNumber, String supplierName, boolean isValid, String errorMessage) {
            this.rowNumber = rowNumber;
            this.supplierName = supplierName;
            this.isValid = isValid;
            this.errorMessage = errorMessage;
        }

        /**
         * Constructor cho dòng thành công
         */
        public ImportRowResult(int rowNumber, String supplierName, SupplierResponseDTO savedSupplier) {
            this.rowNumber = rowNumber;
            this.supplierName = supplierName;
            this.isValid = true;
            this.savedSupplier = savedSupplier;
        }
    }

    /**
     * Kết quả của toàn bộ quá trình import
     */
    public static class ImportResult {
        public List<ImportRowResult> successRows = new ArrayList<>();  // Dòng import thành công
        public List<ImportRowResult> errorRows = new ArrayList<>();    // Dòng import thất bại

        public int getTotalRows() {
            return successRows.size() + errorRows.size();
        }

        public int getSuccessCount() {
            return successRows.size();
        }

        public int getErrorCount() {
            return errorRows.size();
        }

        public boolean isAllSuccess() {
            return errorRows.isEmpty();
        }
    }

    /* ========== VALIDATE AND IMPORT ========== */
    /**
     * Validate và import Supplier từ danh sách dòng Excel
     * 
     * @param rowsData - Danh sách dòng dữ liệu từ Excel (mỗi dòng là List<String>)
     *                   Kỳ vọng format: [Tên, Email, Phone, Địa Chỉ, Ghi Chú]
     * @return ImportResult chứa dòng thành công và dòng lỗi
     */
    public ImportResult validateAndImportSuppliers(List<List<String>> rowsData) {
        return execute(() -> {
            ImportResult result = new ImportResult();

            for (int rowIndex = 0; rowIndex < rowsData.size(); rowIndex++) {
                List<String> rowData = rowsData.get(rowIndex);
                int rowNumber = rowIndex + 2; // +2 vì dòng 1 là header, +1 vì 1-based

                // Log: Đang xử lý dòng
                System.out.println("=== Processing Row " + rowNumber + " ===");

                // Kiểm tra xem dòng có đủ cell không (tối thiểu phải có tên)
                if (rowData.isEmpty() || rowData.get(0).trim().isEmpty()) {
                    result.errorRows.add(new ImportRowResult(
                        rowNumber,
                        "",
                        false,
                        "Tên supplier không được để trống"
                    ));
                    continue;
                }

                // Lấy dữ liệu từ dòng Excel (có thể thiếu một số trường)
                String name = rowData.size() > 0 ? rowData.get(0).trim() : "";
                String email = rowData.size() > 1 ? rowData.get(1).trim() : "";
                String phone = rowData.size() > 2 ? rowData.get(2).trim() : "";
                String address = rowData.size() > 3 ? rowData.get(3).trim() : "";
                String note = rowData.size() > 4 ? rowData.get(4).trim() : "";

                System.out.println("Supplier: Name=" + name + ", Email=" + email + ", Phone=" + phone);

                /* ========== VALIDATE TÊN ========== */
                String nameValidation = validateName(name);
                if (nameValidation != null) {
                    result.errorRows.add(new ImportRowResult(rowNumber, name, false, nameValidation));
                    continue;
                }

                /* ========== VALIDATE EMAIL ========== */
                String emailValidation = validateEmail(email);
                if (emailValidation != null) {
                    result.errorRows.add(new ImportRowResult(rowNumber, name, false, emailValidation));
                    continue;
                }

                /* ========== VALIDATE PHONE ========== */
                String phoneValidation = validatePhone(phone);
                if (phoneValidation != null) {
                    result.errorRows.add(new ImportRowResult(rowNumber, name, false, phoneValidation));
                    continue;
                }

                /* ========== VALIDATE ADDRESS ========== */
                String addressValidation = validateAddress(address);
                if (addressValidation != null) {
                    result.errorRows.add(new ImportRowResult(rowNumber, name, false, addressValidation));
                    continue;
                }

                /* ========== LƯU SUPPLIER ========== */
                try {
                    // Tạo Supplier mới
                    Supplier supplier = new Supplier();
                    supplier.setName(name);
                    supplier.setEmail(email.isEmpty() ? null : email);
                    supplier.setPhone(phone.isEmpty() ? null : phone);
                    supplier.setAddress(address.isEmpty() ? null : address);
                    supplier.setNote(note.isEmpty() ? null : note);

                    supplierDAO.insert(supplier);
                    System.out.println("✓ Supplier saved: " + name);

                    // Convert sang DTO
                    SupplierResponseDTO savedSupplier = SupplierMapper.toResponseDTO(supplier);

                    result.successRows.add(new ImportRowResult(
                        rowNumber,
                        name,
                        savedSupplier
                    ));

                    System.out.println("✓ Row " + rowNumber + " imported successfully");
                } catch (Exception e) {
                    System.err.println("✗ Error while saving row " + rowNumber + ": " + e.getMessage());
                    e.printStackTrace();

                    result.errorRows.add(new ImportRowResult(
                        rowNumber,
                        name,
                        false,
                        "Lỗi khi lưu: " + e.getMessage()
                    ));
                }
            }

            return result;
        }, "Lỗi khi import supplier từ Excel");
    }

    /* ========== VALIDATION METHODS ========== */

    /**
     * Validate tên supplier
     * Kiểm tra:
     * 1. Tên không được trống
     * 2. Tên >= 3 ký tự
     * 3. Tên <= 150 ký tự
     */
    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Tên supplier không được để trống";
        }

        if (name.length() < 3) {
            return "Tên supplier phải có ít nhất 3 ký tự";
        }

        if (name.length() > 150) {
            return "Tên supplier không được vượt quá 150 ký tự";
        }

        return null;
    }

    /**
     * Validate email
     * Kiểm tra:
     * 1. Nếu email không trống, phải hợp lệ (regex)
     * 2. Email không được trùng
     */
    private String validateEmail(String email) {
        if (email == null || email.isEmpty()) {
            // Email có thể để trống
            return null;
        }

        // Kiểm tra format email bằng regex
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(emailRegex)) {
            return "Email không hợp lệ: " + email;
        }

        // Kiểm tra email trùng
        try {
            if (supplierDAO.existsByEmail(email)) {
                return "Email '" + email + "' đã tồn tại";
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi check email duplicate: " + e.getMessage());
        }

        return null;
    }

    /**
     * Validate phone
     * Kiểm tra:
     * 1. Nếu phone không trống, phải chứa chỉ số và ký tự đặc biệt (+, -, ...)
     * 2. Phone không được trùng
     * 3. Phone phải >= 10 ký tự
     */
    private String validatePhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            // Phone có thể để trống
            return null;
        }

        // Kiểm tra format phone (chỉ chứa số, +, -, spaces, ...)
        String phoneRegex = "^[0-9\\s\\-\\+\\(\\)]+$";
        if (!phone.matches(phoneRegex)) {
            return "Số điện thoại không hợp lệ: " + phone;
        }

        // Kiểm tra độ dài (loại bỏ spaces)
        String phoneDigitsOnly = phone.replaceAll("[^0-9]", "");
        if (phoneDigitsOnly.length() < 10) {
            return "Số điện thoại phải có ít nhất 10 chữ số";
        }

        if (phone.length() > 50) {
            return "Số điện thoại không được vượt quá 50 ký tự";
        }

        // Kiểm tra phone trùng
        try {
            if (supplierDAO.existsByPhone(phone)) {
                return "Số điện thoại '" + phone + "' đã tồn tại";
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi check phone duplicate: " + e.getMessage());
        }

        return null;
    }

    /**
     * Validate address
     * Kiểm tra:
     * 1. Địa chỉ có thể để trống
     * 2. Nếu không trống, độ dài <= 500 ký tự
     */
    private String validateAddress(String address) {
        if (address == null || address.isEmpty()) {
            // Address có thể để trống
            return null;
        }

        if (address.length() > 500) {
            return "Địa chỉ không được vượt quá 500 ký tự";
        }

        return null;
    }
}
