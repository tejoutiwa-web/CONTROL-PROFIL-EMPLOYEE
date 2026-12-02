import React, { useState } from 'react';
import axios from 'axios';

const styles = {
  container: {
    background: 'white',
    borderRadius: '14px',
    padding: '35px',
    boxShadow: '0 2px 15px rgba(0,0,0,0.06)',
    fontFamily: 'Segoe UI, sans-serif',
  },
  titre: {
    fontSize: '20px',
    fontWeight: '600',
    color: '#333',
    marginBottom: '25px',
  },
  row: {
    display: 'flex',
    gap: '20px',
    marginBottom: '20px',
  },
  formGroup: {
    flex: 1,
  },
  label: {
    display: 'block',
    fontSize: '13px',
    fontWeight: '500',
    color: '#666',
    marginBottom: '6px',
  },
  input: {
    width: '100%',
    padding: '11px 14px',
    borderRadius: '10px',
    border: '1.5px solid #e0e0e0',
    fontSize: '14px',
    boxSizing: 'border-box',
    outline: 'none',
  },
  uploadBox: {
    border: '2px dashed #c0c7ff',
    borderRadius: '12px',
    padding: '30px',
    textAlign: 'center',
    cursor: 'pointer',
    background: '#f8f9ff',
    marginBottom: '20px',
  },
  uploadText: {
    color: '#5b6af0',
    fontSize: '14px',
    fontWeight: '500',
  },
  btn: {
    padding: '12px 30px',
    background: 'linear-gradient(135deg, #5b6af0, #a78bfa)',
    color: 'white',
    border: 'none',
    borderRadius: '10px',
    fontSize: '15px',
    fontWeight: '600',
    cursor: 'pointer',
    width: '100%',
  },
  loading: {
    textAlign: 'center',
    padding: '30px',
    color: '#5b6af0',
    fontSize: '15px',
  },
  qcmContainer: {
    marginTop: '30px',
  },
  questionCard: {
    background: '#f8f9ff',
    borderRadius: '12px',
    padding: '20px',
    marginBottom: '20px',
    border: '1.5px solid #e0e7ff',
  },
  questionTexte: {
    fontSize: '15px',
    fontWeight: '600',
    color: '#333',
    marginBottom: '15px',
  },
  competenceTag: {
    display: 'inline-block',
    background: '#e0e7ff',
    color: '#5b6af0',
    padding: '3px 10px',
    borderRadius: '20px',
    fontSize: '12px',
    fontWeight: '500',
    marginBottom: '10px',
  },
  choixBtn: {
    display: 'block',
    width: '100%',
    padding: '11px 15px',
    marginBottom: '8px',
    borderRadius: '8px',
    border: '1.5px solid #e0e0e0',
    background: 'white',
    textAlign: 'left',
    cursor: 'pointer',
    fontSize: '14px',
    color: '#333',
    transition: 'all 0.2s',
  },
  choixBtnSelected: {
    display: 'block',
    width: '100%',
    padding: '11px 15px',
    marginBottom: '8px',
    borderRadius: '8px',
    border: '1.5px solid #5b6af0',
    background: '#e0e7ff',
    textAlign: 'left',
    cursor: 'pointer',
    fontSize: '14px',
    color: '#5b6af0',
    fontWeight: '600',
  },
  btnTerminer: {
    padding: '13px 30px',
    background: 'linear-gradient(135deg, #0ea5e9, #6366f1)',
    color: 'white',
    border: 'none',
    borderRadius: '10px',
    fontSize: '15px',
    fontWeight: '600',
    cursor: 'pointer',
    width: '100%',
    marginTop: '10px',
  },
  scoreBox: {
    background: 'linear-gradient(135deg, #e0f0ff, #f0e6ff)',
    borderRadius: '16px',
    padding: '30px',
    textAlign: 'center',
    marginTop: '20px',
  },
  scoreNumber: {
    fontSize: '60px',
    fontWeight: 'bold',
    color: '#5b6af0',
  },
  verdict: {
    fontSize: '18px',
    fontWeight: '600',
    marginTop: '10px',
  },
  commentaire: {
    fontSize: '14px',
    color: '#555',
    marginTop: '10px',
    lineHeight: '1.6',
  }
};

function Evaluation() {
  const [nom, setNom] = useState('');
  const [poste, setPoste] = useState('');
  const [fichier, setFichier] = useState(null);
  const [loading, setLoading] = useState(false);
  const [questions, setQuestions] = useState([]);
  const [reponses, setReponses] = useState({});
  const [etape, setEtape] = useState('formulaire');
  const [score, setScore] = useState(null);
  const [verdict, setVerdict] = useState('');
  const [commentaire, setCommentaire] = useState('');
  const [evaluationId, setEvaluationId] = useState(null);
const [managerChoisi, setManagerChoisi] = useState('');
const [rapportGenere, setRapportGenere] = useState(false);
  async function handleUpload() {
    if (!nom || !poste || !fichier) {
      alert('Remplissez tous les champs et uploadez un CV');
      return;
    }
    setLoading(true);
    try {
      const formData = new FormData();
      formData.append('fichier', fichier);
      formData.append('nom', nom);
      formData.append('poste', poste);

      const response = await axios.post(
        'http://localhost:8080/api/cv/upload',
        formData
      );

     let data = response.data;
if (typeof data === 'string') {
  data = JSON.parse(data);
}
setQuestions(data.competences);
      setEtape('qcm');
    } catch (error) {
      alert('Erreur : ' + error.message);
    }
    setLoading(false);
  }

  function handleChoix(indexQuestion, choix) {
    setReponses({ ...reponses, [indexQuestion]: choix });
  }

  async function handleTerminer() {
    let bonnesReponses = 0;
    questions.forEach((q, i) => {
      if (reponses[i] === q.bonne_reponse) {
        bonnesReponses++;
      }
    });

    const scoreCalcule = Math.round((bonnesReponses / questions.length) * 100);
    setScore(scoreCalcule);

    let verdictTexte = '';
    let commentaireTexte = '';

    if (scoreCalcule >= 80) {
      verdictTexte = ' Compétent';
      commentaireTexte = nom + ' maîtrise bien les compétences de son profil. Son niveau est conforme au poste de ' + poste + '.';
    } else if (scoreCalcule >= 50) {
      verdictTexte = 'Partiellement compétent';
      commentaireTexte = nom + ' présente des lacunes sur certaines compétences. Une formation est recommandée pour le poste de ' + poste + '.';
    } else {
      verdictTexte = 'Insuffisant';
      commentaireTexte = nom + ' ne maîtrise pas suffisamment les compétences pour le poste de ' + poste + '.';
    }

    setVerdict(verdictTexte);
    setCommentaire(commentaireTexte);

    // Sauvegarder en base
    try {
      const response = await axios.post(
        'http://localhost:8080/api/evaluations/sauvegarder',
        {
          nomEmploye: nom,
          poste: poste,
          score: scoreCalcule,
          verdict: verdictTexte,
          commentaire: commentaireTexte,
          questionsJson: JSON.stringify(questions),
        }
      );
      setEvaluationId(response.data.id);
    } catch (e) {
      console.log('Erreur sauvegarde', e);
    }

    setEtape('resultat');
  }
  // ÉTAPE 1 — Formulaire upload
  if (etape === 'formulaire') {
    return (
      <div style={styles.container}>
        <p style={styles.titre}>📋 Nouvelle évaluation</p>

        <div style={styles.row}>
          <div style={styles.formGroup}>
            <label style={styles.label}>Nom complet de l'employé</label>
            <input
              style={styles.input}
              placeholder="Ex: Tejou Tiwa"
              value={nom}
              onChange={e => setNom(e.target.value)}
            />
          </div>
          <div style={styles.formGroup}>
            <label style={styles.label}>Poste occupé</label>
            <input
              style={styles.input}
              placeholder="Ex: Développeur Java"
              value={poste}
              onChange={e => setPoste(e.target.value)}
            />
          </div>
        </div>

        <div
          style={styles.uploadBox}
          onClick={() => document.getElementById('cvInput').click()}
        >
          <p style={{ fontSize: '30px', margin: 0 }}>📄</p>
          <p style={styles.uploadText}>
            {fichier ? '✅ ' + fichier.name : 'Cliquez pour uploader le CV (PDF)'}
          </p>
          <input
            id="cvInput"
            type="file"
            accept=".pdf"
            style={{ display: 'none' }}
            onChange={e => setFichier(e.target.files[0])}
          />
        </div>

        {loading ? (
          <div style={styles.loading}>
            Analyse du CV en cours...
          </div>
        ) : (
          <button style={styles.btn} onClick={handleUpload}>
            Analyser le CV et générer les questions →
          </button>
        )}
      </div>
    );
  }

  // ÉTAPE 2 — QCM
  if (etape === 'qcm') {
    return (
      <div style={styles.container}>
        <p style={styles.titre}>
          Test oral — {nom} | {poste}
        </p>
        <p style={{ color: '#888', fontSize: '13px', marginBottom: '20px' }}>
          Posez chaque question à voix haute et cochez la réponse donnée par l'employé.
        </p>

        <div style={styles.qcmContainer}>
          {questions.map((q, i) => (
            <div key={i} style={styles.questionCard}>
              <span style={styles.competenceTag}>{q.nom}</span>
              <p style={styles.questionTexte}>
                {i + 1}. {q.question}
              </p>
              {q.choix.map((choix, j) => (
                <button
                  key={j}
                  style={
                    reponses[i] === choix
                      ? styles.choixBtnSelected
                      : styles.choixBtn
                  }
                  onClick={() => handleChoix(i, choix)}
                >
                  {choix}
                </button>
              ))}
            </div>
          ))}
        </div>

        <button
          style={styles.btnTerminer}
          onClick={handleTerminer}
          disabled={Object.keys(reponses).length < questions.length}
        >
          Terminer et calculer le score →
        </button>
      </div>
    );
  }

  // ÉTAPE 3 — Résultat
  if (etape === 'resultat') {
  const MANAGERS = [
    { id: 2, nom: 'Paul Manager' },
    { id: 3, nom: 'Sophie Manager' },
  ];

  async function envoyerAuManager() {
    if (!managerChoisi) {
      alert('Choisissez un manager');
      return;
    }
    try {
      await axios.post(
        'http://localhost:8080/api/evaluations/' + evaluationId + '/envoyer-manager',
        { managerChoisi }
      );
      setRapportGenere(true);
    } catch (e) {
      alert('Erreur envoi : ' + e.message);
    }
  }

  return (
    <div style={styles.container}>
      <p style={styles.titre}>📊 Résultat de l'évaluation</p>

      <div style={styles.scoreBox}>
        <p style={{ fontSize: '16px', color: '#555', margin: 0 }}>
          Score de conformité
        </p>
        <p style={styles.scoreNumber}>{score}%</p>
        <p style={styles.verdict}>{verdict}</p>
        <p style={styles.commentaire}>{commentaire}</p>
      </div>

      <div style={{ marginTop: '25px' }}>
        {questions.map((q, i) => (
          <div key={i} style={{
            ...styles.questionCard,
            borderColor: reponses[i] === q.bonne_reponse ? '#86efac' : '#fca5a5'
          }}>
            <span style={styles.competenceTag}>{q.nom}</span>
            <p style={styles.questionTexte}>{q.question}</p>
            <p style={{ fontSize: '13px', color: '#16a34a' }}>
               Bonne réponse : {q.bonne_reponse}
            </p>
            <p style={{ fontSize: '13px', color: reponses[i] === q.bonne_reponse ? '#16a34a' : '#dc2626' }}>
              👤 Réponse donnée : {reponses[i] || 'Non répondu'}
            </p>
          </div>
        ))}
      </div>

      {!rapportGenere ? (
        /* Envoyer au manager */
        <div style={{
          background: '#f8f9ff',
          borderRadius: '12px',
          padding: '20px',
          marginTop: '20px',
          border: '1.5px solid #e0e7ff'
        }}>
          <p style={{ fontWeight: '600', color: '#333', marginBottom: '12px' }}>
             Envoyer au manager pour avis
          </p>
          <select
            style={styles.input}
            value={managerChoisi}
            onChange={e => setManagerChoisi(e.target.value)}
          >
            <option value="">-- Choisir un manager --</option>
            {MANAGERS.map(m => (
              <option key={m.id} value={m.nom}>{m.nom}</option>
            ))}
          </select>
          <button
            style={styles.btnTerminer}
            onClick={envoyerAuManager}
          >
            Envoyer au manager →
          </button>
        </div>
      ) : (
        /* Rapport détaillé généré */
        <div style={{
          background: '#dcfce7',
          borderRadius: '12px',
          padding: '25px',
          marginTop: '20px',
          border: '2px solid #16a34a'
        }}>
          <div style={{ textAlign: 'center', marginBottom: '25px' }}>
            <p style={{ fontSize: '24px', margin: 0 }}>✅ Rapport généré avec succès</p>
            <p style={{ color: '#16a34a', fontWeight: '600', marginTop: '8px' }}>
              Évaluation envoyée à {managerChoisi}
            </p>
          </div>

          <div style={{
            background: 'white',
            borderRadius: '10px',
            padding: '20px',
            marginBottom: '15px'
          }}>
            <h3 style={{ color: '#333', marginTop: 0 }}>📄 Résumé du rapport</h3>
            <table style={{ width: '100%', fontSize: '14px', lineHeight: '2' }}>
              <tbody>
                <tr>
                  <td style={{ fontWeight: '600', color: '#555' }}>Employé :</td>
                  <td style={{ color: '#333' }}>{nom}</td>
                </tr>
                <tr>
                  <td style={{ fontWeight: '600', color: '#555' }}>Poste occupé :</td>
                  <td style={{ color: '#333' }}>{poste}</td>
                </tr>
                <tr>
                  <td style={{ fontWeight: '600', color: '#555' }}>Score final :</td>
                  <td style={{ color: '#5b6af0', fontWeight: '600' }}>{score}%</td>
                </tr>
                <tr>
                  <td style={{ fontWeight: '600', color: '#555' }}>Verdict :</td>
                  <td style={{ color: '#333' }}>{verdict}</td>
                </tr>
                <tr>
                  <td style={{ fontWeight: '600', color: '#555' }}>Nombre de questions :</td>
                  <td style={{ color: '#333' }}>{questions.length}</td>
                </tr>
                <tr>
                  <td style={{ fontWeight: '600', color: '#555' }}>Bonnes réponses :</td>
                  <td style={{ color: '#16a34a', fontWeight: '600' }}>
                    {Object.keys(reponses).reduce((acc, key) => reponses[key] === questions[key].bonne_reponse ? acc + 1 : acc, 0)} / {questions.length}
                  </td>
                </tr>
                <tr>
                  <td style={{ fontWeight: '600', color: '#555' }}>Manager assigné :</td>
                  <td style={{ color: '#333' }}>{managerChoisi}</td>
                </tr>
              </tbody>
            </table>
          </div>

          <div style={{
            background: '#f0fdf4',
            borderRadius: '10px',
            padding: '15px',
            borderLeft: '4px solid #16a34a'
          }}>
            <p style={{ fontWeight: '600', color: '#333', marginTop: 0 }}>📋 Analyse du manager :</p>
            <p style={{ color: '#666', margin: '10px 0', fontStyle: 'italic' }}>
              {commentaire}
            </p>
          </div>
        </div>
      )}

      <button
        style={{ ...styles.btn, marginTop: '15px', background: '#e0e7ff', color: '#5b6af0' }}
        onClick={() => {
          setEtape('formulaire');
          setNom('');
          setPoste('');
          setFichier(null);
          setQuestions([]);
          setReponses({});
          setScore(null);
          setEvaluationId(null);
          setManagerChoisi('');
          setRapportGenere(false);
        }}
      >
        Nouvelle évaluation
      </button>
    </div>
  );
}
}

export default Evaluation;