package spring.internship.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.model.Internship;
import spring.internship.model.Observation;
import spring.internship.model.ObservationType;
import spring.internship.repository.ObservationRepository;
import spring.internship.service.ObservationService;

@Service
@Transactional
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final InternshipAccess access;

    public ObservationServiceImpl(ObservationRepository observationRepository, InternshipAccess access) {
        this.observationRepository = observationRepository;
        this.access = access;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findByInternship(Long internshipId, String username) {
        access.asMember(internshipId, username);
        return observationRepository.findByInternshipIdOrderByCreatedAtDesc(internshipId);
    }

    @Override
    public Observation create(Long internshipId, ObservationType type, String content, String username) {
        Internship internship = access.asTeacher(internshipId, username);
        return observationRepository.save(new Observation(type, content, internship));
    }
}
