import React from 'react';

const styles = {
  navbar: {
    background: 'white',
    padding: '0 30px',
    height: '65px',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    boxShadow: '0 2px 15px rgba(0,0,0,0.08)',
    position: 'sticky',
    top: 0,
    zIndex: 100,
  },
  logo: {
    fontSize: '20px',
    fontWeight: 'bold',
    color: '#5b6af0',
  },
  menuContainer: {
    display: 'flex',
    gap: '10px',
  },
  menuItem: {
    padding: '8px 18px',
    borderRadius: '8px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: '500',
    color: '#555',
    border: 'none',
    background: 'transparent',
    transition: 'all 0.2s',
  },
  menuItemActive: {
    padding: '8px 18px',
    borderRadius: '8px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: '500',
    color: 'white',
    border: 'none',
    background: 'linear-gradient(135deg, #5b6af0, #a78bfa)',
  },
  userInfo: {
    display: 'flex',
    alignItems: 'center',
    gap: '12px',
  },
  avatar: {
    width: '38px',
    height: '38px',
    borderRadius: '50%',
    background: 'linear-gradient(135deg, #5b6af0, #a78bfa)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    color: 'white',
    fontWeight: 'bold',
    fontSize: '16px',
  },
  userName: {
    fontSize: '14px',
    fontWeight: '500',
    color: '#333',
  },
  logoutBtn: {
    padding: '7px 15px',
    borderRadius: '8px',
    border: '1.5px solid #e0e0e0',
    background: 'white',
    color: '#e74c3c',
    cursor: 'pointer',
    fontSize: '13px',
    fontWeight: '500',
  }
};

const MENUS_RH = [
  { label: '📋 Évaluation', page: 'evaluation' },
  { label: '📊 Consultations', page: 'consultations' },
  { label: '📈 Productivité', page: 'productivite' },
  { label: '⚙️ Paramètres', page: 'parametres' },
];

const MENUS_MANAGER = [
  { label: '📥 Évaluations reçues', page: 'recues' },
  { label: '⚙️ Paramètres', page: 'parametres' },
];

function Navbar({ pageCourante, setPage }) {
  const user = JSON.parse(localStorage.getItem('user'));
  const menus = user?.role === 'MANAGER' ? MENUS_MANAGER : MENUS_RH;

  function handleLogout() {
    localStorage.removeItem('user');
    window.location.href = '/login';
  }

  return (
    <div style={styles.navbar}>
      <div style={styles.logo}>🏢 ProfilCheck</div>

      <div style={styles.menuContainer}>
        {menus.map(menu => (
          <button
            key={menu.page}
            style={pageCourante === menu.page ? styles.menuItemActive : styles.menuItem}
            onClick={() => setPage(menu.page)}
          >
            {menu.label}
          </button>
        ))}
      </div>

      <div style={styles.userInfo}>
        <div style={styles.avatar}>
          {user?.nom?.charAt(0)}
        </div>
        <span style={styles.userName}>{user?.nom}</span>
        <button style={styles.logoutBtn} onClick={handleLogout}>
          Déconnexion
        </button>
      </div>
    </div>
  );
}

export default Navbar;