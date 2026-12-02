package com.rh.employee_profil_control;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionPersonnaliseeRepository extends JpaRepository<QuestionPersonnalisee, Long> {
    
    // Récupérer toutes les questions pour un poste donné
    List<QuestionPersonnalisee> findByPosteAndEstActive(String poste, Boolean estActive);
    
    // Récupérer toutes les questions pour un domaine
    List<QuestionPersonnalisee> findByDomaineAndEstActive(String domaine, Boolean estActive);
    
    // Récupérer toutes les questions créées par un RH
    List<QuestionPersonnalisee> findByCreePar(String creePar);
    
    // Récupérer les questions actives pour un poste
    List<QuestionPersonnalisee> findByPoste(String poste);
    
    // Récupérer toutes les questions actives
    List<QuestionPersonnalisee> findByEstActiveTrue();
    
    // Compter les questions pour un poste
    long countByPosteAndEstActive(String poste, Boolean estActive);
}
