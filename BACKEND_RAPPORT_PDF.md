# 📄 Backend - Génération de Rapport PDF

## Dépendances Maven à ajouter

Ajoutez ces dépendances dans votre `pom.xml` pour générer des PDF :

```xml
<!-- Pour générer des PDF avec iText 7 -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext7-core</artifactId>
    <version>7.2.5</version>
</dependency>
```

## Structure Entité - Mise à jour Evaluation.java

```java
import javax.persistence.*;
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
    private String commentaire;  // Commentaire initial de l'évaluation
    
    @Column(name = "avis_manager", length = 2000)
    private String avisManager;  // ✨ NOUVEAU - Commentaire du manager
    
    @Column(name = "questions_json", columnDefinition = "LONGTEXT")
    private String questionsJson;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "statut")
    private StatutEvaluation statut;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_rapport")
    private Date dateRapport;  // ✨ NOUVEAU - Date de génération du rapport
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_creation")
    private Date dateCreation;
    
    // Getters et Setters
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
    
    public String getQuestionsJson() { return questionsJson; }
    public void setQuestionsJson(String questionsJson) { this.questionsJson = questionsJson; }
    
    public StatutEvaluation getStatut() { return statut; }
    public void setStatut(StatutEvaluation statut) { this.statut = statut; }
    
    public Date getDateRapport() { return dateRapport; }
    public void setDateRapport(Date dateRapport) { this.dateRapport = dateRapport; }
    
    public Date getDateCreation() { return dateCreation; }
    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }
}
```

## Enum StatutEvaluation.java

```java
public enum StatutEvaluation {
    EN_ATTENTE,
    ENVOYE_MANAGER,
    TERMINE,
    RAPPORT_GENERE  // ✨ NOUVEAU
}
```

## Service - RapportService.java

```java
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.HorizontalAlignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class RapportService {
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    public byte[] genererRapportPdf(Long evaluationId) throws Exception {
        Evaluation eval = evaluationRepository.findById(evaluationId)
            .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);
        
        // Fonts
        PdfFont fontTitre = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont fontSousTitre = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont fontNormal = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        
        // En-tête
        Paragraph titre = new Paragraph("📄 RAPPORT D'ÉVALUATION")
            .setFont(fontTitre)
            .setFontSize(24)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(10);
        document.add(titre);
        
        document.add(new LineSeparator());
        
        // Informations employé
        document.add(new Paragraph("\n"));
        document.add(new Paragraph("👤 INFORMATIONS DE L'EMPLOYÉ")
            .setFont(fontSousTitre)
            .setFontSize(14)
            .setMarginBottom(10));
        
        document.add(new Paragraph("Nom : " + eval.getNomEmploye())
            .setFont(fontNormal)
            .setFontSize(12)
            .setMarginBottom(5));
        
        document.add(new Paragraph("Poste : " + eval.getPoste())
            .setFont(fontNormal)
            .setFontSize(12)
            .setMarginBottom(10));
        
        // Résultats du test
        document.add(new Paragraph("\n"));
        document.add(new Paragraph("🎯 RÉSULTATS DU TEST")
            .setFont(fontSousTitre)
            .setFontSize(14)
            .setMarginBottom(10));
        
        Paragraph scoreBox = new Paragraph("Score obtenu : " + eval.getScore() + "%")
            .setFont(fontSousTitre)
            .setFontSize(16)
            .setMarginBottom(10);
        document.add(scoreBox);
        
        document.add(new Paragraph("Verdict : " + eval.getVerdict())
            .setFont(fontNormal)
            .setFontSize(12)
            .setMarginBottom(10));
        
        // Commentaire de l'évaluation
        document.add(new Paragraph("Évaluation : ")
            .setFont(fontSousTitre)
            .setFontSize(12)
            .setMarginBottom(5));
        
        document.add(new Paragraph(eval.getCommentaire())
            .setFont(fontNormal)
            .setFontSize(11)
            .setMarginBottom(15));
        
        // Commentaire du Manager
        if (eval.getAvisManager() != null && !eval.getAvisManager().isEmpty()) {
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("💬 AVIS DU MANAGER")
                .setFont(fontSousTitre)
                .setFontSize(14)
                .setMarginBottom(10));
            
            document.add(new Paragraph(eval.getAvisManager())
                .setFont(fontNormal)
                .setFontSize(11)
                .setMarginBottom(15));
        }
        
        // Footer
        document.add(new Paragraph("\n\n"));
        document.add(new LineSeparator());
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String dateRapport = dateFormat.format(eval.getDateRapport() != null ? eval.getDateRapport() : new Date());
        
        document.add(new Paragraph("Rapport généré le : " + dateRapport)
            .setFont(fontNormal)
            .setFontSize(10)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginTop(20));
        
        document.close();
        return baos.toByteArray();
    }
}
```

## Controller - RapportController.java

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rapports")
@CrossOrigin(origins = "*")
public class RapportController {
    
    @Autowired
    private RapportService rapportService;
    
    /**
     * Générer et télécharger le rapport PDF d'une évaluation
     */
    @GetMapping("/{evaluationId}/pdf")
    public ResponseEntity<?> telechargerRapportPdf(@PathVariable Long evaluationId) {
        try {
            byte[] contenuPdf = rapportService.genererRapportPdf(evaluationId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "rapport_evaluation_" + evaluationId + ".pdf");
            headers.setContentLength(contenuPdf.length);
            
            return new ResponseEntity<>(contenuPdf, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Erreur lors de la génération du PDF : " + e.getMessage());
        }
    }
}
```

## Mises à jour requises

### 1. Migration Base de Données (Liquibase ou SQL direct)

```sql
ALTER TABLE evaluations ADD COLUMN avis_manager VARCHAR(2000) NULL;
ALTER TABLE evaluations ADD COLUMN date_rapport TIMESTAMP NULL;
ALTER TABLE evaluations ADD COLUMN statut VARCHAR(50) DEFAULT 'EN_ATTENTE';
```

### 2. Mettre à jour l'endpoint `/api/evaluations/{id}/avis`

Actuellement, cet endpoint accepte le commentaire du manager. Vous devez le modifier pour :

```java
@PostMapping("/{id}/avis")
public ResponseEntity<?> envoyerAvis(@PathVariable Long id, @RequestBody AvisRequest request) {
    Evaluation eval = evaluationRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
    
    eval.setAvisManager(request.getCommentaire());
    eval.setStatut(StatutEvaluation.RAPPORT_GENERE);
    eval.setDateRapport(new Date());
    
    evaluationRepository.save(eval);
    
    return ResponseEntity.ok("Avis enregistré et rapport généré");
}
```

### 3. Classe AvisRequest

```java
public class AvisRequest {
    private String commentaire;
    
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
```

## Résumé du workflow

```
1. Manager commente une évaluation
2. Frontend envoie POST /api/evaluations/{id}/avis
3. Backend met à jour evaluation :
   - avisManager = commentaire du manager
   - statut = RAPPORT_GENERE
   - dateRapport = now()
4. RH voit le rapport dans l'onglet "📄 Rapports"
5. RH clique sur "📥 Télécharger PDF"
6. Frontend appelle GET /api/rapports/{id}/pdf
7. Backend génère un PDF contenant :
   - Nom et poste de l'employé
   - Score du test
   - Verdict de l'évaluation
   - Commentaire de l'évaluation
   - Commentaire du manager
   - Date de génération
8. PDF est téléchargé par l'utilisateur
```

## Configuration application.properties

Assurez-vous que votre application peut générer des PDFs correctement :

```properties
# Dans application.properties ou application.yml
server.servlet.context-path=/
spring.application.name=frontend-jee-api
```

## Test avec cURL

```bash
# Télécharger le rapport PDF pour l'évaluation ID=1
curl -X GET http://localhost:8080/api/rapports/1/pdf \
  -H "Accept: application/pdf" \
  --output rapport_1.pdf
```
