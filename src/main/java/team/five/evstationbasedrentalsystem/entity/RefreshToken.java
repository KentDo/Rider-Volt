package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Getter
@Setter
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã token JWT refresh */
    @NotBlank(message = "Token cannot be blank")
    @Size(min = 32, max = 512, message = "Token length must be between 32 and 512 characters")
    @Column(nullable = false, unique = true, length = 512)
    private String token;

    /** Tài khoản sở hữu token */
    @NotNull(message = "Account must not be null")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    @JsonIgnoreProperties({"refreshTokens"})
    private Account account;

    /** Thời gian hết hạn token */
    @NotNull(message = "Expiration time is required")
    @Future(message = "Expiration time must be in the future")
    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    /** Token đã bị thu hồi hay chưa */
    @Column(nullable = false)
    private boolean revoked = false;
}
