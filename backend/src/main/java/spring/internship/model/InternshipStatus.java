package spring.internship.model;

public enum InternshipStatus {
    PLANNED("Planned"), IN_PROGRESS("In progress"), COMPLETED("Completed");

    // texte affiché dans les pages
    private final String label;

    InternshipStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
