package spring.internship.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.exception.NotFoundException;
import spring.internship.model.Deliverable;
import spring.internship.model.Internship;
import spring.internship.repository.DeliverableRepository;
import spring.internship.service.DeliverableService;

@Service
@Transactional
public class DeliverableServiceImpl implements DeliverableService {

    private final DeliverableRepository deliverableRepository;
    private final InternshipAccess access;

    public DeliverableServiceImpl(DeliverableRepository deliverableRepository, InternshipAccess access) {
        this.deliverableRepository = deliverableRepository;
        this.access = access;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Deliverable> findByInternship(Long internshipId, String username) {
        access.asMember(internshipId, username);
        return deliverableRepository.findByInternshipIdOrderBySubmittedAtDesc(internshipId);
    }

    @Override
    public Deliverable create(Long internshipId, String title, String description, String url, String username) {
        Internship internship = access.asStudent(internshipId, username);
        return deliverableRepository.save(new Deliverable(title, description, url, internship));
    }

    @Override
    public void delete(Long deliverableId, String username) {
        Deliverable deliverable = deliverableRepository.findById(deliverableId)
                .orElseThrow(() -> new NotFoundException("Deliverable not found"));
        Internship internship = access.asStudent(deliverable.getInternship().getId(), username);
        // le retirer aussi de la liste du stage, sinon la cascade peut annuler la suppression
        internship.getDeliverables().remove(deliverable);
        deliverableRepository.delete(deliverable);
    }
}
