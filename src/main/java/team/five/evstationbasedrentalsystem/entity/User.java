package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter @Setter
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
    private String status = "ACTIVE";
}
