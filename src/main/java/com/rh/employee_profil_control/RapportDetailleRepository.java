package com.rh.employee_profil_control;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RapportDetailleRepository extends JpaRepository<RapportDetaille, Long> {
    
    // Récupérer le rapport correspondant à une évaluation
    Optional<RapportDetaille> findByEvaluationId(Long evaluationId);
    
    // Récupérer tous les rapports d'un employé
    List<RapportDetaille> findByNomEmploye(String nomEmploye);
    
    // Récupérer les rapports pour un poste donné
    List<RapportDetaille> findByPoste(String poste);
    
    // Récupérer les rapports pour un domaine donné
    List<RapportDetaille> findByDomaine(String domaine);
    
    // Récupérer les rapports par type d'évaluation
    List<RapportDetaille> findByTypeEvaluation(String typeEvaluation);
    
    // Compter les rapports générés pour un employé
    long countByNomEmploye(String nomEmploye);
    
    // Récupérer les rapports dont le score est supérieur à une certaine valeur
    List<RapportDetaille> findByScoreTotalGreaterThanEqual(Integer scoreTotal);
}
