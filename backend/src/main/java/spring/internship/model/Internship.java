package spring.internship.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
public class Internship {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(length = 200)
    private String subject;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    // VARCHAR et non ENUM MySQL, pour pouvoir ajouter une valeur plus tard
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20)
    private InternshipStatus status = InternshipStatus.PLANNED;

    // un étudiant a un seul stage
    @NotNull
    @OneToOne(optional = false)
    private Student student;

    @NotNull
    @ManyToOne(optional = false)
    private Teacher teacher;

    @NotNull
    @ManyToOne(optional = false)
    private Company company;

    // les éléments du suivi sont supprimés avec le stage
    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL)
    @OrderBy("position")
    private Collection<Step> steps = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL)
    @OrderBy("dateTime")
    private Collection<Meeting> meetings = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL)
    @OrderBy("createdAt DESC")
    private Collection<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL)
    @OrderBy("submittedAt DESC")
    private Collection<Deliverable> deliverables = new ArrayList<>();

    public Internship() {
    }

    public Internship(String subject, LocalDate startDate, LocalDate endDate, InternshipStatus status,
            Student student, Teacher teacher, Company company) {
        this.subject = subject;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.student = student;
        this.teacher = teacher;
        this.company = company;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    // part du temps écoulé entre le début et la fin, de 0 à 100 %
    public long getElapsedPercent() {
        long total = ChronoUnit.DAYS.between(startDate, endDate);
        long elapsed = ChronoUnit.DAYS.between(startDate, LocalDate.now());
        return total <= 0 ? 0 : Math.max(0, Math.min(100, elapsed * 100 / total));
    }

    public InternshipStatus getStatus() {
        return status;
    }

    public void setStatus(InternshipStatus status) {
        this.status = status;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Collection<Step> getSteps() {
        return steps;
    }

    public void setSteps(Collection<Step> steps) {
        this.steps = steps;
    }

    public Collection<Meeting> getMeetings() {
        return meetings;
    }

    public void setMeetings(Collection<Meeting> meetings) {
        this.meetings = meetings;
    }

    public Collection<Observation> getObservations() {
        return observations;
    }

    public void setObservations(Collection<Observation> observations) {
        this.observations = observations;
    }

    public Collection<Deliverable> getDeliverables() {
        return deliverables;
    }

    public void setDeliverables(Collection<Deliverable> deliverables) {
        this.deliverables = deliverables;
    }
}
