package com.rh.employee_profil_control;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    // Récupérer les évaluations d'un employé
    List<Evaluation> findByNomEmploye(String nomEmploye);
}
