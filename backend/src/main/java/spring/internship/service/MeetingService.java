package spring.internship.service;

import java.time.LocalDateTime;
import java.util.List;

import spring.internship.model.Meeting;

// lecture : enseignant et étudiant du stage ; écriture : enseignant uniquement
public interface MeetingService {

    List<Meeting> findByInternship(Long internshipId, String username);

    Meeting create(Long internshipId, LocalDateTime dateTime, String location, String notes, String username);

    Meeting update(Long meetingId, LocalDateTime dateTime, String location, String notes, String username);

    void delete(Long meetingId, String username);
}
