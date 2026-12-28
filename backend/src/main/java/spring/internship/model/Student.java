package spring.internship.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
public class Student extends Person {

    @NotBlank
    @Size(max = 20)
    @Column(length = 20, unique = true)
    private String studentNumber;

    @Size(max = 100)
    @Column(length = 100)
    private String program;

    public Student() {
    }

    public Student(String firstName, String lastName, String email, User user, String studentNumber, String program) {
        super(firstName, lastName, email, user);
        this.studentNumber = studentNumber;
        this.program = program;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }
}
