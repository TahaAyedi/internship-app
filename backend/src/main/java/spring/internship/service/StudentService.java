package spring.internship.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.internship.model.Student;

public interface StudentService {

    Page<Student> search(String keyword, int page);

    List<Student> findAll();

    List<Student> findWithoutInternship();

    Student findById(Long id);

    // crée aussi le compte de connexion (rôle STUDENT, mot de passe chiffré)
    Student create(Student student, String username, String initialPassword);

    Student update(Student student);

    // refusé si l'étudiant a un stage
    void delete(Long id);
}
