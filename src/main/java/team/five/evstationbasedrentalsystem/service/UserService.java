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
                user.isEmailVerified()
        );
    }

    @Transactional
    public ProfileResponse updateProfile(Long userId, ProfileUpdateRequest req, MultipartFile avatar) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (req.getFullName() != null) user.setFullName(req.getFullName());
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        if (req.getNationalId() != null) user.setNationalId(req.getNationalId());
        if (req.getDriverLicense() != null) user.setDriverLicense(req.getDriverLicense());

        if (req.getEmail() != null && !req.getEmail().equals(user.getEmail())) {
            user.setEmail(req.getEmail());
            user.setEmailVerified(false);
        }

        if (avatar != null && !avatar.isEmpty()) {
            validateAvatar(avatar);
            String previousPublicId = user.getAvatarPublicId();

            if (cloudinaryService != null) {
                CloudinaryService.AvatarUploadResult uploadResult = cloudinaryService.uploadAvatar(avatar, userId);
                user.setAvatarPublicId(uploadResult.publicId());
                user.setProfilePicture(uploadResult.secureUrl());
                cloudinaryService.deleteAvatar(previousPublicId);
                deleteAvatarFileIfExists(previousPublicId);
            } else {
                String filename = storeAvatarFile(userId, avatar);
                user.setAvatarPublicId(filename);
                user.setProfilePicture("/static/avatars/" + filename);
                deleteAvatarFileIfExists(previousPublicId);
            }
        }

        userRepository.save(user);
        return getProfile(user.getId());
    }

    private void validateAvatar(MultipartFile avatar) {
        long maxSize = 2 * 1024 * 1024;
        if (avatar.getSize() > maxSize) throw new IllegalArgumentException("Avatar too large (max 2MB)");
        String ct = avatar.getContentType();
        if (ct == null) {
            throw new IllegalArgumentException("Unsupported avatar type");
        }
        String normalized = ct.toLowerCase();
        if (!(normalized.equals("image/jpeg") || normalized.equals("image/jpg") || normalized.equals("image/png"))) {
            throw new IllegalArgumentException("Unsupported avatar type");
        }
    }

    private String storeAvatarFile(Long userId, MultipartFile file) {
        String ext = Optional.ofNullable(file.getOriginalFilename())
                .filter(f -> f.contains("."))
                .map(f -> f.substring(file.getOriginalFilename().lastIndexOf(".")))
                .orElse(".png");

        String filename = "avatar_" + userId + "_" + System.currentTimeMillis() + ext;
        Path dest = avatarsDir.resolve(filename);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(avatarsDir);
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
