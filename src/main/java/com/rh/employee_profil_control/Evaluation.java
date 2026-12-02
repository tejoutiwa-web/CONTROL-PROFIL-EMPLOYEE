package com.rh.employee_profil_control;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "evaluations")
public class Evaluation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nom_employe")
    private String nomEmploye;
    
    @Column(name = "poste")
    private String poste;
    
    @Column(name = "score")
    private Integer score;
    
    @Column(name = "verdict", length = 500)
    private String verdict;
    
    @Column(name = "commentaire", length = 2000)
    private String commentaire;
    
    @Column(name = "avis_manager", length = 2000, nullable = true)
    private String avisManager;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_rapport", nullable = true)
    private Date dateRapport;
    
    @Column(name = "questions_json", columnDefinition = "LONGTEXT")
    private String questionsJson;
    
    @Column(name = "questions_personnalisees_json", columnDefinition = "LONGTEXT", nullable = true)
    private String questionsPersonalisees;
    
    @Column(name = "type_questions", length = 50, nullable = true)
    private String typeQuestions; // "GENEREES", "PERSONNALISEES", "MIXTES"
    
    @Column(name = "rapport_pdf", columnDefinition = "LONGBLOB", nullable = true)
    private byte[] rapportPdf;
    
    @Column(name = "rapport_detaille_id", nullable = true)
    private Long rapportDetailleId; // Référence au rapport détaillé généré
    
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 50)
    private StatutEvaluation statut;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_creation")
    private Date dateCreation;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_avis_manager")
    private Date dateAvisManager;
    
    public Evaluation() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNomEmploye() { return nomEmploye; }
    public void setNomEmploye(String nomEmploye) { this.nomEmploye = nomEmploye; }
    
    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }
    
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    
    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }
    
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    
    public String getAvisManager() { return avisManager; }
    public void setAvisManager(String avisManager) { this.avisManager = avisManager; }
    
    public Date getDateRapport() { return dateRapport; }
    public void setDateRapport(Date dateRapport) { this.dateRapport = dateRapport; }
    
    public String getQuestionsJson() { return questionsJson; }
    public void setQuestionsJson(String questionsJson) { this.questionsJson = questionsJson; }
    
    public String getQuestionsPersonalisees() { return questionsPersonalisees; }
    public void setQuestionsPersonalisees(String questionsPersonalisees) { this.questionsPersonalisees = questionsPersonalisees; }
    
    public String getTypeQuestions() { return typeQuestions; }
    public void setTypeQuestions(String typeQuestions) { this.typeQuestions = typeQuestions; }
    
    public byte[] getRapportPdf() { return rapportPdf; }
    public void setRapportPdf(byte[] rapportPdf) { this.rapportPdf = rapportPdf; }
    
    public Long getRapportDetailleId() { return rapportDetailleId; }
    public void setRapportDetailleId(Long rapportDetailleId) { this.rapportDetailleId = rapportDetailleId; }
    
    public StatutEvaluation getStatut() { return statut; }
    public void setStatut(StatutEvaluation statut) { this.statut = statut; }
    
    public Date getDateCreation() { return dateCreation; }
    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }
    
    public Date getDateAvisManager() { return dateAvisManager; }
    public void setDateAvisManager(Date dateAvisManager) { this.dateAvisManager = dateAvisManager; }
}
