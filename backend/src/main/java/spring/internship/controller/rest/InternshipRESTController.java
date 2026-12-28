package spring.internship.controller.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import spring.internship.dto.InternshipDto;
import spring.internship.model.Internship;
import spring.internship.service.InternshipService;

@RestController
@RequestMapping("/api/internships")
public class InternshipRESTController {

    private final InternshipService internshipService;

    public InternshipRESTController(InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    // Stages des étudiants affectés à l'enseignant connecté
    @GetMapping
    @PreAuthorize("hasRole('TEACHER')")
    public List<InternshipDto> getAssignedInternships(Principal principal) {
        return internshipService.findForTeacher(principal.getName()).stream().map(this::toDto).toList();
    }

    // Stage de l'étudiant connecté
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public InternshipDto getMyInternship(Principal principal) {
        return toDto(internshipService.findForStudent(principal.getName()));
    }

    // Un stage : réservé à son encadrant et à son étudiant (vérifié par le service)
    @GetMapping("/{id}")
    public InternshipDto getInternship(@PathVariable Long id, Principal principal) {
        return toDto(internshipService.findAccessible(id, principal.getName()));
    }

    private InternshipDto toDto(Internship internship) {
        return InternshipDto.from(internship, internshipService.calculateProgress(internship));
    }
}
