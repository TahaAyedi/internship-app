package spring.internship.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.internship.model.Meeting;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    List<Meeting> findByInternshipIdOrderByDateTime(Long internshipId);
}
