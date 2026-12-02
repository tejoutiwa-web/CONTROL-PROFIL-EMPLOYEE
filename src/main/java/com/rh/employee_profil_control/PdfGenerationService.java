package com.rh.employee_profil_control;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Font;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.Element;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Service de génération de PDF pour les rapports d'évaluation (iText 5)
 */
@Service
public class PdfGenerationService {
    private static final Logger logger = LoggerFactory.getLogger(PdfGenerationService.class);
    
    /**
     * Générer un rapport PDF complet à partir d'une évaluation et d'un rapport détaillé
     */
    public byte[] genererRapportPDF(Evaluation evaluation, RapportDetaille rapport) {
        try {
            logger.info("Génération PDF pour rapport ID: {}", rapport.getId());
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();
            
            // 1. En-tête
            ajouterEnTete(document, rapport);
            
            // 2. Infos employé
            ajouterInfosEmploye(document, rapport);
            
            // 3. Résultats évaluation
            ajouterResultats(document, rapport);
            
            // 4. Remarques et observations
            ajouterRemarques(document, rapport);
            
            // 5. Points forts et faibles
            ajouterPointsFortsEtFaibles(document, rapport);
            
            // 6. Avis du manager
            ajouterAvisManager(document, rapport);
            
            // 7. Conseils et améliorations
            ajouterConseils(document, rapport);
            
            // 8. Recommandations
            ajouterRecommendations(document, rapport);
            
            // 9. Pied de page
            ajouterPiedDePage(document, rapport);
            
            document.close();
            
            logger.info("✓ PDF généré avec succès - Taille: {} bytes", outputStream.size());
            return outputStream.toByteArray();
            
        } catch (DocumentException e) {
            logger.error("Erreur génération PDF", e);
            throw new RuntimeException("Erreur génération PDF: " + e.getMessage());
        }
    }
    
    /**
     * Ajouter l'en-tête du rapport
     */
    private void ajouterEnTete(Document document, RapportDetaille rapport) throws DocumentException {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 18, Font.BOLD);
        Paragraph titre = new Paragraph("RAPPORT D'ÉVALUATION DÉTAILLÉ", boldFont);
        titre.setAlignment(Element.ALIGN_CENTER);
        document.add(titre);
        
        Paragraph soustitre = new Paragraph("Ressources Humaines");
        soustitre.setAlignment(Element.ALIGN_CENTER);
        document.add(soustitre);
        
        Paragraph dateLigne = new Paragraph("Date de génération: " + formatDate(rapport.getDateGeneration()));
        dateLigne.setAlignment(Element.ALIGN_CENTER);
        document.add(dateLigne);
        
        document.add(new Paragraph("\n"));
    }
    
    /**
     * Ajouter les informations de l'employé
     */
    private void ajouterInfosEmploye(Document document, RapportDetaille rapport) throws DocumentException {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.BOLD);
        Paragraph sectionTitre = new Paragraph("INFORMATIONS DE L'EMPLOYÉ", boldFont);
        document.add(sectionTitre);
        
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        
        ajouterLigneTable(table, "Nom:", rapport.getNomEmploye());
        ajouterLigneTable(table, "Prénom:", rapport.getPrenomEmploye() != null ? rapport.getPrenomEmploye() : "-");
        ajouterLigneTable(table, "Poste:", rapport.getPoste());
        ajouterLigneTable(table, "Domaine:", rapport.getDomaine());
        ajouterLigneTable(table, "Département:", rapport.getDepartement() != null ? rapport.getDepartement() : "-");
        
        document.add(table);
        document.add(new Paragraph("\n"));
    }
    
    /**
     * Ajouter les résultats de l'évaluation
     */
    private void ajouterResultats(Document document, RapportDetaille rapport) throws DocumentException {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.BOLD);
        Paragraph sectionTitre = new Paragraph("RÉSULTATS DE L'ÉVALUATION", boldFont);
        document.add(sectionTitre);
        
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        
        ajouterLigneTable(table, "Score Total:", rapport.getScoreTotal() + "/100");
        ajouterLigneTable(table, "Verdict:", rapport.getVerdict());
        ajouterLigneTable(table, "Type Évaluation:", rapport.getTypeEvaluation() != null ? rapport.getTypeEvaluation() : "-");
        ajouterLigneTable(table, "Nombre de Questions:", String.valueOf(rapport.getNombreQuestions()));
        ajouterLigneTable(table, "Réponses Correctes:", rapport.getNombreReponsesCorrectes() + "/" + rapport.getNombreQuestions());
        
        int pourcentage = rapport.getNombreQuestions() > 0 
            ? (rapport.getNombreReponsesCorrectes() * 100) / rapport.getNombreQuestions()
            : 0;
        ajouterLigneTable(table, "Pourcentage de Réussite:", pourcentage + "%");
        
        document.add(table);
        document.add(new Paragraph("\n"));
    }
    
    /**
     * Ajouter les remarques
     */
    private void ajouterRemarques(Document document, RapportDetaille rapport) throws DocumentException {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.BOLD);
        Paragraph sectionTitre = new Paragraph("REMARQUES ET OBSERVATIONS", boldFont);
        document.add(sectionTitre);
        
        if (rapport.getRemarques() != null && !rapport.getRemarques().isEmpty()) {
            String[] lignes = rapport.getRemarques().split("\n");
            for (String ligne : lignes) {
                if (!ligne.trim().isEmpty()) {
                    document.add(new Paragraph(ligne));
                }
            }
        }
        
        document.add(new Paragraph("\n"));
    }
    
    /**
     * Ajouter les points forts et faibles
     */
    private void ajouterPointsFortsEtFaibles(Document document, RapportDetaille rapport) throws DocumentException {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.BOLD);
        
        // Points forts
        Paragraph section1 = new Paragraph("POINTS FORTS", boldFont);
        document.add(section1);
        
        if (rapport.getPointsForts() != null && !rapport.getPointsForts().isEmpty()) {
            String[] lignes = rapport.getPointsForts().split("\n");
            for (String ligne : lignes) {
                if (!ligne.trim().isEmpty()) {
                    document.add(new Paragraph(ligne));
                }
            }
        }
        
        document.add(new Paragraph("\n"));
        
        // Points faibles
        Paragraph section2 = new Paragraph("DOMAINES À AMÉLIORER", boldFont);
        document.add(section2);
        
        if (rapport.getPointsFaibles() != null && !rapport.getPointsFaibles().isEmpty()) {
            String[] lignes = rapport.getPointsFaibles().split("\n");
            for (String ligne : lignes) {
                if (!ligne.trim().isEmpty()) {
                    document.add(new Paragraph(ligne));
                }
            }
        }
        
        document.add(new Paragraph("\n"));
    }
    
    /**
     * Ajouter l'avis du manager
     */
    private void ajouterAvisManager(Document document, RapportDetaille rapport) throws DocumentException {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.BOLD);
        Paragraph sectionTitre = new Paragraph("AVIS DU MANAGER", boldFont);
        document.add(sectionTitre);
        
        if (rapport.getAvisManager() != null && !rapport.getAvisManager().isEmpty()) {
            document.add(new Paragraph(rapport.getAvisManager()));
        } else {
            document.add(new Paragraph("Aucun avis actuellement"));
        }
        
        document.add(new Paragraph("\n"));
    }
    
    /**
     * Ajouter les conseils
     */
    private void ajouterConseils(Document document, RapportDetaille rapport) throws DocumentException {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.BOLD);
        Paragraph sectionTitre = new Paragraph("CONSEILS POUR L'AMÉLIORATION", boldFont);
        document.add(sectionTitre);
        
        if (rapport.getConseils() != null && !rapport.getConseils().isEmpty()) {
            String[] lignes = rapport.getConseils().split("\n");
            for (String ligne : lignes) {
                if (!ligne.trim().isEmpty()) {
                    document.add(new Paragraph(ligne));
                }
            }
        }
        
        document.add(new Paragraph("\n"));
    }
    
    /**
     * Ajouter les recommandations
     */
    private void ajouterRecommendations(Document document, RapportDetaille rapport) throws DocumentException {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.BOLD);
        Paragraph sectionTitre = new Paragraph("RECOMMANDATIONS", boldFont);
        document.add(sectionTitre);
        
        if (rapport.getRecommendations() != null && !rapport.getRecommendations().isEmpty()) {
            String[] lignes = rapport.getRecommendations().split("\n");
            for (String ligne : lignes) {
                if (!ligne.trim().isEmpty()) {
                    document.add(new Paragraph(ligne));
                }
            }
        }
        
        document.add(new Paragraph("\n"));
    }
    
    /**
     * Ajouter le pied de page
     */
    private void ajouterPiedDePage(Document document, RapportDetaille rapport) throws DocumentException {
        document.add(new Paragraph("\n---\n"));
        
        Font smallFont = new Font(Font.FontFamily.TIMES_ROMAN, 8);
        Paragraph pied = new Paragraph("Ce rapport a été généré automatiquement par le système d'évaluation des ressources humaines. " +
            "Il contient des informations confidentielles destinées à l'usage interne uniquement.", smallFont);
        pied.setAlignment(Element.ALIGN_CENTER);
        document.add(pied);
        
        Paragraph dateGeneration = new Paragraph("Généré le: " + formatDate(rapport.getDateGeneration()), smallFont);
        dateGeneration.setAlignment(Element.ALIGN_CENTER);
        document.add(dateGeneration);
    }
    
    /**
     * Ajouter une ligne à la table
     */
    private void ajouterLigneTable(PdfPTable table, String cle, String valeur) {
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 10, Font.BOLD);
        
        PdfPCell cellCle = new PdfPCell(new Phrase(cle, boldFont));
        PdfPCell cellValeur = new PdfPCell(new Phrase(valeur));
        
        table.addCell(cellCle);
        table.addCell(cellValeur);
    }
    
    /**
     * Formater une date
     */
    private String formatDate(Date date) {
        if (date == null) return "-";
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        return sdf.format(date);
    }
}
