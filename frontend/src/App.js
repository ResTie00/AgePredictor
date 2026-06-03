import React, { useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { useAuthStore } from './stores/authStore';
// Components
import Navigation from './components/Navigation';
import Login from './components/Login';
import Register from './components/Register';
import PredictionPage from './components/PredictionPage';
import StatsPage from './components/StatsPage';
import ProfilePage from './components/ProfilePage';
// Styles
import './styles/Global.css';
// Protected Route Component
function ProtectedRoute({ children }) {
  const { token } = useAuthStore();
  if (!token) {
    return <Navigate to="/login" />;
  }
  return children;
}
function App() {
  const { token, logout } = useAuthStore();
  useEffect(() => {
    // Проверяем токен при загрузке
    const storedToken = localStorage.getItem('token');
    if (!storedToken) {
      logout();
    }
  }, [logout]);
  return (
    <Router>
      {token && <Navigation />}
      <Routes>
        {/* Public Routes */}
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        {/* Protected Routes */}
        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <PredictionPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/stats"
          element={
            <ProtectedRoute>
              <StatsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/profile"
          element={
            <ProtectedRoute>
              <ProfilePage />
            </ProtectedRoute>
          }
        />
        {/* Default Redirect */}
        <Route path="/" element={<Navigate to={token ? '/dashboard' : '/login'} />} />
      </Routes>
    </Router>
  );
}
export default App;
