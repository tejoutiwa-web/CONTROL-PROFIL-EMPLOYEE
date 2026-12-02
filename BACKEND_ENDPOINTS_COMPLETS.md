# 🔧 Backend - Endpoints pour Workflow Complet

## 1. Enum - StatutEvaluation.java

```java
public enum StatutEvaluation {
    EN_ATTENTE,                // RH a envoyé au Manager
    EN_ATTENTE_GENERATION,     // ✨ NOUVEAU - Manager a envoyé au RH
    RAPPORT_GENERE,            // ✨ NOUVEAU - Rapport généré
    TERMINE,
    ENVOYE_MANAGER
}
```

## 2. Entité - Evaluation.java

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
    private String commentaire;
    
    @Column(name = "avis_manager", length = 2000)     // ✨ NOUVEAU
    private String avisManager;
    
    @Column(name = "questions_json", columnDefinition = "LONGTEXT")
    private String questionsJson;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "statut")
    private StatutEvaluation statut;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_rapport")                     // ✨ NOUVEAU
    private Date dateRapport;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "date_creation")
    private Date dateCreation;
    
    // Getters & Setters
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

## 3. Controllers - EvaluationController.java

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin(origins = "*")
public class EvaluationController {
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    /**
     * RH envoie l'évaluation au Manager (Étape 1)
     */
    @PostMapping("/{id}/envoyer-manager")
    public ResponseEntity<?> envoyerAuManager(
            @PathVariable Long id,
            @RequestBody EnvoyerManagerRequest request) {
        try {
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
            
            eval.setStatut(StatutEvaluation.EN_ATTENTE);
            evaluationRepository.save(eval);
            
            return ResponseEntity.ok("Évaluation envoyée au manager");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Manager envoie l'évaluation au RH avec son avis (Étape 2)
     */
    @PostMapping("/{id}/envoyer-rh")
    public ResponseEntity<?> envoyerAuRH(
            @PathVariable Long id,
            @RequestBody EnvoyerRHRequest request) {
        try {
            Evaluation eval = evaluationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
            
            eval.setAvisManager(request.getAvisManager());
            eval.setStatut(StatutEvaluation.EN_ATTENTE_GENERATION);
            evaluationRepository.save(eval);
            
            return ResponseEntity.ok("Évaluation envoyée au RH avec avis du manager");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Get all evaluations
     */
    @GetMapping("/toutes")
    public ResponseEntity<?> getToutesEvaluations() {
        try {
            return ResponseEntity.ok(evaluationRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
}
```

## 4. Controller - RapportController.java

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;

@RestController
@RequestMapping("/api/rapports")
@CrossOrigin(origins = "*")
public class RapportController {
    
    @Autowired
    private RapportService rapportService;
    
    @Autowired
    private EvaluationRepository evaluationRepository;
    
    @Autowired
    private EmailService emailService;  // Optional
    
    /**
     * RH valide et génère le rapport (Étape 3)
     */
    @PostMapping("/{evaluationId}/valider-generer")
    public ResponseEntity<?> validerEtGenerer(@PathVariable Long evaluationId) {
        try {
            Evaluation eval = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
            
            eval.setStatut(StatutEvaluation.RAPPORT_GENERE);
            eval.setDateRapport(new Date());
            evaluationRepository.save(eval);
            
            return ResponseEntity.ok("Rapport généré avec succès");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Télécharger le rapport en PDF (Étape 4.A)
     */
    @GetMapping("/{evaluationId}/pdf")
    public ResponseEntity<?> telechargerRapportPdf(@PathVariable Long evaluationId) {
        try {
            byte[] contenuPdf = rapportService.genererRapportPdf(evaluationId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                "rapport_evaluation_" + evaluationId + ".pdf");
            headers.setContentLength(contenuPdf.length);
            
            return new ResponseEntity<>(contenuPdf, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Erreur lors de la génération du PDF: " + e.getMessage());
        }
    }
    
    /**
     * Partager le rapport par email (Étape 4.B)
     */
    @PostMapping("/{evaluationId}/partager")
    public ResponseEntity<?> partagerRapport(
            @PathVariable Long evaluationId,
            @RequestBody PartageRequest request) {
        try {
            Evaluation eval = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Évaluation non trouvée"));
            
            byte[] pdfContent = rapportService.genererRapportPdf(evaluationId);
            
            // Envoyer l'email avec le PDF
            emailService.envoyerRapportParEmail(
                request.getEmail(),
                eval.getNomEmploye(),
                pdfContent
            );
            
            return ResponseEntity.ok("Rapport partagé avec " + request.getEmail());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("Erreur lors du partage: " + e.getMessage());
        }
    }
}
```

## 5. Service - RapportService.java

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
        
        document.add(new Paragraph("Score obtenu : " + eval.getScore() + "%")
            .setFont(fontSousTitre)
            .setFontSize(16)
            .setMarginBottom(10));
        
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
        
        // Avis du Manager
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
        String dateRapport = dateFormat.format(
            eval.getDateRapport() != null ? eval.getDateRapport() : new Date()
        );
        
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

## 6. Classes Request/Response

**EnvoyerManagerRequest.java**
```java
public class EnvoyerManagerRequest {
    private String managerId;
    private String statut;
    
    public String getManagerId() { return managerId; }
    public void setManagerId(String managerId) { this.managerId = managerId; }
    
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
```

**EnvoyerRHRequest.java**
```java
public class EnvoyerRHRequest {
    private String avisManager;
    private String statut;
    
    public String getAvisManager() { return avisManager; }
    public void setAvisManager(String avisManager) { this.avisManager = avisManager; }
    
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
```

**PartageRequest.java**
```java
public class PartageRequest {
    private String email;
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

## 7. Service Email (Optional) - EmailService.java

```java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import javax.mail.internet.MimeMessage;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    public void envoyerRapportParEmail(String destinataire, String nomEmploye, byte[] pdfContent) 
            throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        
        helper.setTo(destinataire);
        helper.setSubject("Rapport d'évaluation - " + nomEmploye);
        helper.setText("Veuillez trouver ci-joint le rapport d'évaluation pour " + nomEmploye);
        
        helper.addAttachment(
            "Rapport_" + nomEmploye.replace(" ", "_") + ".pdf",
            new ByteArrayResource(pdfContent)
        );
        
        mailSender.send(message);
    }
}
```

## 8. Migration Base de Données

**Liquibase Changelog (ou SQL direct)**
```sql
ALTER TABLE evaluations ADD COLUMN avis_manager VARCHAR(2000) NULL;
ALTER TABLE evaluations ADD COLUMN date_rapport TIMESTAMP NULL;
ALTER TABLE evaluations ADD COLUMN statut VARCHAR(50) DEFAULT 'EN_ATTENTE';

-- Index pour optimiser les recherches par statut
CREATE INDEX idx_eval_statut ON evaluations(statut);
```

## 9. pom.xml - Dépendances

```xml
<!-- iText pour générer PDFs -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext7-core</artifactId>
    <version>7.2.5</version>
</dependency>

<!-- Spring Mail (optionnel pour le partage email) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

## 10. application.properties - Configuration Email (Optional)

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

## ✅ Checklist Implémentation

- [ ] Créer/Modifier Enum StatutEvaluation
- [ ] Mettre à jour Entité Evaluation (avisManager, dateRapport)
- [ ] Créer EvaluationController avec endpoints `/envoyer-manager` et `/envoyer-rh`
- [ ] Créer RapportController avec endpoints pour PDF et partage
- [ ] Créer RapportService pour générer PDF
- [ ] Créer classes Request/Response
- [ ] Créer EmailService (optionnel)
- [ ] Exécuter migrations BD
- [ ] Configurer dépendances Maven
- [ ] Configurer application.properties
- [ ] Tester flux complet

## 🧪 Test avec cURL

```bash
# 1. RH envoie au manager
curl -X POST http://localhost:8080/api/evaluations/1/envoyer-manager \
  -H "Content-Type: application/json" \
  -d '{"managerId":"2","statut":"EN_ATTENTE"}'

# 2. Manager envoie au RH
curl -X POST http://localhost:8080/api/evaluations/1/envoyer-rh \
  -H "Content-Type: application/json" \
  -d '{"avisManager":"Très bon candidat","statut":"EN_ATTENTE_GENERATION"}'

# 3. RH valide
curl -X POST http://localhost:8080/api/rapports/1/valider-generer

# 4. Télécharger PDF
curl -X GET http://localhost:8080/api/rapports/1/pdf \
  --output rapport_1.pdf

# 5. Partager par email
curl -X POST http://localhost:8080/api/rapports/1/partager \
  -H "Content-Type: application/json" \
  -d '{"email":"manager@company.com"}'
```
