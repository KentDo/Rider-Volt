package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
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
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @Column(name = "email", nullable = false, length = Integer.MAX_VALUE, unique = true)
    private String email;

    @NotNull
    @Column(name = "password", nullable = false, length = Integer.MAX_VALUE)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "accounts_status", updatable = false)
    private AccountStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, columnDefinition = "accounts_role", updatable = false)
    private AccountRole role;

    @Column(name = "avatar", length = Integer.MAX_VALUE)
    private String avatar;

    @Column(name = "cccd_url", length = Integer.MAX_VALUE)
    private String cccdUrl;

    @Column(name = "gplx_url", length = Integer.MAX_VALUE)
    private String gplxUrl;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @Column(name = "phone", nullable = false, length = Integer.MAX_VALUE)
    private String phone;

    @OneToMany(mappedBy = "renter")
    private Set<Billing> billings = new LinkedHashSet<>();

    @OneToOne(mappedBy = "staff")
    private Station station;
}
