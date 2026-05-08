package com.conveniencestore.bus;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;

import com.conveniencestore.DTO.RoleResponseDTO;
import com.conveniencestore.dao.RoleDAO;
import com.conveniencestore.entity.Role;
import com.conveniencestore.mapper.RoleMapper;

/**
 * Validate and import roles from tabular data (typically parsed from Excel).
 */
public class RoleImportValidator extends BaseBUS {

    private final RoleDAO roleDAO = new RoleDAO();

    @Override
    protected void injectSession(Session session) {
        roleDAO.setSession(session);
    }

    public static class ImportRowResult {
        public int rowNumber;
        public String roleName;
        public boolean isValid;
        public String errorMessage;
        public RoleResponseDTO savedRole;

        public ImportRowResult(int rowNumber, String roleName, boolean isValid, String errorMessage) {
            this.rowNumber = rowNumber;
            this.roleName = roleName;
            this.isValid = isValid;
            this.errorMessage = errorMessage;
        }

        public ImportRowResult(int rowNumber, String roleName, RoleResponseDTO savedRole) {
            this.rowNumber = rowNumber;
            this.roleName = roleName;
            this.isValid = true;
            this.savedRole = savedRole;
        }
    }

    public static class ImportResult {
        public List<ImportRowResult> successRows = new ArrayList<>();
        public List<ImportRowResult> errorRows = new ArrayList<>();

        public int getTotalRows() {
            return successRows.size() + errorRows.size();
        }

        public int getSuccessCount() {
            return successRows.size();
        }

        public int getErrorCount() {
            return errorRows.size();
        }
    }

    public ImportResult validateAndImportRoles(List<List<String>> rowsData) {
        return execute(() -> {
            ImportResult result = new ImportResult();

            for (int rowIndex = 0; rowIndex < rowsData.size(); rowIndex++) {
                List<String> rowData = rowsData.get(rowIndex);
                int rowNumber = rowIndex + 2; // header + 1-based row index

                String roleName = rowData.isEmpty() ? "" : rowData.get(0).trim();
                if (roleName.isEmpty()) {
                    result.errorRows.add(new ImportRowResult(
                            rowNumber,
                            "",
                            false,
                            "Tên chức vụ không được để trống"));
                    continue;
                }

                if (roleName.length() < 2 || roleName.length() > 50) {
                    result.errorRows.add(new ImportRowResult(
                            rowNumber,
                            roleName,
                            false,
                            "Tên chức vụ phải từ 2 đến 50 ký tự"));
                    continue;
                }

                if (roleDAO.findByName(roleName) != null) {
                    result.errorRows.add(new ImportRowResult(
                            rowNumber,
                            roleName,
                            false,
                            "Tên chức vụ đã tồn tại"));
                    continue;
                }

                Role role = new Role();
                role.setName(roleName);
                role.setIsActive(1);
                roleDAO.insert(role);

                result.successRows.add(new ImportRowResult(
                        rowNumber,
                        roleName,
                        RoleMapper.toResponseDTO(role)));
            }

            return result;
        }, "Lỗi khi import role");
    }
}
