package com.conveniencestore.bus;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.hibernate.Session;

import com.conveniencestore.DTO.ImageUploadResultDTO;
import com.conveniencestore.DTO.UserRequestDTO;
import com.conveniencestore.DTO.UserResponseDTO;
import com.conveniencestore.dao.RoleDAO;
import com.conveniencestore.dao.UserDAO;
import com.conveniencestore.entity.Role;
import com.conveniencestore.entity.User;
import com.conveniencestore.mapper.UserMapper;
import com.conveniencestore.service.ImageUploadService;
import com.conveniencestore.util.HashUtil;
import com.conveniencestore.util.ValidationUtil;
import java.util.UUID;


public class UserBUS extends BaseBUS {

    private final UserDAO userDAO;
    private final RoleDAO roleDAO;
    private final ImageUploadService imageService;

    @Override
    protected void injectSession(Session session) {
        userDAO .setSession(session);
        roleDAO .setSession(session);
    }


    public UserBUS() {
        this.userDAO = new UserDAO();
        this.roleDAO = new RoleDAO();
        this.imageService = new ImageUploadService();
    }

    public UserResponseDTO create(UserRequestDTO requestDTO, Long roleId) {
        return execute(() -> {

            validateNewUser(requestDTO);
            User user = UserMapper.toEntity(requestDTO);

            Role role = new Role();
            role.setId(roleId);
            user.setRole(role);

            user.setActive(1);

            String rawPassword = requestDTO.getDateOfBirth().toString();
            user.setPasswordHash(HashUtil.sha256(rawPassword));

            User savedUser = userDAO.insertAndGenerateUsername(user);
            return UserMapper.toResponseDTO(
                userDAO.findById(savedUser.getId())
            );

        }, "Tạo user thất bại");
    }

    public UserResponseDTO updateInfor(UserRequestDTO requestDTO) {
        return execute(() -> {

            User user = getUserOrThrow(requestDTO.getId());

            validateEmailIfChanged(user, requestDTO.getEmail());
            validatePhoneIfChanged(user, requestDTO.getPhone());

            Role role = new Role();
            role.setId(requestDTO.getRoleId());

            applyUserInfoUpdate(user, requestDTO, role);
            userDAO.update(user);

            return UserMapper.toResponseDTO(user);

        }, "Cập nhật thông tin user thất bại");
    }


    public UserResponseDTO updateUserAvatar(File avatarFile, Long userId, String oldPublicId) {

        ImageUploadResultDTO uploadResult = imageService.upload(avatarFile);

        try {
            UserResponseDTO result = execute(() -> {

                User updatedUser = userDAO.updateUserAvatar(
                        userId,
                        uploadResult.getUrl(),
                        uploadResult.getPublicId()
                );

                ensureTrue(updatedUser != null,
                        "User không tồn tại hoặc đã bị khóa");

                return UserMapper.toResponseDTO(updatedUser);

            }, "Cập nhật avatar thất bại");

            deleteOldImageQuietly(oldPublicId);
            return result;

        } catch (Exception e) {
            rollbackUploadedImage(uploadResult);
            throw e;
        }
    }

    public void softDelete(Long userId) {
        executeVoid(() ->
                ensureTrue(userDAO.softDelete(userId), "User không tồn tại"),
                "Xóa user thất bại"
        );
    }

    public void restore(Long userId) {
        executeVoid(() ->
                ensureTrue(userDAO.restore(userId), "User không tồn tại"),
                "Khôi phục user thất bại"
        );
    }

    public UserResponseDTO getById(Long id) {
        return executeReadOnly(() ->
                UserMapper.toResponseDTO(getUserOrThrow(id))
        );
    }

    public List<UserResponseDTO> getAll(int page, int size) {
        return executeReadOnly(() ->
                mapList(userDAO.findAll(page, size))
        );
    }

    public int getTotalPages(int size) {
        return executeReadOnly(() -> {
            long total = userDAO.countSearchAndFilter(null, null, null);
            return calcTotalPages(total, size);
        });
    }

    public List<UserResponseDTO> searchAndFilter(
            String keyword,
            Integer active,
            Long roleId,
            int page,
            int size) {

        return executeReadOnly(() ->
                mapList(userDAO.searchAndFilter(keyword, active, roleId, page, size))
        );
    }

    public int getTotalPagesSearch(String keyword, Integer active, Long roleId, int size) {
        return executeReadOnly(() -> {
            long total = userDAO.countSearchAndFilter(keyword, active, roleId);
            return calcTotalPages(total, size);
        });
    }



    /* =====================================================
       VALIDATION HELPERS
    ===================================================== */

    private void validateNewUser(UserRequestDTO dto) {
        validateEmail(dto.getEmail());
        ensureFalse(userDAO.existsByEmail(dto.getEmail()), "Mail đã có người sử dụng");

        validatePhone(dto.getPhone());
        ensureFalse(userDAO.existsByPhone(dto.getPhone()), "Số điện thoại đã có người sử dụng");
    }

    private void validateEmailIfChanged(User user, String newEmail) {
        if (!Objects.equals(user.getEmail(), newEmail)) {
            validateEmail(newEmail);
            ensureFalse(userDAO.existsByEmail(newEmail), "Mail đã có người sử dụng");
        }
    }

    private void validatePhoneIfChanged(User user, String newPhone) {
        if (!Objects.equals(user.getPhone(), newPhone)) {
            validatePhone(newPhone);
            ensureFalse(userDAO.existsByPhone(newPhone), "Số điện thoại đã có người sử dụng");
        }
    }

    private void validateEmail(String email) {
        ensureTrue(ValidationUtil.isValidEmail(email), "Mail không hợp lệ");
    }

    private void validatePhone(String phone) {
        ensureTrue(ValidationUtil.isValidPhoneVN(phone), "Số điện thoại không hợp lệ");
    }


    /* =====================================================
       ENTITY LOADERS
    ===================================================== */

    private User getUserOrThrow(Long id) {
        User user = userDAO.findById(id);
        if (user == null) throw new RuntimeException("User không tồn tại");
        return user;
    }

    private Role getRoleOrThrow(Long roleId) {
        Role role = roleDAO.findById(roleId);
        if (role == null) throw new RuntimeException("Role không tồn tại");
        return role;
    }


    /* =====================================================
       APPLY UPDATE
    ===================================================== */

    private void applyUserInfoUpdate(User user, UserRequestDTO dto, Role role) {
        user.setFullName(dto.getFullName());
        user.setDateOfBirth(dto.getDateOfBirth());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());
        user.setGender(dto.getGender());
        user.setRole(role);
    }


    /* =====================================================
       IMAGE SAFETY HELPERS
    ===================================================== */

    private void rollbackUploadedImage(ImageUploadResultDTO uploadResult) {
        if (uploadResult != null) {
            try {
                imageService.delete(uploadResult.getPublicId());
            } catch (Exception ignore) {}
        }
    }

    private void deleteOldImageQuietly(String publicId) {
        if (publicId == null || publicId.isEmpty()) return;
        try {
            imageService.delete(publicId);
        } catch (Exception ignore) {}
    }


    /* =====================================================
       COMMON UTILS
    ===================================================== */

    private List<UserResponseDTO> mapList(List<User> users) {
        return users.stream()
                .map(UserMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    private int calcTotalPages(long total, int size) {
        return (int) Math.ceil((double) total / size);
    }


    public Object[] countUserStatus() {
        return executeReadOnly(userDAO::countUserStatus);
    }
}