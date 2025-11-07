package team.five.evstationbasedrentalsystem.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(
        name = "stations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_station_name", columnNames = "name")
        }
)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên trạm sạc / điểm thuê */
    @NotBlank(message = "Station name cannot be blank")
    @Size(min = 3, max = 100, message = "Station name must be between 3 and 100 characters")
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    /** Nhân viên phụ trách trạm */
    @NotNull(message = "Staff account must be assigned to a station")
    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "staff_id", nullable = false)
    @JsonManagedReference
    @JsonIgnoreProperties({"station", "billings", "hibernateLazyInitializer", "handler"})
    private Account staff;

    /** Địa chỉ cụ thể của trạm */
    @NotBlank(message = "Address cannot be blank")
    @Size(min = 5, max = 255, message = "Address must be between 5 and 255 characters")
    @Column(name = "address", nullable = false, length = 255)
    private String address;

    /** Danh sách các xe thuộc trạm */
    @OneToMany(mappedBy = "station")
    @JsonIgnoreProperties({"station", "billings", "hibernateLazyInitializer", "handler"})
    private Set<Vehicle> vehicles = new LinkedHashSet<>();
}
