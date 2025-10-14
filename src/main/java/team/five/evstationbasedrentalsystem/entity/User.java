package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.*;
import team.five.evstationbasedrentalsystem.enums.UserStatus;

import java.util.List;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="user_id")
    private Long id;

    @Column(name="full_name",nullable=false)
    private String fullName;

    @Column(unique = true, nullable=false)
    private String email;

    @Column(name="password_hash", nullable=false)
    private String passwordHash;

    @Column
    private String phone;

    @Column
    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.ACTIVE;

    private String nationalId;      // e.g. CCCD
    private String driverLicense;   // e.g. GPLX

    @Column(name = "profile_picture")
    private String profilePicture;  // full URL (Cloudinary or static)

    @Column(name = "avatar_filename")
    private String avatarPublicId;  // Cloudinary public ID or stored filename

    // NEW: URL ảnh CCCD/CMND và GPLX
    @Column(name = "national_id_image", length = 500)
    private String nationalIdImageUrl;

    @Column(name = "driver_license_image", length = 500)
    private String driverLicenseImageUrl;

    private boolean emailVerified = false;

    @Version
    @Column(name = "version")
    private long version; // optimistic locking

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings;
}