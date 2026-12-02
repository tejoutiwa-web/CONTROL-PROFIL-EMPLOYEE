import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import axios from 'axios';

function DashboardManager() {
  const user = JSON.parse(localStorage.getItem('user'));
  const [page, setPage] = useState('recues');
  const [evaluations, setEvaluations] = useState([]);
  const [selected, setSelected] = useState(null);
  const [commentaire, setCommentaire] = useState('');
  const [envoye, setEnvoye] = useState(false);

  useEffect(() => {
    charger();
  }, [page]);

  async function charger() {
    try {
      const res = await axios.get('http://localhost:8080/api/evaluations/toutes');
      setEvaluations(res.data.filter(e => e.statut === 'EN_ATTENTE' || e.statut === 'ENVOYE_MANAGER'));
    } catch (e) { console.log(e); }
  }

  async function envoyerAvis() {
    if (!commentaire) { alert('Entrez un commentaire'); return; }
    try {
      await axios.post('http://localhost:8080/api/evaluations/' + selected.id + '/envoyer-manager', { commentaire });
      setEnvoye(true);
      setSelected(null);
      setCommentaire('');
      charger();
    } catch (e) { alert('Erreur'); }
  }

  return (
    <div style={{ minHeight: '100vh', background: '#f8f9ff', fontFamily: 'Segoe UI, sans-serif' }}>
      <Navbar pageCourante={page} setPage={setPage} />
      <div style={{ padding: '30px 40px' }}>
        <div style={{
          background: 'linear-gradient(135deg, #0ea5e9, #6366f1)',
          borderRadius: '16px', padding: '25px 30px', color: 'white', marginBottom: '25px'
        }}>
          <p style={{ fontSize: '22px', fontWeight: 'bold', margin: 0 }}>Bonjour, {user?.nom} </p>
          <p style={{ fontSize: '13px', opacity: 0.85, margin: '4px 0 0' }}>
            {evaluations.length} évaluation(s) en attente de votre avis
          </p>
        </div>

        {envoye && (
          <div style={{ background: '#dcfce7', color: '#16a34a', padding: '15px', borderRadius: '10px', marginBottom: '20px', fontWeight: '500' }}>
             Avis envoyé avec succès !
          </div>
        )}

        <div style={{ background: 'white', borderRadius: '14px', padding: '30px', boxShadow: '0 2px 15px rgba(0,0,0,0.06)' }}>
          <p style={{ fontSize: '18px', fontWeight: '600', marginBottom: '20px' }}>📥 Évaluations reçues</p>

          {evaluations.length === 0 ? (
            <p style={{ color: '#aaa', textAlign: 'center', padding: '40px' }}>
              Aucune évaluation en attente
            </p>
          ) : evaluations.map(e => (
            <div key={e.id} style={{
              border: '1.5px solid #e0e7ff', borderRadius: '12px',
              padding: '20px', marginBottom: '15px', background: '#f8f9ff'
            }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <div>
                  <p style={{ fontWeight: '600', fontSize: '16px', margin: 0 }}>{e.nomEmploye}</p>
                  <p style={{ color: '#666', fontSize: '13px', margin: '4px 0 0' }}>Poste : {e.poste}</p>
                  <p style={{ color: '#666', fontSize: '13px', margin: '4px 0 0' }}>
                    Score test : <strong style={{ color: e.score >= 80 ? '#16a34a' : e.score >= 50 ? '#ca8a04' : '#dc2626' }}>{e.score}%</strong>
                  </p>
                  <p style={{ color: '#666', fontSize: '13px', margin: '4px 0 0' }}>Verdict : {e.verdict}</p>
                </div>
                <button
                  style={{
                    padding: '10px 20px', background: 'linear-gradient(135deg, #5b6af0, #a78bfa)',
                    color: 'white', border: 'none', borderRadius: '10px', cursor: 'pointer', fontWeight: '600'
                  }}
                  onClick={() => { setSelected(e); setEnvoye(false); }}
                >
                  Donner mon avis →
                </button>
              </div>

              {selected?.id === e.id && (
                <div style={{ marginTop: '20px', borderTop: '1px solid #e0e7ff', paddingTop: '20px' }}>
                  <p style={{ fontWeight: '600', marginBottom: '10px' }}>💬 Votre commentaire sur {e.nomEmploye} :</p>
                  <textarea
                    style={{
                      width: '100%', padding: '12px', borderRadius: '10px',
                      border: '1.5px solid #e0e0e0', fontSize: '14px',
                      boxSizing: 'border-box', minHeight: '100px', outline: 'none', resize: 'vertical'
                    }}
                    placeholder="Donnez votre avis sur cet employé..."
                    value={commentaire}
                    onChange={e => setCommentaire(e.target.value)}
                  />
                  <button
                    style={{
                      marginTop: '10px', padding: '11px 25px',
                      background: 'linear-gradient(135deg, #0ea5e9, #6366f1)',
                      color: 'white', border: 'none', borderRadius: '10px',
                      cursor: 'pointer', fontWeight: '600'
                    }}
                    onClick={envoyerAvis}
                  >
                    ✅ Valider et envoyer au RH
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default DashboardManager;