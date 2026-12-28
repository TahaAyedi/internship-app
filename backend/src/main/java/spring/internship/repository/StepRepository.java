package spring.internship.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.internship.model.Step;
import spring.internship.model.StepStatus;

public interface StepRepository extends JpaRepository<Step, Long> {

    List<Step> findByInternshipIdOrderByPosition(Long internshipId);

    // dernière étape, pour calculer la position suivante
    Optional<Step> findFirstByInternshipIdOrderByPositionDesc(Long internshipId);

    long countByInternshipId(Long internshipId);

    long countByInternshipIdAndStatus(Long internshipId, StepStatus status);
}
