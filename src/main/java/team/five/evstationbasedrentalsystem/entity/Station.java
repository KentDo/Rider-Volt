package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "stations")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ColumnDefault("''")
    @Column(name = "name", nullable = false)
    private String name;

    // ✅ Liên kết staff (Account) - hiển thị một chiều, tránh vòng lặp
    @NotNull
    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "staff_id", nullable = false)
    @JsonManagedReference
    @JsonIgnoreProperties({"station", "billings", "hibernateLazyInitializer", "handler"})
    private Account staff;

    @NotNull
    @ColumnDefault("''")
    @Column(name = "address", nullable = false)
    private String address;

    @OneToMany(mappedBy = "station")
    @JsonIgnoreProperties({"station", "billings", "hibernateLazyInitializer", "handler"})
    private Set<Vehicle> vehicles = new LinkedHashSet<>();
}
