package com.conveniencestore.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * ExcelValidator
 * ---------------
 * Utility class để validate file Excel:
 * - Kiểm tra loại file (xlsx, xls)
 * - Kiểm tra kích thước file
 * - Kiểm tra format file
 * - Đọc dữ liệu từ Excel
 */
public class ExcelValidator {

    /* ========== CONSTANTS ========== */
    /** Kích thước file Excel tối đa (10 MB) */
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    /** Loại file hỗ trợ */
    private static final String[] SUPPORTED_EXTENSIONS = {".xlsx", ".xls"};

    /* ========== VALIDATE FILE ========== */
    /**
     * Validate file Excel
     * Kiểm tra:
     * 1. File tồn tại
     * 2. Loại file (.xlsx hoặc .xls)
     * 3. Kích thước file (không quá MAX_FILE_SIZE)
     * 4. File có thể đọc được
     * 
     * @param file - File Excel cần validate
     * @return ValidationResult chứa thông tin validate
     */
    public static ValidationResult validateFile(File file) {
        // Kiểm tra file null hoặc không tồn tại
        if (file == null || !file.exists()) {
            return new ValidationResult(false, "File không tồn tại");
        }

        // Kiểm tra loại file (.xlsx hoặc .xls)
        String fileName = file.getName().toLowerCase();
        boolean isValidExtension = false;
        for (String ext : SUPPORTED_EXTENSIONS) {
            if (fileName.endsWith(ext)) {
                isValidExtension = true;
                break;
            }
        }

        if (!isValidExtension) {
            return new ValidationResult(false, "File phải có định dạng .xlsx hoặc .xls");
        }

        // Kiểm tra kích thước file
        long fileSize = file.length();
        if (fileSize == 0) {
            return new ValidationResult(false, "File trống");
        }

        if (fileSize > MAX_FILE_SIZE) {
            return new ValidationResult(false, "Kích thước file không được vượt quá " + (MAX_FILE_SIZE / (1024 * 1024)) + " MB");
        }

        // Kiểm tra file có thể đọc được
        if (!file.canRead()) {
            return new ValidationResult(false, "Không có quyền đọc file");
        }

        // Kiểm tra format file Excel
        ValidationResult formatCheck = checkExcelFormat(file);
        if (!formatCheck.isValid) {
            return formatCheck;
        }

        return new ValidationResult(true, "File hợp lệ");
    }

    /* ========== CHECK EXCEL FORMAT ========== */
    /**
     * Kiểm tra format file Excel
     * Cố gắng mở file bằng POI library
     */
    private static ValidationResult checkExcelFormat(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            // Cố gắng mở file
            if (file.getName().toLowerCase().endsWith(".xlsx")) {
                new XSSFWorkbook(fis).close();
            } else if (file.getName().toLowerCase().endsWith(".xls")) {
                new HSSFWorkbook(fis).close();
            }
            return new ValidationResult(true, "Format file hợp lệ");
        } catch (Exception e) {
            return new ValidationResult(false, "Format file không hợp lệ hoặc file bị hỏng: " + e.getMessage());
        }
    }

    /* ========== READ EXCEL DATA ========== */
    /**
     * Đọc dữ liệu từ file Excel
     * Trả về danh sách các dòng dữ liệu (mỗi dòng là list các giá trị cell)
     * 
     * @param file - File Excel
     * @param sheetIndex - Index của sheet (0-based)
     * @param skipHeaderRow - Có bỏ qua dòng header không
     * @return List các dòng dữ liệu
     */
    public static List<List<String>> readExcelData(File file, int sheetIndex, boolean skipHeaderRow) throws IOException {
        List<List<String>> data = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(file)) {
            Workbook workbook;
            
            if (file.getName().toLowerCase().endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(fis);
            } else {
                workbook = new HSSFWorkbook(fis);
            }

            Sheet sheet = workbook.getSheetAt(sheetIndex);
            
            int startRow = skipHeaderRow ? 1 : 0;
            
            // Đọc từng dòng
            for (int rowIndex = startRow; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                var row = sheet.getRow(rowIndex);
                
                if (row == null) continue;
                
                List<String> rowData = new ArrayList<>();
                
                // Đọc từng cell
                for (int cellIndex = 0; cellIndex < row.getLastCellNum(); cellIndex++) {
                    var cell = row.getCell(cellIndex);
                    String cellValue = cell == null ? "" : cell.toString().trim();
                    rowData.add(cellValue);
                }
                
                // Chỉ thêm nếu dòng không trống (ít nhất 1 cell có giá trị)
                if (rowData.stream().anyMatch(v -> !v.isEmpty())) {
                    data.add(rowData);
                }
            }

            workbook.close();
        }

        return data;
    }

    /* ========== VALIDATION RESULT CLASS ========== */
    /**
     * Kết quả validate file
     */
    public static class ValidationResult {
        public final boolean isValid;
        public final String message;

        public ValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }

        public boolean isValid() {
            return isValid;
        }

        public String getMessage() {
            return message;
        }
    }
}
