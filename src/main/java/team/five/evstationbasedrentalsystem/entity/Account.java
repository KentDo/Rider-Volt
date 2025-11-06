package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.ColumnTransformer;
import team.five.evstationbasedrentalsystem.enums.AccountRole;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "accounts")
@DynamicInsert
@DynamicUpdate
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "billings", "station"})
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================
    // BASIC FIELDS
    // =========================

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Size(max = 255, message = "Avatar URL too long (max 255 characters)")
    @Column(name = "avatar", length = 255)
    private String avatar;

    @Size(max = 255, message = "CCCD URL too long (max 255 characters)")
    @Column(name = "cccd_url", length = 255)
    private String cccdUrl;

    @Size(max = 255, message = "GPLX URL too long (max 255 characters)")
    @Column(name = "gplx_url", length = 255)
    private String gplxUrl;

    @NotBlank(message = "Name cannot be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Phone cannot be blank")
    @Pattern(
            regexp = "^(\\+84|0)[0-9]{9}$",
            message = "Invalid Vietnamese phone number (must start with 0 or +84 and have 10 digits)"
    )
    @Column(name = "phone", nullable = false, unique = true, length = 15)
    private String phone;

    // =========================
    // ENUMS
    // =========================
    @Enumerated(EnumType.STRING)
    @ColumnTransformer(write = "?::accounts_role")
    @Column(nullable = false, columnDefinition = "accounts_role")
    @ColumnDefault("'RENTER'::accounts_role")
    private AccountRole role = AccountRole.RENTER;

    @NotBlank(message = "Status cannot be blank")
    @Column(nullable = false)
    @ColumnDefault("'INACTIVE'")
    private String status = "INACTIVE";

    // =========================
    // EXTRA ATTRIBUTES
    // =========================
    @Column(name = "phone_verified", nullable = false)
    @ColumnDefault("false")
    private boolean phoneVerified = false;

    @Min(value = 0, message = "Risk score must be >= 0")
    @Max(value = 100, message = "Risk score must be <= 100")
    @Column(name = "risk_score", nullable = false)
    private int riskScore = 0;

    // =========================
    // RELATIONSHIPS
    // =========================
    @OneToMany(mappedBy = "renter")
    @JsonIgnoreProperties({"renter", "vehicle"})
    private Set<Billing> billings = new LinkedHashSet<>();

    @OneToOne(mappedBy = "staff")
    @JsonIgnoreProperties({"staff", "vehicles"})
    private Station station;
}
