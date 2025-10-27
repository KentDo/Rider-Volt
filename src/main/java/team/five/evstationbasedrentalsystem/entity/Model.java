package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import team.five.evstationbasedrentalsystem.enums.ModelType;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "models")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "vehicles"})
public class Model {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ColumnDefault("''")
    private String name;

    @NotNull
    private BigDecimal pricePerDay;

    @NotNull
    private String photoUrl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "models_type")
    private ModelType type;

    @OneToMany(mappedBy = "model")
    @JsonIgnoreProperties("model")
    private Set<Vehicle> vehicles = new LinkedHashSet<>();
}
