package com.rh.employee_profil_control;

import jakarta.persistence.*;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Entité pour les questions personnalisées créées par le RH
 * Ces questions sont spécifiques à chaque entreprise et poste
 */
@Entity
@Table(name = "questions_personnalisees")
public class QuestionPersonnalisee {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "poste", nullable = false, length = 100)
    private String poste; // Ex: "Java Developer", "Data Analyst"
    
    @Column(name = "domaine", nullable = false, length = 100)
    private String domaine; // Ex: "Compétences Techniques", "Soft Skills"
    
    @Column(name = "question", nullable = false, columnDefinition = "TEXT")
    private String question; // Le texte de la question
    
    @Column(name = "choix_a", nullable = false, length = 500)
    private String choixA;
    
    @Column(name = "choix_b", nullable = false, length = 500)
    private String choixB;
    
    @Column(name = "choix_c", nullable = false, length = 500)
    private String choixC;
    
    @Column(name = "choix_d", nullable = false, length = 500)
    private String choixD;
    
    @Column(name = "bonne_reponse", nullable = false, length = 1)
    private String bonneReponse; // "A", "B", "C" ou "D"
    
    @Column(name = "cree_par", nullable = false, length = 100)
    private String creePar; // Identifiant du RH qui a créé la question
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_creation", nullable = false)
    private Date dateCreation;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_modification")
    private Date dateModification;
    
    @Column(name = "est_active", nullable = false)
    private Boolean estActive = true;
    
    // Constructeurs
    public QuestionPersonnalisee() {
        this.dateCreation = new Date();
        this.estActive = true;
    }
    
    public QuestionPersonnalisee(String poste, String domaine, String question, 
                                 String choixA, String choixB, String choixC, String choixD,
                                 String bonneReponse, String creePar) {
        this();
        this.poste = poste;
        this.domaine = domaine;
        this.question = question;
        this.choixA = choixA;
        this.choixB = choixB;
        this.choixC = choixC;
        this.choixD = choixD;
        this.bonneReponse = bonneReponse;
        this.creePar = creePar;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }
    
    public String getDomaine() { return domaine; }
    public void setDomaine(String domaine) { this.domaine = domaine; }
    
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    
    public String getChoixA() { return choixA; }
    public void setChoixA(String choixA) { this.choixA = choixA; }
    
    public String getChoixB() { return choixB; }
    public void setChoixB(String choixB) { this.choixB = choixB; }
    
    public String getChoixC() { return choixC; }
    public void setChoixC(String choixC) { this.choixC = choixC; }
    
    public String getChoixD() { return choixD; }
    public void setChoixD(String choixD) { this.choixD = choixD; }
    
    public String getBonneReponse() { return bonneReponse; }
    public void setBonneReponse(String bonneReponse) { this.bonneReponse = bonneReponse; }
    
    public String getCreePar() { return creePar; }
    public void setCreePar(String creePar) { this.creePar = creePar; }
    
    public Date getDateCreation() { return dateCreation; }
    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }
    
    public Date getDateModification() { return dateModification; }
    public void setDateModification(Date dateModification) { this.dateModification = dateModification; }
    
    public Boolean getEstActive() { return estActive; }
    public void setEstActive(Boolean estActive) { this.estActive = estActive; }
}
