package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.dto.request.ProfileUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.ProfileResponse;
import team.five.evstationbasedrentalsystem.security.CustomUserPrincipal;
import team.five.evstationbasedrentalsystem.service.UserService;

/**
 * User Controller
 *
 * Quản lý hồ sơ người dùng (xem/cập nhật) cho user hiện tại (dựa trên JWT).
 *
 * Base paths:
 * - /api/users
 * - /api/user
 *
 * Bảo mật: yêu cầu Bearer JWT (security scheme: bearerAuth).
 *
 * Hướng dẫn nhanh:
 * 1) Lấy hồ sơ hiện tại
 *    curl -X GET "http://localhost:8080/api/user/me" \
 *         -H "Authorization: Bearer <JWT_TOKEN>"
 *
 * 2) Cập nhật hồ sơ bằng JSON (không upload ảnh)
 *    curl -X PATCH "http://localhost:8080/api/user/me" \
 *         -H "Authorization: Bearer <JWT_TOKEN>" \
 *         -H "Content-Type: application/json" \
 *         -D '{
 *               "fullName": "Nguyen Van A",
 *               "email": "a@example.com",
 *               "phone": "+84123456789",
 *               "nationalId": "012345678901",
 *               "driverLicense": "B2-123456"
 *             }'
 *
 * 3) Cập nhật hồ sơ kèm ảnh (multipart/form-data)
 *    Phần "data" là JSON, phần "avatar"/"nationalIdImage"/"driverLicenseImage" là file ảnh.
 */
@RestController
@RequestMapping({"/api/users", "/api/user"})
@Tag(name = "User Controller", description = "APIs for user profile management")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    // Lấy profile hiện tại
    @Operation(
            summary = "Lấy thông tin hồ sơ của user hiện tại",
            description = "Trả về hồ sơ (profile) dựa trên userId lấy từ JWT. Yêu cầu Authorization: Bearer <token>."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thành công",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProfileResponse.class))),
            @ApiResponse(responseCode = "401", description = "Chưa xác thực hoặc token không hợp lệ"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập")
    })
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMe() {
        Long userId = getCurrentUserId();
        ProfileResponse resp = userService.getProfile(userId);
        return ResponseEntity.ok(resp);
    }

    // Cập nhật profile (info + ảnh)
    @Operation(
            summary = "Cập nhật hồ sơ (thông tin + ảnh)",
            description = "Nhận multipart/form-data gồm 2 phần: 'data' (JSON của ProfileUpdateRequest) và các file ảnh tùy chọn: 'avatar', 'nationalIdImage', 'driverLicenseImage'."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cập nhật thành công",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = ProfileResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "401", description = "Chưa xác thực hoặc token không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền truy cập")
    })
    @PatchMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileResponse> updateMe(
            @Parameter(
                    description = "JSON của ProfileUpdateRequest, gửi dưới dạng phần 'data' trong multipart",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProfileUpdateRequest.class),
                            examples = @ExampleObject(
                                    name = "ProfileUpdate JSON",
                                    value = "{\n  \"fullName\": \"Nguyen Van A\",\n  \"email\": \"a@example.com\",\n  \"phone\": \"+84123456789\",\n  \"nationalId\": \"012345678901\",\n  \"driverLicense\": \"B2-123456\"\n}"
                            )
                    )
            )
            @RequestPart(value = "data", required = false) ProfileUpdateRequest data,
            @Parameter(description = "Ảnh đại diện (file ảnh)",
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary")))
            @RequestPart(value = "avatar", required = false) MultipartFile avatar,
            @Parameter(description = "Ảnh CCCD/CMND (file ảnh)")
            @RequestPart(value = "nationalIdImage", required = false) MultipartFile nationalIdImage,
            @Parameter(description = "Ảnh Giấy phép lái xe (file ảnh)")
            @RequestPart(value = "driverLicenseImage", required = false) MultipartFile driverLicenseImage) {

        Long userId = getCurrentUserId();
        ProfileUpdateRequest req = (data == null ? new ProfileUpdateRequest() : data);
        ProfileResponse resp = userService.updateProfile(userId, req, avatar, nationalIdImage, driverLicenseImage);
        return ResponseEntity.ok(resp);
    }

    // Cập nhật profile JSON only (không upload ảnh)
    @Operation(
            summary = "Cập nhật hồ sơ bằng JSON (không kèm ảnh)",
            description = "Gửi body application/json theo schema ProfileUpdateRequest."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cập nhật thành công",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProfileResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "401", description = "Chưa xác thực hoặc token không hợp lệ"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập")
    })
    @PatchMapping(value = "/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProfileResponse> updateMeJson(
            @Parameter(description = "Nội dung JSON cập nhật hồ sơ",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProfileUpdateRequest.class),
                            examples = @ExampleObject(
                                    name = "ProfileUpdate JSON",
                                    value = "{\n  \"fullName\": \"Nguyen Van A\",\n  \"email\": \"a@example.com\",\n  \"phone\": \"+84123456789\",\n  \"nationalId\": \"012345678901\",\n  \"driverLicense\": \"B2-123456\"\n}"
                            )
                    )
            )
            @RequestBody ProfileUpdateRequest data) {
        Long userId = getCurrentUserId();
        ProfileUpdateRequest req = (data == null ? new ProfileUpdateRequest() : data);
        ProfileResponse resp = userService.updateProfile(userId, req, null, null, null);
        return ResponseEntity.ok(resp);
    }

    // helper: lấy id user hiện tại từ token
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserPrincipal p = (CustomUserPrincipal) auth.getPrincipal();
        return p.getId();
    }
}