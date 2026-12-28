package spring.internship.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
public class Company {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(length = 100)
    private String name;

    @Size(max = 200)
    @Column(length = 200)
    private String address;

    @Size(max = 100)
    @Column(length = 100)
    private String contactName;

    @Email
    @Size(max = 100)
    @Column(length = 100)
    private String contactEmail;

    @OneToMany(mappedBy = "company")
    private Collection<Internship> internships = new ArrayList<>();

    public Company() {
    }

    public Company(String name, String address, String contactName, String contactEmail) {
        this.name = name;
        this.address = address;
        this.contactName = contactName;
        this.contactEmail = contactEmail;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public Collection<Internship> getInternships() {
        return internships;
    }

    public void setInternships(Collection<Internship> internships) {
        this.internships = internships;
    }
}
