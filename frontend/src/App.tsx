import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { LoginPage } from './pages/LoginPage';
import { AgriConnectWorkspace } from './pages/AgriConnectWorkspace';

export const App: React.FC = () => {
  const token = useSelector((s: any) => s.auth.token);
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={token ? <Navigate to="/" replace /> : <LoginPage />} />
        <Route path="/*" element={token ? <AgriConnectWorkspace /> : <Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  );
};

export default App;
