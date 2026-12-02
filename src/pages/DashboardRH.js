import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import Evaluation from './Evaluation';
import axios from 'axios';

function DashboardRH() {
  const user = JSON.parse(localStorage.getItem('user'));
  const [page, setPage] = useState('evaluation');
  const [evaluations, setEvaluations] = useState([]);

  useEffect(() => {
    chargerEvaluations();
  }, [page]);

  async function chargerEvaluations() {
    try {
      const res = await axios.get('http://localhost:8080/api/evaluations/toutes');
      setEvaluations(res.data);
    } catch (e) { console.log(e); }
  }

  function renderPage() {
    if (page === 'evaluation') return <Evaluation onTermine={chargerEvaluations} />;
    if (page === 'consultations') return <Consultations evaluations={evaluations} />;
    if (page === 'productivite') return <Productivite evaluations={evaluations} />;
    if (page === 'parametres') return <Parametres />;
    return null;
  }

  return (
    <div style={{ minHeight: '100vh', background: '#f8f9ff', fontFamily: 'Segoe UI, sans-serif' }}>
      <Navbar pageCourante={page} setPage={setPage} />
      <div style={{ padding: '30px 40px' }}>
        <div style={{
          background: 'linear-gradient(135deg, #5b6af0, #a78bfa)',
          borderRadius: '16px', padding: '25px 30px', color: 'white',
          marginBottom: '25px', display: 'flex', justifyContent: 'space-between', alignItems: 'center'
        }}>
          <div>
            <p style={{ fontSize: '22px', fontWeight: 'bold', margin: 0 }}>Bonjour, {user?.nom} </p>
            <p style={{ fontSize: '13px', opacity: 0.85, margin: '4px 0 0' }}>Gérez les évaluations de conformité</p>
          </div>
          <div style={{ display: 'flex', gap: '15px' }}>
            {[
              { n: evaluations.length, l: 'Total évaluations' },
              { n: evaluations.filter(e => e.statut === 'EN_ATTENTE').length, l: 'En attente' },
              { n: evaluations.filter(e => e.statut === 'TERMINE').length, l: 'Terminées' },
            ].map((c, i) => (
              <div key={i} style={{ background: 'rgba(255,255,255,0.2)', borderRadius: '12px', padding: '12px 20px', textAlign: 'center' }}>
                <p style={{ fontSize: '28px', fontWeight: 'bold', margin: 0 }}>{c.n}</p>
                <p style={{ fontSize: '11px', margin: 0, opacity: 0.9 }}>{c.l}</p>
              </div>
            ))}
          </div>
        </div>
        {renderPage()}
      </div>
    </div>
  );
}

function Consultations({ evaluations }) {
  return (
    <div style={{ background: 'white', borderRadius: '14px', padding: '30px', boxShadow: '0 2px 15px rgba(0,0,0,0.06)' }}>
      <p style={{ fontSize: '18px', fontWeight: '600', marginBottom: '20px' }}> Toutes les évaluations</p>
      {evaluations.length === 0 ? (
        <p style={{ color: '#aaa', textAlign: 'center', padding: '40px' }}>Aucune évaluation pour l'instant</p>
      ) : (
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '14px' }}>
          <thead>
            <tr style={{ background: '#f8f9ff' }}>
              {['Employé', 'Poste', 'Score', 'Verdict', 'Statut'].map(h => (
                <th key={h} style={{ padding: '12px', textAlign: 'left', color: '#666', fontWeight: '600' }}>{h}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {evaluations.map(e => (
              <tr key={e.id} style={{ borderBottom: '1px solid #f0f0f0' }}>
                <td style={{ padding: '12px', fontWeight: '500' }}>{e.nomEmploye}</td>
                <td style={{ padding: '12px', color: '#666' }}>{e.poste}</td>
                <td style={{ padding: '12px' }}>
                  <span style={{
                    background: e.score >= 80 ? '#dcfce7' : e.score >= 50 ? '#fef9c3' : '#fee2e2',
                    color: e.score >= 80 ? '#16a34a' : e.score >= 50 ? '#ca8a04' : '#dc2626',
                    padding: '3px 10px', borderRadius: '20px', fontWeight: '600', fontSize: '13px'
                  }}>{e.score}%</span>
                </td>
                <td style={{ padding: '12px', color: '#555' }}>{e.verdict}</td>
                <td style={{ padding: '12px' }}>
                  <span style={{
                    background: e.statut === 'TERMINE' ? '#dcfce7' : '#fef9c3',
                    color: e.statut === 'TERMINE' ? '#16a34a' : '#ca8a04',
                    padding: '3px 10px', borderRadius: '20px', fontSize: '12px'
                  }}>{e.statut}</span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

function Productivite({ evaluations }) {
  const moy = evaluations.length > 0
    ? Math.round(evaluations.reduce((a, e) => a + e.score, 0) / evaluations.length)
    : 0;
  const competents = evaluations.filter(e => e.score >= 80).length;
  const partiels = evaluations.filter(e => e.score >= 50 && e.score < 80).length;
  const insuffisants = evaluations.filter(e => e.score < 50).length;

  return (
    <div style={{ background: 'white', borderRadius: '14px', padding: '30px', boxShadow: '0 2px 15px rgba(0,0,0,0.06)' }}>
      <p style={{ fontSize: '18px', fontWeight: '600', marginBottom: '25px' }}>Productivité des employés</p>
      <div style={{ display: 'flex', gap: '20px', marginBottom: '30px' }}>
        {[
          { n: moy + '%', l: 'Score moyen', c: '#5b6af0', bg: '#e0e7ff' },
          { n: competents, l: 'Compétents', c: '#16a34a', bg: '#dcfce7' },
          { n: partiels, l: 'Partiels', c: '#ca8a04', bg: '#fef9c3' },
          { n: insuffisants, l: 'Insuffisants', c: '#dc2626', bg: '#fee2e2' },
        ].map((c, i) => (
          <div key={i} style={{ flex: 1, background: c.bg, borderRadius: '12px', padding: '20px', textAlign: 'center' }}>
            <p style={{ fontSize: '32px', fontWeight: 'bold', color: c.c, margin: 0 }}>{c.n}</p>
            <p style={{ fontSize: '13px', color: '#666', margin: '5px 0 0' }}>{c.l}</p>
          </div>
        ))}
      </div>
      {evaluations.length > 0 && (
        <div>
          <p style={{ fontWeight: '600', marginBottom: '15px', color: '#333' }}>Détail par employé</p>
          {evaluations.map(e => (
            <div key={e.id} style={{ display: 'flex', alignItems: 'center', gap: '15px', marginBottom: '12px' }}>
              <span style={{ width: '150px', fontSize: '14px', fontWeight: '500' }}>{e.nomEmploye}</span>
              <div style={{ flex: 1, background: '#f0f0f0', borderRadius: '10px', height: '10px' }}>
                <div style={{
                  width: e.score + '%', height: '100%', borderRadius: '10px',
                  background: e.score >= 80 ? '#16a34a' : e.score >= 50 ? '#ca8a04' : '#dc2626'
                }} />
              </div>
              <span style={{ fontSize: '14px', fontWeight: '600', color: '#333', width: '40px' }}>{e.score}%</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

function Parametres() {
  const user = JSON.parse(localStorage.getItem('user'));
  return (
    <div style={{ background: 'white', borderRadius: '14px', padding: '30px', boxShadow: '0 2px 15px rgba(0,0,0,0.06)' }}>
      <p style={{ fontSize: '18px', fontWeight: '600', marginBottom: '25px' }}> Paramètres</p>
      <div style={{ display: 'flex', gap: '20px' }}>
        <div style={{ flex: 1, background: '#f8f9ff', borderRadius: '12px', padding: '25px' }}>
          <p style={{ fontWeight: '600', marginBottom: '15px' }}>Mon profil</p>
          <p style={{ fontSize: '14px', color: '#666', margin: '8px 0' }}>Nom : <strong>{user?.nom}</strong></p>
          <p style={{ fontSize: '14px', color: '#666', margin: '8px 0' }}>Email : <strong>{user?.email}</strong></p>
          <p style={{ fontSize: '14px', color: '#666', margin: '8px 0' }}>Rôle : <strong>{user?.role}</strong></p>
        </div>
        <div style={{ flex: 1, background: '#f8f9ff', borderRadius: '12px', padding: '25px' }}>
          <p style={{ fontWeight: '600', marginBottom: '15px' }}>👥 Managers disponibles</p>
          {[
            { nom: 'Paul Martin', email: 'paul@company.com' },
            { nom: 'Sophie Dubois', email: 'sophie@company.com' },
          ].map((m, i) => (
            <div key={i} style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '10px' }}>
              <div style={{ width: '35px', height: '35px', borderRadius: '50%', background: 'linear-gradient(135deg, #5b6af0, #a78bfa)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'white', fontWeight: 'bold', fontSize: '14px' }}>
                {m.nom.charAt(0)}
              </div>
              <div>
                <p style={{ margin: 0, fontSize: '14px', fontWeight: '500' }}>{m.nom}</p>
                <p style={{ margin: 0, fontSize: '12px', color: '#888' }}>{m.email}</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default DashboardRH;