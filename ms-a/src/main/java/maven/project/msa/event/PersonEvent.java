package maven.project.msa.event;

import java.time.LocalDate;

public class PersonEvent {
    private Long personId;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;

    // Constructors, getters, setters...
    public PersonEvent() {}

    public PersonEvent(Long personId, String nom, String prenom, LocalDate dateNaissance) {
        this.personId = personId;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
    }

    // Getters and Setters
    public Long getPersonId() { return personId; }
    public void setPersonId(Long personId) { this.personId = personId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
}