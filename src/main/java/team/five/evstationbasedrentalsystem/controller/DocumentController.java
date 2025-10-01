package team.five.evstationbasedrentalsystem.controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.five.evstationbasedrentalsystem.repository.UserRepository;
import team.five.evstationbasedrentalsystem.security.CustomUserPrincipal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class DocumentController {
    private final UserRepository userRepository;

    @GetMapping("/{id}/documents/{type}")
    public ResponseEntity<Resource> getDocument(
            @PathVariable Long id,
            @PathVariable String type,
            Authentication authentication) throws IOException {

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        if (!principal.getId().equals(id)) {
            // Chặn nếu không phải chính chủ, có thể cho ROLE_ADMIN truy cập
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Ví dụ type = "cccd" hoặc "gplx"
        String filename = switch (type) {
            case "cccd" -> "cccd_user_" + id + ".png";
            case "gplx" -> "gplx_user_" + id + ".png";
            default -> throw new IllegalArgumentException("Invalid type");
        };

        Path path = Paths.get("uploads/docs/" + filename);
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        Resource file = new UrlResource(path.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG) // hoặc detect mime type
                .body(file);
    }
}
