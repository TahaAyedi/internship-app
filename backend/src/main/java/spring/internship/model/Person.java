package spring.internship.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// classe mère (non entité) : attributs communs aux étudiants et aux enseignants
@MappedSuperclass
public abstract class Person {

    @Id
    @GeneratedValue
    protected Long id;

    @NotBlank
    @Size(max = 50)
    @Column(length = 50)
    protected String firstName;

    @NotBlank
    @Size(max = 50)
    @Column(length = 50)
    protected String lastName;

    @NotBlank
    @Email
    @Size(max = 100)
    @Column(length = 100, unique = true)
    protected String email;

    // compte de connexion, créé et supprimé avec la personne
    @OneToOne(cascade = CascadeType.ALL)
    protected User user;

    protected Person() {
    }

    protected Person(String firstName, String lastName, String email, User user) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.user = user;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
