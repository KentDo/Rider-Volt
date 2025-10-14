package team.five.evstationbasedrentalsystem.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.dto.response.ProfileResponse;
import team.five.evstationbasedrentalsystem.dto.request.ProfileUpdateRequest;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.repository.UserRepository;
import org.springframework.lang.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;
    private final Path avatarsDir = Paths.get("uploads/avatars");
    private final Path documentsDir = Paths.get("uploads/documents"); // NEW

    public UserService(UserRepository userRepository, @Nullable CloudinaryService cloudinaryService) {
        this.userRepository = userRepository;
        this.cloudinaryService = cloudinaryService;
    }

    public ProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String avatarUrl = Optional.ofNullable(user.getProfilePicture())
                .orElseGet(() -> Optional.ofNullable(user.getAvatarPublicId())
                        .map(id -> "/static/avatars/" + id)
                        .orElse(null));

        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getNationalId(),
                user.getDriverLicense(),
                avatarUrl,
                user.getNationalIdImageUrl(),     // NEW
                user.getDriverLicenseImageUrl(),  // NEW
                user.isEmailVerified()
        );
    }

    @Transactional
    public ProfileResponse updateProfile(Long userId, ProfileUpdateRequest req, MultipartFile avatar, @Nullable MultipartFile nationalIdImage, @Nullable MultipartFile driverLicenseImage) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (req.getFullName() != null) user.setFullName(req.getFullName());
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        // Optional: nếu muốn bỏ cập nhật chuỗi, có thể bỏ 2 dòng dưới:
        if (req.getNationalId() != null) user.setNationalId(req.getNationalId());
        if (req.getDriverLicense() != null) user.setDriverLicense(req.getDriverLicense());

        if (req.getEmail() != null && !req.getEmail().equals(user.getEmail())) {
            user.setEmail(req.getEmail());
            user.setEmailVerified(false);
        }

        if (avatar != null && !avatar.isEmpty()) {
            validateImage(avatar, 2 * 1024 * 1024);
            String previousPublicId = user.getAvatarPublicId();

            if (cloudinaryService != null) {
                CloudinaryService.AvatarUploadResult uploadResult = cloudinaryService.uploadAvatar(avatar, userId);
                user.setAvatarPublicId(uploadResult.publicId());
                user.setProfilePicture(uploadResult.secureUrl());
                cloudinaryService.deleteAvatar(previousPublicId);
                deleteAvatarFileIfExists(previousPublicId);
            } else {
                String filename = storeFile(avatarsDir, "avatar_" + userId + "_", avatar);
                user.setAvatarPublicId(filename);
                user.setProfilePicture("/static/avatars/" + filename);
                deleteAvatarFileIfExists(previousPublicId);
            }
        }

        // NEW: upload CCCD/CMND image
        if (nationalIdImage != null && !nationalIdImage.isEmpty()) {
            validateImage(nationalIdImage, 5 * 1024 * 1024);
            String filename = storeFile(documentsDir, "cccd_" + userId + "_", nationalIdImage);
            user.setNationalIdImageUrl("/static/documents/" + filename);
        }

        // NEW: upload GPLX image
        if (driverLicenseImage != null && !driverLicenseImage.isEmpty()) {
            validateImage(driverLicenseImage, 5 * 1024 * 1024);
            String filename = storeFile(documentsDir, "gplx_" + userId + "_", driverLicenseImage);
            user.setDriverLicenseImageUrl("/static/documents/" + filename);
        }

        userRepository.save(user);
        return getProfile(user.getId());
    }

    private void validateImage(MultipartFile file, long maxSize) {
        if (file.getSize() > maxSize) throw new IllegalArgumentException("Image too large");
        String ct = file.getContentType();
        if (ct == null) throw new IllegalArgumentException("Unsupported image type");
        String normalized = ct.toLowerCase();
        if (!(normalized.equals("image/jpeg") || normalized.equals("image/jpg") || normalized.equals("image/png"))) {
            throw new IllegalArgumentException("Unsupported image type");
        }
    }

    private String storeFile(Path dir, String prefix, MultipartFile file) {
        String ext = Optional.ofNullable(file.getOriginalFilename())
                .filter(f -> f.contains("."))
                .map(f -> f.substring(file.getOriginalFilename().lastIndexOf(".")))
                .orElse(".png");
        String filename = prefix + System.currentTimeMillis() + ext;
        Path dest = dir.resolve(filename);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(dir);
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return filename;
    }

    private void deleteAvatarFileIfExists(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(avatarsDir.resolve(filename));
        } catch (IOException ignored) {}
    }
}