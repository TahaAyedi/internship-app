package spring.internship.service;

import java.util.List;

import spring.internship.model.Observation;
import spring.internship.model.ObservationType;

// lecture : enseignant et étudiant du stage ; écriture : enseignant uniquement
public interface ObservationService {

    List<Observation> findByInternship(Long internshipId, String username);

    Observation create(Long internshipId, ObservationType type, String content, String username);
}
