# Évaluation des compétences des employés

Cette application permet de vérifier le profil des employés et de déterminer s'ils possèdent réellement les compétences pour lesquelles ils ont été recrutés.

## Les acteurs

- **RH** : lance l'évaluation, pose les questions et tire la conclusion finale.
- **Sophie** : manager d'équipe.
- **Paul** : manager d'équipe.

## Fonctionnement

- Le RH saisit le **nom** de l'employé, son **poste** et son **CV**. Le CV liste les compétences que l'employé est censé maîtriser.
- L'application génère automatiquement un **questionnaire** à partir du poste et des compétences du CV.
- Le RH pose les questions **à l'oral** à l'employé.
- Après l'entretien, un **rapport** est envoyé au manager de l'équipe de l'employé : **Sophie** ou **Paul**.
- Le manager ajoute un **commentaire** sur l'employé et renvoie le rapport au RH.
- Avec les réponses de l'employé et le commentaire du manager, le RH **conclut** sur les compétences réelles de l'employé.

## Installation

- **Backend (Spring Boot)**, dans le dossier du backend :
  - `mvn clean install`
  - `mvn clean package`
  - Dans application.properties present dans src/main/ressources
	  sur les champs
	    `*groq.api.key= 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`
	    `*groq.api.url= https://api.groq.com/openai/v1/chat/completions`
	    `*groq.model= openai/gpt-oss-120b`  
- **Frontend (React)**, dans le dossier du frontend :
  - `npm install`

## Lancement

- **Backend**, dans le dossier du backend :
  - `mvn spring-boot:run`
- **Frontend**, dans le dossier du frontend :
  - `npm start`
