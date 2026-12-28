package spring.internship.service;

import java.util.List;

import spring.internship.model.Deliverable;

// lecture : enseignant et étudiant du stage ; écriture : étudiant uniquement
public interface DeliverableService {

    List<Deliverable> findByInternship(Long internshipId, String username);

    Deliverable create(Long internshipId, String title, String description, String url, String username);

    void delete(Long deliverableId, String username);
}
