package spring.internship.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.internship.model.Teacher;

public interface TeacherService {

    Page<Teacher> search(String keyword, int page);

    List<Teacher> findAll();

    Teacher findById(Long id);

    // crée aussi le compte de connexion (rôle TEACHER, mot de passe chiffré)
    Teacher create(Teacher teacher, String username, String initialPassword);

    Teacher update(Teacher teacher);

    // refusé si l'enseignant encadre un stage
    void delete(Long id);
}
