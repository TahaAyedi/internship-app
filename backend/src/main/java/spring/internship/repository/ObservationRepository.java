package spring.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.internship.model.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByInternshipIdOrderByCreatedAtDesc(Long internshipId);
}
