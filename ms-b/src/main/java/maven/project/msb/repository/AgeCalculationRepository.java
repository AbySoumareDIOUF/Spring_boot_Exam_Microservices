package maven.project.msb.repository;

import maven.project.msb.model.AgeCalculation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AgeCalculationRepository extends JpaRepository<AgeCalculation, Long> {
    Optional<AgeCalculation> findByPersonId(Long personId);
    boolean existsByPersonId(Long personId);
}