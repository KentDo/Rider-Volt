package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "accounts", schema = "public")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false)
    private String email;

    @NotNull
    @Column(nullable = false)
    private String password;

    private String avatar;
    private String cccdUrl;
    private String gplxUrl;
    private String name;
    private String phone;

    @OneToMany(mappedBy = "renter")
    private Set<Billing> billings = new LinkedHashSet<>();

    @OneToOne(mappedBy = "staff")
    private Station station;

    // ✅ Không cần @TypeDef
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "accounts_role")
    @ColumnDefault("'RENTER'::accounts_role")
    private AccountRole role = AccountRole.RENTER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "accounts_status")
    @ColumnDefault("'INACTIVE'::accounts_status")
    private AccountStatus status = AccountStatus.INACTIVE;

    @Column(name = "phone_verified")
    @ColumnDefault("false")
    private boolean phoneVerified = false;

    public boolean isPhoneVerified() {
        return phoneVerified;
    }

    public void setPhoneVerified(boolean b) {}
}
