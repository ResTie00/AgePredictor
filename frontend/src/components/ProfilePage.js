import React, { useState } from 'react';
import { useAuthStore } from '../stores/authStore';
import { userAPI } from '../services/api';
import '../styles/Profile.css';

export default function ProfilePage() {
  const { user } = useAuthStore();
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const handleUpdateProfile = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMessage('');
    setError('');

    try {
      const formData = new FormData(e.target);
      const userData = Object.fromEntries(formData);

      await userAPI.updateUser(userData);
      setMessage('✅ Профиль успешно обновлен');
    } catch (err) {
      const data = err.response?.data;
      let msg = 'Ошибка при обновлении';
      if (data) {
        if (typeof data === 'string') msg = data;
        else if (data.message) msg = data.message;
        else if (data.error) msg = data.error;
      }
      setError(typeof msg === 'string' ? msg : JSON.stringify(msg));
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteAccount = async () => {
    if (!window.confirm('Это действие необратимо. Вы уверены?')) return;

    setLoading(true);
    setError('');

    try {
      await userAPI.deleteUser(user?.id);
      // Очистить авторизацию и перейти на login
      window.location.href = '/login';
    } catch (err) {
      setError('Ошибка при удалении аккаунта');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="profile-container">
      <div className="profile-header">
        <h1>👤 Мой профиль</h1>
      </div>

      {message && <div className="success-banner">{message}</div>}
      {error && <div className="error-banner">{error}</div>}

      <div className="profile-card">
        <div className="profile-info">
          <div className="info-section">
            <h2>Информация профиля</h2>
            <div className="info-item">
              <span className="label">Username:</span>
              <span className="value">{user?.username}</span>
            </div>
            <div className="info-item">
              <span className="label">Email:</span>
              <span className="value">{user?.email}</span>
            </div>
            <div className="info-item">
              <span className="label">ID:</span>
              <span className="value">{user?.id}</span>
            </div>
          </div>
        </div>

        <form onSubmit={handleUpdateProfile} className="profile-form">
          <h2>Обновить данные</h2>

          <div className="form-group">
            <label>Email</label>
            <input
              type="email"
              name="email"
              defaultValue={user?.email}
              disabled={loading}
            />
          </div>

          <div className="form-group">
            <label>Имя</label>
            <input
              type="text"
              name="firstName"
              placeholder="Ваше имя"
              disabled={loading}
            />
          </div>

          <div className="form-group">
            <label>Фамилия</label>
            <input
              type="text"
              name="lastName"
              placeholder="Ваша фамилия"
              disabled={loading}
            />
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Сохранение...' : 'Сохранить'}
          </button>
        </form>
      </div>

      <div className="danger-zone">
        <h2>⚠️ Опасная зона</h2>
        <p>Это действие невозможно отменить. Все данные будут удалены.</p>
        <button
          className="btn btn-danger"
          onClick={handleDeleteAccount}
          disabled={loading}
        >
          Удалить аккаунт
        </button>
      </div>
    </div>
  );
}

