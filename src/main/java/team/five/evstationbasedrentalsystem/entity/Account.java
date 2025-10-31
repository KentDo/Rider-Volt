package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.ColumnTransformer;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;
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
    @NotNull
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @NotNull
    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "avatar")
    private String avatar;

    @Column(name = "cccd_url")
    private String cccdUrl;

    @Column(name = "gplx_url")
    private String gplxUrl;

    @NotNull
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Column(name = "phone", nullable = false)
    private String phone;

    // =========================
    // ENUMS
    // =========================
    @Enumerated(EnumType.STRING)
    @ColumnTransformer(write = "?::accounts_role")
    @Column(nullable = false, columnDefinition = "accounts_role")
    @ColumnDefault("'RENTER'::accounts_role")
    private AccountRole role = AccountRole.RENTER;

    @Enumerated(EnumType.STRING)
    @ColumnTransformer(write = "?::accounts_status")
    @Column(nullable = false, columnDefinition = "accounts_status")
    @ColumnDefault("'INACTIVE'::accounts_status")
    private AccountStatus status = AccountStatus.INACTIVE;

    // =========================
    // EXTRA ATTRIBUTES
    // =========================
    @Column(name = "phone_verified")
    @ColumnDefault("false")
    private boolean phoneVerified = false;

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
