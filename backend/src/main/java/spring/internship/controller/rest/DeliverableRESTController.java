package spring.internship.controller.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.internship.dto.DeliverableDto;
import spring.internship.dto.DeliverableRequest;
import spring.internship.service.DeliverableService;

// Livrables : déposés par l'étudiant, consultés par l'enseignant
@RestController
@RequestMapping("/api")
public class DeliverableRESTController {

    private final DeliverableService deliverableService;

    public DeliverableRESTController(DeliverableService deliverableService) {
        this.deliverableService = deliverableService;
    }

    @GetMapping("/internships/{internshipId}/deliverables")
    public List<DeliverableDto> getDeliverables(@PathVariable Long internshipId, Principal principal) {
        return deliverableService.findByInternship(internshipId, principal.getName()).stream()
                .map(DeliverableDto::from).toList();
    }

    @PostMapping("/internships/{internshipId}/deliverables")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliverableDto addDeliverable(@PathVariable Long internshipId,
            @Valid @RequestBody DeliverableRequest request, Principal principal) {
        return DeliverableDto.from(deliverableService.create(internshipId, request.title(), request.description(),
                request.url(), principal.getName()));
    }

    @DeleteMapping("/deliverables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDeliverable(@PathVariable Long id, Principal principal) {
        deliverableService.delete(id, principal.getName());
    }
}
