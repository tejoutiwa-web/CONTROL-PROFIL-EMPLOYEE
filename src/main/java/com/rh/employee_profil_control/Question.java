package com.rh.employee_profil_control;

import java.util.List;

/**
 * Modèle pour les questions d'évaluation
 * Peut être utilisé pour les questions générées par IA ou personnalisées par le RH
 */
public class Question {
    private String nom; // Nom de la compétence
    private String question; // Le texte de la question
    private List<String> choix; // Les 4 réponses possibles
    private String bonneReponse; // La bonne réponse
    private String type; // "COMPETENCE", "TECHNIQUE", "PERSONNALISEE", etc.
    
    public Question() {}
    
    public Question(String nom, String question, List<String> choix, String bonneReponse, String type) {
        this.nom = nom;
        this.question = question;
        this.choix = choix;
        this.bonneReponse = bonneReponse;
        this.type = type;
    }
    
    // Getters et Setters
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    
    public List<String> getChoix() { return choix; }
    public void setChoix(List<String> choix) { this.choix = choix; }
    
    public String getBonneReponse() { return bonneReponse; }
    public void setBonneReponse(String bonneReponse) { this.bonneReponse = bonneReponse; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
