package com.airtribe.learntrack.entity;

/**
 * Optional Trainer entity to demonstrate inheritance alongside Student.
 */
public class Trainer extends Person {
    private String specialization;

    public Trainer() {
        super();
    }

    public Trainer(int id, String firstName, String lastName, String email, String specialization) {
        super(id, firstName, lastName, email);
        this.specialization = specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public String getDisplayName() {
        return "[Trainer] " + getFirstName() + " " + getLastName()
                + " - " + specialization;
    }

    @Override
    public String toString() {
        return "Trainer{id=" + getId()
                + ", name='" + getFirstName() + " " + getLastName() + "'"
                + ", email='" + getEmail() + "'"
                + ", specialization='" + specialization + "'}";
    }
}
