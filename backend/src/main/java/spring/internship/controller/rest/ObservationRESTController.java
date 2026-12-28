package spring.internship.controller.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.internship.dto.ObservationDto;
import spring.internship.dto.ObservationRequest;
import spring.internship.service.ObservationService;

// Observations et recommandations : ajoutées par l'enseignant, consultées par l'étudiant
@RestController
@RequestMapping("/api/internships/{internshipId}/observations")
public class ObservationRESTController {

    private final ObservationService observationService;

    public ObservationRESTController(ObservationService observationService) {
        this.observationService = observationService;
    }

    @GetMapping
    public List<ObservationDto> getObservations(@PathVariable Long internshipId, Principal principal) {
        return observationService.findByInternship(internshipId, principal.getName()).stream()
                .map(ObservationDto::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDto addObservation(@PathVariable Long internshipId,
            @Valid @RequestBody ObservationRequest request, Principal principal) {
        return ObservationDto.from(
                observationService.create(internshipId, request.type(), request.content(), principal.getName()));
    }
}
