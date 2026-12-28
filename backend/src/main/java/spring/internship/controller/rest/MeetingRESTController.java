package spring.internship.controller.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.internship.dto.MeetingDto;
import spring.internship.dto.MeetingRequest;
import spring.internship.service.MeetingService;

// Réunions de suivi : gérées par l'enseignant, visibles par l'étudiant
@RestController
@RequestMapping("/api")
public class MeetingRESTController {

    private final MeetingService meetingService;

    public MeetingRESTController(MeetingService meetingService) {
        this.meetingService = meetingService;
    }

    @GetMapping("/internships/{internshipId}/meetings")
    public List<MeetingDto> getMeetings(@PathVariable Long internshipId, Principal principal) {
        return meetingService.findByInternship(internshipId, principal.getName()).stream()
                .map(MeetingDto::from).toList();
    }

    @PostMapping("/internships/{internshipId}/meetings")
    @ResponseStatus(HttpStatus.CREATED)
    public MeetingDto addMeeting(@PathVariable Long internshipId, @Valid @RequestBody MeetingRequest request,
            Principal principal) {
        return MeetingDto.from(meetingService.create(internshipId, request.dateTime(), request.location(),
                request.notes(), principal.getName()));
    }

    @PutMapping("/meetings/{id}")
    public MeetingDto updateMeeting(@PathVariable Long id, @Valid @RequestBody MeetingRequest request,
            Principal principal) {
        return MeetingDto.from(meetingService.update(id, request.dateTime(), request.location(), request.notes(),
                principal.getName()));
    }

    @DeleteMapping("/meetings/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMeeting(@PathVariable Long id, Principal principal) {
        meetingService.delete(id, principal.getName());
    }
}
