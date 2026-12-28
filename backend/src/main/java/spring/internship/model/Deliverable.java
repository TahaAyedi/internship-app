package spring.internship.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// livrable : informations et/ou lien (pas de fichier)
@Entity
public class Deliverable {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(length = 100)
    private String title;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    @Size(max = 500)
    @Column(length = 500)
    private String url;

    @Column(nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    @ManyToOne(optional = false)
    private Internship internship;

    public Deliverable() {
    }

    public Deliverable(String title, String description, String url, Internship internship) {
        this.title = title;
        this.description = description;
        this.url = url;
        this.internship = internship;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Internship getInternship() {
        return internship;
    }

    public void setInternship(Internship internship) {
        this.internship = internship;
    }
}
