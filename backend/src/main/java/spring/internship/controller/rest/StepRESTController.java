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
import spring.internship.dto.CommentRequest;
import spring.internship.dto.StepDto;
import spring.internship.dto.StepRequest;
import spring.internship.service.StepService;

// Étapes de progression. Les droits (enseignant ou étudiant du stage) sont vérifiés par le service
@RestController
@RequestMapping("/api")
public class StepRESTController {

    private final StepService stepService;

    public StepRESTController(StepService stepService) {
        this.stepService = stepService;
    }

    @GetMapping("/internships/{internshipId}/steps")
    public List<StepDto> getSteps(@PathVariable Long internshipId, Principal principal) {
        return stepService.findByInternship(internshipId, principal.getName()).stream().map(StepDto::from).toList();
    }

    // --- enseignant ---

    @PostMapping("/internships/{internshipId}/steps")
    @ResponseStatus(HttpStatus.CREATED)
    public StepDto addStep(@PathVariable Long internshipId, @Valid @RequestBody StepRequest request,
            Principal principal) {
        return StepDto.from(
                stepService.create(internshipId, request.title(), request.dueDate(), principal.getName()));
    }

    @PutMapping("/steps/{id}")
    public StepDto updateStep(@PathVariable Long id, @Valid @RequestBody StepRequest request, Principal principal) {
        return StepDto.from(stepService.update(id, request.title(), request.dueDate(), principal.getName()));
    }

    @DeleteMapping("/steps/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStep(@PathVariable Long id, Principal principal) {
        stepService.delete(id, principal.getName());
    }

    @PutMapping("/steps/{id}/validate")
    public StepDto validateStep(@PathVariable Long id, @Valid @RequestBody CommentRequest request,
            Principal principal) {
        return StepDto.from(stepService.validate(id, request.comment(), principal.getName()));
    }

    @PutMapping("/steps/{id}/return")
    public StepDto returnStep(@PathVariable Long id, @Valid @RequestBody CommentRequest request,
            Principal principal) {
        return StepDto.from(stepService.returnToStudent(id, request.comment(), principal.getName()));
    }

    // --- étudiant ---

    // Déclarer l'avancement
    @PutMapping("/steps/{id}/submit")
    public StepDto submitStep(@PathVariable Long id, @Valid @RequestBody CommentRequest request,
            Principal principal) {
        return StepDto.from(stepService.submit(id, request.comment(), principal.getName()));
    }
}
