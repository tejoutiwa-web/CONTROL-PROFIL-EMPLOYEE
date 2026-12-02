package com.rh.employee_profil_control;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Entité pour les rapports détaillés d'évaluation
 * Généré après que le manager ait donné son avis
 */
@Entity
@Table(name = "rapports_detailles")
public class RapportDetaille {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "evaluation_id", nullable = false)
    private Long evaluationId; // Référence à l'évaluation
    
    @Column(name = "nom_employe", nullable = false, length = 100)
    private String nomEmploye;
    
    @Column(name = "prenom_employe", length = 100)
    private String prenomEmploye;
    
    @Column(name = "domaine", nullable = false, length = 100)
    private String domaine; // Ex: "Développement Java", "Data Science"
    
    @Column(name = "poste", nullable = false, length = 100)
    private String poste;
    
    @Column(name = "departement", length = 100)
    private String departement;
    
    @Column(name = "score_total", nullable = false)
    private Integer scoreTotal; // Score d'évaluation (0-100)
    
    @Column(name = "verdict", length = 500)
    private String verdict; // "Excellente", "Bonne", "À améliorer", etc.
    
    @Column(name = "resultats", columnDefinition = "LONGTEXT")
    private String resultats; // JSON avec les résultats détaillés des questions
    
    @Column(name = "remarques", columnDefinition = "TEXT")
    private String remarques; // Observations générales sur le candidat
    
    @Column(name = "avis_manager", columnDefinition = "TEXT")
    private String avisManager; // Avis du manager
    
    @Column(name = "conseils", columnDefinition = "TEXT")
    private String conseils; // Conseils pour amélioration
    
    @Column(name = "ameliorations_futures", columnDefinition = "TEXT")
    private String ameliorationsFutures; // Pistes d'amélioration future
    
    @Column(name = "points_forts", columnDefinition = "TEXT")
    private String pointsForts; // Points positifs
    
    @Column(name = "points_faibles", columnDefinition = "TEXT")
    private String pointsFaibles; // Domaines à améliorer
    
    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations; // Recommandations de l'IA/RH
    
    @Column(name = "rapport_pdf", columnDefinition = "LONGBLOB")
    private byte[] rapportPdf; // Fichier PDF généré
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_generation", nullable = false)
    private Date dateGeneration;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_avis_manager")
    private Date dateAvisManager;
    
    @Column(name = "type_evaluation", length = 50)
    private String typeEvaluation; // "GENEREES", "PERSONNALISEES", "MIXTES"
    
    @Column(name = "nombre_questions", nullable = false)
    private Integer nombreQuestions;
    
    @Column(name = "nombre_reponses_correctes", nullable = false)
    private Integer nombreReponsesCorrectes;
    
    // Constructeur
    public RapportDetaille() {
        this.dateGeneration = new Date();
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getEvaluationId() { return evaluationId; }
    public void setEvaluationId(Long evaluationId) { this.evaluationId = evaluationId; }
    
    public String getNomEmploye() { return nomEmploye; }
    public void setNomEmploye(String nomEmploye) { this.nomEmploye = nomEmploye; }
    
    public String getPrenomEmploye() { return prenomEmploye; }
    public void setPrenomEmploye(String prenomEmploye) { this.prenomEmploye = prenomEmploye; }
    
    public String getDomaine() { return domaine; }
    public void setDomaine(String domaine) { this.domaine = domaine; }
    
    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }
    
    public String getDepartement() { return departement; }
    public void setDepartement(String departement) { this.departement = departement; }
    
    public Integer getScoreTotal() { return scoreTotal; }
    public void setScoreTotal(Integer scoreTotal) { this.scoreTotal = scoreTotal; }
    
    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }
    
    public String getResultats() { return resultats; }
    public void setResultats(String resultats) { this.resultats = resultats; }
    
    public String getRemarques() { return remarques; }
    public void setRemarques(String remarques) { this.remarques = remarques; }
    
    public String getAvisManager() { return avisManager; }
    public void setAvisManager(String avisManager) { this.avisManager = avisManager; }
    
    public String getConseils() { return conseils; }
    public void setConseils(String conseils) { this.conseils = conseils; }
    
    public String getAmeliorationsFutures() { return ameliorationsFutures; }
    public void setAmeliorationsFutures(String ameliorationsFutures) { this.ameliorationsFutures = ameliorationsFutures; }
    
    public String getPointsForts() { return pointsForts; }
    public void setPointsForts(String pointsForts) { this.pointsForts = pointsForts; }
    
    public String getPointsFaibles() { return pointsFaibles; }
    public void setPointsFaibles(String pointsFaibles) { this.pointsFaibles = pointsFaibles; }
    
    public String getRecommendations() { return recommendations; }
    public void setRecommendations(String recommendations) { this.recommendations = recommendations; }
    
    public byte[] getRapportPdf() { return rapportPdf; }
    public void setRapportPdf(byte[] rapportPdf) { this.rapportPdf = rapportPdf; }
    
    public Date getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(Date dateGeneration) { this.dateGeneration = dateGeneration; }
    
    public Date getDateAvisManager() { return dateAvisManager; }
    public void setDateAvisManager(Date dateAvisManager) { this.dateAvisManager = dateAvisManager; }
    
    public String getTypeEvaluation() { return typeEvaluation; }
    public void setTypeEvaluation(String typeEvaluation) { this.typeEvaluation = typeEvaluation; }
    
    public Integer getNombreQuestions() { return nombreQuestions; }
    public void setNombreQuestions(Integer nombreQuestions) { this.nombreQuestions = nombreQuestions; }
    
    public Integer getNombreReponsesCorrectes() { return nombreReponsesCorrectes; }
    public void setNombreReponsesCorrectes(Integer nombreReponsesCorrectes) { this.nombreReponsesCorrectes = nombreReponsesCorrectes; }
}
