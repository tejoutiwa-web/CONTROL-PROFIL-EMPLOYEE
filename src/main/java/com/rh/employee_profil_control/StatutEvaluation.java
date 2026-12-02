package com.rh.employee_profil_control;

public enum StatutEvaluation {
    EN_COURS,                      // Évaluation en cours
    COMPLETEE,                     // Évaluation complétée par l'employé
    EN_ATTENTE_AVIS_MANAGER,       // En attente de l'avis du manager
    RAPPORT_GENERE,                // Rapport détaillé généré
    TERMINEE,                      // Entièrement terminée
    
    // Anciens statuts (conservés pour compatibilité)
    EN_ATTENTE,                    // Deprecated: utiliser EN_ATTENTE_AVIS_MANAGER
    EN_ATTENTE_GENERATION,         // Deprecated: utiliser EN_ATTENTE_AVIS_MANAGER
    TERMINE,                       // Deprecated: utiliser COMPLETEE
    ENVOYE_MANAGER                 // Deprecated: utiliser EN_ATTENTE_AVIS_MANAGER
}
