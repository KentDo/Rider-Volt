package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;
import team.five.evstationbasedrentalsystem.util.AccountRoleConverter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ColumnDefault("''")
    @Column(name = "email", nullable = false, length = Integer.MAX_VALUE)
    private String email;

    @NotNull
    @ColumnDefault("''")
    @Column(name = "password", nullable = false, length = Integer.MAX_VALUE)
    private String password;

    @ColumnDefault("''")
    @Column(name = "avatar", length = Integer.MAX_VALUE)
    private String avatar;

    @ColumnDefault("''")
    @Column(name = "cccd_url", length = Integer.MAX_VALUE)
    private String cccdUrl;

    @ColumnDefault("''")
    @Column(name = "gplx_url", length = Integer.MAX_VALUE)
    private String gplxUrl;

    @NotNull
    @ColumnDefault("''")
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @ColumnDefault("''")
    @Column(name = "phone", nullable = false, length = Integer.MAX_VALUE)
    private String phone;

    @OneToMany(mappedBy = "renter")
    private Set<Billing> billings = new LinkedHashSet<>();
    @OneToOne(mappedBy = "staff")
    private Station station;

    @NotNull
    @ColumnDefault("'RENTER'")
    @Column(name = "role", nullable = false)
    @Convert(converter = AccountRoleConverter.class)
    private AccountRole role = AccountRole.RENTER;

    @NotNull
    @ColumnDefault("'INACTIVE'")
    @Column(name = "is_active", nullable = false)
    @Enumerated(EnumType.STRING)
    private AccountStatus status = AccountStatus.INACTIVE;
}