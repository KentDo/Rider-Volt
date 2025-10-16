package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Model;

@Repository
public interface ModelRepository extends JpaRepository<Model, Long> {
    // Additional query methods can be added as needed
}
