package team.five.evstationbasedrentalsystem.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "models")
public class Model {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ColumnDefault("''")
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @Column(name = "price_per_day", nullable = false)
    private BigDecimal pricePerDay;

    @NotNull
    @Column(name = "photo_url", nullable = false, length = Integer.MAX_VALUE)
    private String photoUrl;

    @NotNull
    @Column(name = "type", nullable = false, length = Integer.MAX_VALUE)
    private String type;

    @OneToMany(mappedBy = "model")
    private Set<Vehicle> vehicles = new LinkedHashSet<>();
}