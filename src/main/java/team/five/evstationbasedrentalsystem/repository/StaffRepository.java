package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.five.evstationbasedrentalsystem.entity.Staff;
import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff, Long> {
    Optional<Staff> findById(Long id);
    Optional<Staff> findByEmail(String email);
}