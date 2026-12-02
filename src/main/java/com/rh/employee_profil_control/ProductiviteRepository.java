package com.rh.employee_profil_control;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductiviteRepository extends JpaRepository<Productivite, Long> {
    
    // Récupérer la productivité d'un employé pour un mois/année donné
    Optional<Productivite> findByEmployeIdAndMoisAnnee(Long employeId, String moisAnnee);
    
    // Récupérer tout l'historique de productivité d'un employé
    List<Productivite> findByEmployeIdOrderByMoisAnneeDesc(Long employeId);
    
    // Récupérer l'historique de productivité par nom d'employé
    List<Productivite> findByNomEmployeOrderByMoisAnneeDesc(String nomEmploye);
    
    // Récupérer la productivité par poste
    List<Productivite> findByPoste(String poste);
    
    // Récupérer les employés avec un score de productivité supérieur à X
    List<Productivite> findByScoreProductiviteGreaterThanEqual(Integer scoreProductivite);
    
    // Récupérer les productivités pour une période donnée
    List<Productivite> findByMoisAnnee(String moisAnnee);
    
    // Compter les entrées de productivité pour un employé
    long countByEmployeId(Long employeId);
    
    // Récupérer les employés ayant des tâches en retard
    List<Productivite> findByNombreTachesEnRetardGreaterThan(Integer nombreTachesEnRetard);
}
