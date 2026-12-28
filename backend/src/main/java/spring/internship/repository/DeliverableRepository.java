package spring.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.internship.model.Deliverable;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {

    List<Deliverable> findByInternshipIdOrderBySubmittedAtDesc(Long internshipId);
}
