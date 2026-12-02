package com.rh.employee_profil_control;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Entité pour suivre la productivité des employés
 * Historique des performances au fil du temps
 */
@Entity
@Table(name = "productivite")
public class Productivite {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "employe_id", nullable = false)
    private Long employeId; // Référence à l'employé évalué
    
    @Column(name = "nom_employe", nullable = false, length = 100)
    private String nomEmploye;
    
    @Column(name = "poste", nullable = false, length = 100)
    private String poste;
    
    @Column(name = "domaine", length = 100)
    private String domaine;
    
    @Column(name = "mois_annee", nullable = false, length = 20)
    private String moisAnnee; // Format: "2024-04", "2024-05", etc.
    
    @Column(name = "score_productivity", nullable = false)
    private Integer scoreProductivite; // Score 0-100
    
    @Column(name = "nombre_taches_completees", nullable = false)
    private Integer nombreTachesCompletees;
    
    @Column(name = "nombre_taches_en_retard", nullable = false)
    private Integer nombreTachesEnRetard;
    
    @Column(name = "score_qualite", nullable = false)
    private Integer scoreQualite; // Score 0-100
    
    @Column(name = "score_respect_delais", nullable = false)
    private Integer scoreRespectDelais; // Score 0-100
    
    @Column(name = "nombre_evaluations", nullable = false)
    private Integer nombreEvaluations; // Nombre d'évaluations ce mois-ci
    
    @Column(name = "score_moyen_evaluation", nullable = false)
    private Double scoreMoyenEvaluation; // Moyenne des évaluations
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes; // Notes supplémentaires
    
    @Column(name = "commentaires_rh", columnDefinition = "TEXT")
    private String commentairesRh;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_enregistrement", nullable = false)
    private Date dateEnregistrement;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_mise_a_jour")
    private Date dateMiseAJour;
    
    @Column(name = "statut", length = 50)
    private String statut; // "ACTIF", "INACTIF", "EN_VACANCES"
    
    // Constructeur
    public Productivite() {
        this.dateEnregistrement = new Date();
        this.nombreTachesCompletees = 0;
        this.nombreTachesEnRetard = 0;
        this.scoreProductivite = 0;
        this.scoreQualite = 0;
        this.scoreRespectDelais = 0;
        this.nombreEvaluations = 0;
        this.scoreMoyenEvaluation = 0.0;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getEmployeId() { return employeId; }
    public void setEmployeId(Long employeId) { this.employeId = employeId; }
    
    public String getNomEmploye() { return nomEmploye; }
    public void setNomEmploye(String nomEmploye) { this.nomEmploye = nomEmploye; }
    
    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }
    
    public String getDomaine() { return domaine; }
    public void setDomaine(String domaine) { this.domaine = domaine; }
    
    public String getMoisAnnee() { return moisAnnee; }
    public void setMoisAnnee(String moisAnnee) { this.moisAnnee = moisAnnee; }
    
    public Integer getScoreProductivite() { return scoreProductivite; }
    public void setScoreProductivite(Integer scoreProductivite) { this.scoreProductivite = scoreProductivite; }
    
    public Integer getNombreTachesCompletees() { return nombreTachesCompletees; }
    public void setNombreTachesCompletees(Integer nombreTachesCompletees) { this.nombreTachesCompletees = nombreTachesCompletees; }
    
    public Integer getNombreTachesEnRetard() { return nombreTachesEnRetard; }
    public void setNombreTachesEnRetard(Integer nombreTachesEnRetard) { this.nombreTachesEnRetard = nombreTachesEnRetard; }
    
    public Integer getScoreQualite() { return scoreQualite; }
    public void setScoreQualite(Integer scoreQualite) { this.scoreQualite = scoreQualite; }
    
    public Integer getScoreRespectDelais() { return scoreRespectDelais; }
    public void setScoreRespectDelais(Integer scoreRespectDelais) { this.scoreRespectDelais = scoreRespectDelais; }
    
    public Integer getNombreEvaluations() { return nombreEvaluations; }
    public void setNombreEvaluations(Integer nombreEvaluations) { this.nombreEvaluations = nombreEvaluations; }
    
    public Double getScoreMoyenEvaluation() { return scoreMoyenEvaluation; }
    public void setScoreMoyenEvaluation(Double scoreMoyenEvaluation) { this.scoreMoyenEvaluation = scoreMoyenEvaluation; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public String getCommentairesRh() { return commentairesRh; }
    public void setCommentairesRh(String commentairesRh) { this.commentairesRh = commentairesRh; }
    
    public Date getDateEnregistrement() { return dateEnregistrement; }
    public void setDateEnregistrement(Date dateEnregistrement) { this.dateEnregistrement = dateEnregistrement; }
    
    public Date getDateMiseAJour() { return dateMiseAJour; }
    public void setDateMiseAJour(Date dateMiseAJour) { this.dateMiseAJour = dateMiseAJour; }
    
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
