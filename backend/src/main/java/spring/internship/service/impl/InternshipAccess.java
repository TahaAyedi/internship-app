package spring.internship.service.impl;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import spring.internship.exception.NotFoundException;
import spring.internship.model.Internship;
import spring.internship.model.Person;
import spring.internship.repository.InternshipRepository;

// vérifie que l'utilisateur connecté a le droit d'agir sur un stage
@Component
class InternshipAccess {

    private final InternshipRepository internshipRepository;

    InternshipAccess(InternshipRepository internshipRepository) {
        this.internshipRepository = internshipRepository;
    }

    // lecture : l'encadrant ou l'étudiant du stage
    Internship asMember(Long internshipId, String username) {
        Internship internship = find(internshipId);
        check(isAccountOf(internship.getTeacher(), username) || isAccountOf(internship.getStudent(), username));
        return internship;
    }

    Internship asTeacher(Long internshipId, String username) {
        Internship internship = find(internshipId);
        check(isAccountOf(internship.getTeacher(), username));
        return internship;
    }

    Internship asStudent(Long internshipId, String username) {
        Internship internship = find(internshipId);
        check(isAccountOf(internship.getStudent(), username));
        return internship;
    }

    private Internship find(Long id) {
        return internshipRepository.findById(id).orElseThrow(() -> new NotFoundException("Internship not found"));
    }

    private boolean isAccountOf(Person person, String username) {
        return person.getUser() != null && person.getUser().getUsername().equals(username);
    }

    private void check(boolean allowed) {
        if (!allowed) {
            throw new AccessDeniedException("Access denied");
        }
    }
}
