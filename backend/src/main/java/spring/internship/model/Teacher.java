package spring.internship.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;

@Entity
public class Teacher extends Person {

    @Size(max = 100)
    @Column(length = 100)
    private String department;

    public Teacher() {
    }

    public Teacher(String firstName, String lastName, String email, User user, String department) {
        super(firstName, lastName, email, user);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}
