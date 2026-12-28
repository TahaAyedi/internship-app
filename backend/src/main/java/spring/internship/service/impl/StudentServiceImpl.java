package spring.internship.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.exception.BusinessException;
import spring.internship.exception.NotFoundException;
import spring.internship.model.Student;
import spring.internship.model.User;
import spring.internship.repository.InternshipRepository;
import spring.internship.repository.StudentRepository;
import spring.internship.service.StudentService;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final InternshipRepository internshipRepository;
    private final AccountFactory accountFactory;

    public StudentServiceImpl(StudentRepository studentRepository, InternshipRepository internshipRepository,
            AccountFactory accountFactory) {
        this.studentRepository = studentRepository;
        this.internshipRepository = internshipRepository;
        this.accountFactory = accountFactory;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Student> search(String keyword, int page) {
        return studentRepository.search(Paging.keyword(keyword), Paging.of(page, "lastName", "firstName"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findAll() {
        return studentRepository.findAll(Sort.by("lastName", "firstName"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> findWithoutInternship() {
        return studentRepository.findWithoutInternship();
    }

    @Override
    @Transactional(readOnly = true)
    public Student findById(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new NotFoundException("Student not found"));
    }

    @Override
    public Student create(Student student, String username, String initialPassword) {
        checkUnique(student, null);
        User account = accountFactory.newAccount(username, initialPassword, "STUDENT");
        return studentRepository.save(new Student(student.getFirstName(), student.getLastName(), student.getEmail(),
                account, student.getStudentNumber(), student.getProgram()));
    }

    // le compte de connexion n'est pas modifié
    @Override
    public Student update(Student student) {
        Student existing = findById(student.getId());
        checkUnique(student, existing.getId());
        existing.setFirstName(student.getFirstName());
        existing.setLastName(student.getLastName());
        existing.setEmail(student.getEmail());
        existing.setStudentNumber(student.getStudentNumber());
        existing.setProgram(student.getProgram());
        return existing;
    }

    @Override
    public void delete(Long id) {
        Student student = findById(id);
        if (internshipRepository.existsByStudentId(id)) {
            throw new BusinessException("This student has an internship. Delete the internship first");
        }
        studentRepository.delete(student);
    }

    // ownId : la personne modifiée peut garder ses propres valeurs
    private void checkUnique(Student student, Long ownId) {
        if (usedByAnother(studentRepository.findByEmailIgnoreCase(student.getEmail()), ownId)) {
            throw new BusinessException("Another student already uses this email");
        }
        if (usedByAnother(studentRepository.findByStudentNumberIgnoreCase(student.getStudentNumber()), ownId)) {
            throw new BusinessException("Another student already uses this student number");
        }
    }

    private boolean usedByAnother(Optional<Student> found, Long ownId) {
        return found.isPresent() && !found.get().getId().equals(ownId);
    }
}
