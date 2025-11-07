package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.DashboardSummary;

import java.util.Optional;

@Repository
public interface DashboardSummaryRepository extends JpaRepository<DashboardSummary, Short> {
    Optional<DashboardSummary> findTopByOrderByLastUpdatedDesc();
}
