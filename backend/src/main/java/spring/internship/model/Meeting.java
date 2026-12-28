package spring.internship.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// réunion de suivi
@Entity
public class Meeting {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull
    private LocalDateTime dateTime;

    @Size(max = 200)
    @Column(length = 200)
    private String location;

    @Size(max = 2000)
    @Column(length = 2000)
    private String notes;

    @ManyToOne(optional = false)
    private Internship internship;

    public Meeting() {
    }

    public Meeting(LocalDateTime dateTime, String location, String notes, Internship internship) {
        this.dateTime = dateTime;
        this.location = location;
        this.notes = notes;
        this.internship = internship;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Internship getInternship() {
        return internship;
    }

    public void setInternship(Internship internship) {
        this.internship = internship;
    }
}
