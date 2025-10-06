package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.dto.response.ProfileResponse;
import team.five.evstationbasedrentalsystem.dto.request.ProfileUpdateRequest;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.repository.UserRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final Path avatarsDir = Paths.get("uploads/avatars");

    public ProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String avatarUrl = user.getAvatarFilename() != null
                ? "/static/avatars/" + user.getAvatarFilename()
                : null;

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
            String filename = storeAvatarFile(userId, avatar);
            if (user.getAvatarFilename() != null) {
                deleteAvatarFileIfExists(user.getAvatarFilename());
            }
            user.setAvatarFilename(filename);
        }

        userRepository.save(user);
        return getProfile(user.getId());
    }

    private void validateAvatar(MultipartFile avatar) {
        long maxSize = 2 * 1024 * 1024;
        if (avatar.getSize() > maxSize) throw new IllegalArgumentException("Avatar too large (max 2MB)");
        String ct = avatar.getContentType();
        if (ct == null || !(ct.equals("image/jpg") || ct.equals("image/png"))) {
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
        try {
            Files.deleteIfExists(avatarsDir.resolve(filename));
        } catch (IOException ignored) {}
    }
}
