package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Station;

@Repository
public interface StationRepository extends JpaRepository<Station, Long> {
}
