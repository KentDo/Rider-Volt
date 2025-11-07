package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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

    /** Tên dòng xe */
    @NotBlank(message = "Model name cannot be blank")
    @Size(min = 2, max = 100, message = "Model name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    /** Giá thuê mỗi ngày (đơn vị VNĐ) */
    @NotNull(message = "Price per day is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price per day must be greater than 0")
    @Digits(integer = 12, fraction = 2, message = "Price format invalid (max 12 digits, 2 decimals)")
    @Column(name = "price_per_day", nullable = false, precision = 14, scale = 2)
    private BigDecimal pricePerDay;

    /** Ảnh đại diện dòng xe */
    @NotBlank(message = "Photo URL cannot be blank")
    @Size(max = 255, message = "Photo URL too long (max 255 characters)")
    @Pattern(
            regexp = "^(http|https)://.*$",
            message = "Photo URL must start with http:// or https://"
    )
    @Column(name = "photo_url", nullable = false, length = 255)
    private String photoUrl;

    /** Loại xe (ModelType enum: BIKE, SCOOTER, CAR, v.v.) */
    @NotNull(message = "Model type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "type", columnDefinition = "models_type", nullable = false)
    private ModelType type;

    /** Danh sách xe thuộc dòng model này */
    @OneToMany(mappedBy = "model", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("model")
    private Set<Vehicle> vehicles = new LinkedHashSet<>();
}
