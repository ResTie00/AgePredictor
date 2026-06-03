import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../stores/authStore';
import { FiMenu, FiX, FiLogOut, FiUser } from 'react-icons/fi';
import '../styles/Navigation.css';

export default function Navigation() {
  const { user, logout } = useAuthStore();
  const navigate = useNavigate();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (!user) {
    return null;
  }

  return (
    <nav className="navbar">
      <div className="navbar-container">
        {/* Logo */}
        <Link to="/dashboard" className="navbar-logo">
          🎯 AgePredictor
        </Link>

        {/* Desktop Menu */}
        <ul className="nav-menu">
          <li className="nav-item">
            <Link to="/dashboard" className="nav-link">
              📸 Предсказание
            </Link>
          </li>
          <li className="nav-item">
            <Link to="/stats" className="nav-link">
              📊 Статистика
            </Link>
          </li>
          <li className="nav-item">
            <Link to="/profile" className="nav-link">
              <FiUser /> Профиль
            </Link>
          </li>
          <li className="nav-item">
            <button onClick={handleLogout} className="nav-link logout-btn">
              <FiLogOut /> Выход
            </button>
          </li>
        </ul>

        {/* Mobile Menu Icon */}
        <div className="hamburger" onClick={() => setMobileMenuOpen(!mobileMenuOpen)}>
          {mobileMenuOpen ? <FiX /> : <FiMenu />}
        </div>

        {/* Mobile Menu */}
        {mobileMenuOpen && (
          <ul className="nav-menu-mobile">
            <li className="nav-item-mobile">
              <Link to="/dashboard" onClick={() => setMobileMenuOpen(false)}>
                📸 Предсказание
              </Link>
            </li>
            <li className="nav-item-mobile">
              <Link to="/stats" onClick={() => setMobileMenuOpen(false)}>
                📊 Статистика
              </Link>
            </li>
            <li className="nav-item-mobile">
              <Link to="/profile" onClick={() => setMobileMenuOpen(false)}>
                👤 Профиль
              </Link>
            </li>
            <li className="nav-item-mobile">
              <button onClick={handleLogout} className="logout-btn">
                🚪 Выход
              </button>
            </li>
          </ul>
        )}
      </div>
    </nav>
  );
}

