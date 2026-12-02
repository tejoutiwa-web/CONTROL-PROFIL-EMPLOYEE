import React, { useState } from 'react';

const USERS = [
  { id: 1, email: 'rh@company.com', password: '1234', role: 'RH', nom: 'Marie RH' },
  { id: 2, email: 'paul@company.com', password: '1234', role: 'MANAGER', nom: 'Paul Martin' },
  { id: 3, email: 'sophie@company.com', password: '1234', role: 'MANAGER', nom: 'Sophie Dubois' },
];

function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [erreur, setErreur] = useState('');

  function handleLogin() {
    const user = USERS.find(u => u.email === email && u.password === password);
    if (!user) { setErreur('Email ou mot de passe incorrect'); return; }
    localStorage.setItem('user', JSON.stringify(user));
    window.location.href = '/dashboard';
  }

  return (
    <div style={{
      minHeight: '100vh',
      background: 'linear-gradient(135deg, #e0f0ff 0%, #f0e6ff 100%)',
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      fontFamily: 'Segoe UI, sans-serif'
    }}>
      <div style={{
        background: 'white', borderRadius: '20px', padding: '50px 40px',
        width: '400px', boxShadow: '0 10px 40px rgba(0,0,0,0.1)'
      }}>
        <div style={{ textAlign: 'center', marginBottom: '30px' }}>
          <p style={{ fontSize: '32px', margin: 0 }}>🏢</p>
          <p style={{ fontSize: '24px', fontWeight: 'bold', color: '#5b6af0', margin: '5px 0' }}>ProfilCheck</p>
          <p style={{ fontSize: '13px', color: '#999', margin: 0 }}>Contrôle de conformité des profils</p>
        </div>

        <label style={{ fontSize: '13px', color: '#666', fontWeight: '500' }}>Email</label>
        <input
          style={{ width: '100%', padding: '11px', borderRadius: '10px', border: '1.5px solid #e0e0e0', fontSize: '14px', marginTop: '5px', marginBottom: '15px', boxSizing: 'border-box', outline: 'none' }}
          type="email" placeholder="votre@email.com"
          value={email} onChange={e => setEmail(e.target.value)}
        />

        <label style={{ fontSize: '13px', color: '#666', fontWeight: '500' }}>Mot de passe</label>
        <input
          style={{ width: '100%', padding: '11px', borderRadius: '10px', border: '1.5px solid #e0e0e0', fontSize: '14px', marginTop: '5px', marginBottom: '20px', boxSizing: 'border-box', outline: 'none' }}
          type="password" placeholder="••••••••"
          value={password} onChange={e => setPassword(e.target.value)}
          onKeyPress={e => e.key === 'Enter' && handleLogin()}
        />

        <button
          style={{ width: '100%', padding: '13px', background: 'linear-gradient(135deg, #5b6af0, #a78bfa)', color: 'white', border: 'none', borderRadius: '10px', fontSize: '15px', fontWeight: '600', cursor: 'pointer' }}
          onClick={handleLogin}
        >
          Se connecter →
        </button>

        {erreur && <p style={{ color: '#e74c3c', fontSize: '13px', textAlign: 'center', marginTop: '10px' }}>{erreur}</p>}

        <div style={{ marginTop: '25px', background: '#f8f9ff', borderRadius: '10px', padding: '15px', fontSize: '12px', color: '#888' }}>
          <p style={{ margin: '0 0 5px', fontWeight: '600', color: '#5b6af0' }}>Comptes de test :</p>
          <p style={{ margin: '2px 0' }}> RH : rh@company.com / 1234</p>
          <p style={{ margin: '2px 0' }}> Manager : paul@company.com / 1234</p>
          <p style={{ margin: '2px 0' }}> Manager : sophie@company.com / 1234</p>
        </div>
      </div>
    </div>
  );
}

export default Login;