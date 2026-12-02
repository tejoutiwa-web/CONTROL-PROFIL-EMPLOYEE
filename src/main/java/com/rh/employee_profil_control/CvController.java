package com.rh.employee_profil_control;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/cv")
@CrossOrigin(origins = "http://localhost:3000")
public class CvController {
    private static final Logger logger = LoggerFactory.getLogger(CvController.class);

    @Autowired
    private GroqService groqService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadCv(
        @RequestParam("fichier") MultipartFile fichier,
        @RequestParam("nom") String nom,
        @RequestParam("poste") String poste
    ) {
        try {
            logger.info("Upload CV reçu - Nom: {}, Poste: {}, Fichier: {}", nom, poste, fichier.getOriginalFilename());
            
            String texteCv = PdfReader.lireTexte(fichier);
            logger.info("PDF lu avec succès, longueur du texte: {}", texteCv.length());
            
            String resultat = groqService.genererQuestions(texteCv, nom, poste);
            logger.info("Résultat généré avec succès");
            
            return ResponseEntity.ok(resultat);
        } catch (Exception e) {
            logger.error("Erreur lors du traitement du CV", e);
            return ResponseEntity.status(500).body(
                "{\"erreur\": \"" + e.getMessage() + "\"}"
            );
        }
    }
}