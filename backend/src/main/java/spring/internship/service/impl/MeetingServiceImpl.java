package spring.internship.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.exception.NotFoundException;
import spring.internship.model.Internship;
import spring.internship.model.Meeting;
import spring.internship.repository.MeetingRepository;
import spring.internship.service.MeetingService;

@Service
@Transactional
public class MeetingServiceImpl implements MeetingService {

    private final MeetingRepository meetingRepository;
    private final InternshipAccess access;

    public MeetingServiceImpl(MeetingRepository meetingRepository, InternshipAccess access) {
        this.meetingRepository = meetingRepository;
        this.access = access;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Meeting> findByInternship(Long internshipId, String username) {
        access.asMember(internshipId, username);
        return meetingRepository.findByInternshipIdOrderByDateTime(internshipId);
    }

    @Override
    public Meeting create(Long internshipId, LocalDateTime dateTime, String location, String notes, String username) {
        Internship internship = access.asTeacher(internshipId, username);
        return meetingRepository.save(new Meeting(dateTime, location, notes, internship));
    }

    @Override
    public Meeting update(Long meetingId, LocalDateTime dateTime, String location, String notes, String username) {
        Meeting meeting = findAsTeacher(meetingId, username);
        meeting.setDateTime(dateTime);
        meeting.setLocation(location);
        meeting.setNotes(notes);
        return meeting;
    }

    @Override
    public void delete(Long meetingId, String username) {
        Meeting meeting = findAsTeacher(meetingId, username);
        // la retirer aussi de la liste du stage, sinon la cascade peut annuler la suppression
        meeting.getInternship().getMeetings().remove(meeting);
        meetingRepository.delete(meeting);
    }

    private Meeting findAsTeacher(Long meetingId, String username) {
        Meeting meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new NotFoundException("Meeting not found"));
        access.asTeacher(meeting.getInternship().getId(), username);
        return meeting;
    }
}
