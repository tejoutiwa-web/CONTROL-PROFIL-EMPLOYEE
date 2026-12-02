import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import DashboardRH from './pages/DashboardRH';
import DashboardManager from './pages/DashboardManager';

function App() {
  const user = JSON.parse(localStorage.getItem('user'));

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" />} />
        <Route path="/login" element={<Login />} />
        <Route path="/dashboard" element={
          user?.role === 'MANAGER'
            ? <DashboardManager />
            : <DashboardRH />
        } />
      </Routes>
    </BrowserRouter>
  );
}

export default App;