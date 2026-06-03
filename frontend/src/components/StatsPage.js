import React, { useState, useEffect } from 'react';
import { useAuthStore } from '../stores/authStore';
import { predictionsAPI } from '../services/api';
import { FiTrash2, FiCalendar } from 'react-icons/fi';
import '../styles/Stats.css';

export default function StatsPage() {
  const { user } = useAuthStore();
  const [predictions, setPredictions] = useState([]);
  const [stats, setStats] = useState({
    averageAge: 0,
    averageConfidence: 0,
    total: 0,
    completed: 0,
    failed: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filter, setFilter] = useState('ALL');

  useEffect(() => {
    loadData();
  }, [user?.id]);

  const loadData = async () => {
    if (!user?.id) return;

    setLoading(true);
    setError('');

    try {
      // Получаем все predictions
      const predictionsRes = await predictionsAPI.getPredictions(user.id);
      setPredictions(predictionsRes.data);

      // Получаем статистику
      const [avgAge, avgConf, countCompleted, countFailed] = await Promise.all([
        predictionsAPI.getAverageAge(user.id),
        predictionsAPI.getAverageConfidence(user.id),
        predictionsAPI.countByStatus(user.id, 'COMPLETED'),
        predictionsAPI.countByStatus(user.id, 'FAILED'),
      ]);

      setStats({
        averageAge: avgAge.data || 0,
        averageConfidence: avgConf.data || 0,
        total: predictionsRes.data.length,
        completed: countCompleted.data || 0,
        failed: countFailed.data || 0,
      });
    } catch (err) {
      setError('Ошибка при загрузке статистики');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Вы уверены?')) return;

    try {
      await predictionsAPI.deletePrediction(id);
      setPredictions(predictions.filter((p) => p.id !== id));
    } catch (err) {
      alert('Ошибка при удалении');
    }
  };

  const filteredPredictions = predictions.filter((p) => {
    if (filter === 'ALL') return true;
    return p.predictionStatus === filter;
  });

  if (loading) {
    return <div className="stats-container"><p>⏳ Загрузка...</p></div>;
  }

  return (
    <div className="stats-container">
      <div className="stats-header">
        <h1>📊 Статистика</h1>
        <p>Анализ ваших предсказаний</p>
      </div>

      {error && <div className="error-banner">{error}</div>}

      {/* Stats Cards */}
      <div className="stats-grid">
        <div className="stat-card">
          <h3>📈 Средний возраст</h3>
          <p className="stat-value">{stats.averageAge.toFixed(1)}</p>
          <p className="stat-subtext">из {stats.total} предсказаний</p>
        </div>

        <div className="stat-card">
          <h3>🎯 Средняя уверенность</h3>
          <p className="stat-value">{(stats.averageConfidence * 100).toFixed(1)}%</p>
          <div className="confidence-mini-bar">
            <div
              className="confidence-fill"
              style={{ width: `${stats.averageConfidence * 100}%` }}
            ></div>
          </div>
        </div>

        <div className="stat-card success">
          <h3>✅ Успешных</h3>
          <p className="stat-value">{stats.completed}</p>
          <p className="stat-percentage">
            {stats.total > 0 ? ((stats.completed / stats.total) * 100).toFixed(0) : 0}%
          </p>
        </div>

        <div className="stat-card error">
          <h3>❌ Ошибок</h3>
          <p className="stat-value">{stats.failed}</p>
          <p className="stat-percentage">
            {stats.total > 0 ? ((stats.failed / stats.total) * 100).toFixed(0) : 0}%
          </p>
        </div>
      </div>

      {/* Predictions List */}
      <div className="predictions-section">
        <div className="section-header">
          <h2>📋 История предсказаний</h2>
          <div className="filter-controls">
            <select value={filter} onChange={(e) => setFilter(e.target.value)}>
              <option value="ALL">Все</option>
              <option value="COMPLETED">Успешные</option>
              <option value="PENDING">В процессе</option>
              <option value="FAILED">Ошибки</option>
            </select>
          </div>
        </div>

        {filteredPredictions.length === 0 ? (
          <div className="empty-state">
            <p>📭 Нет предсказаний</p>
          </div>
        ) : (
          <div className="predictions-list">
            {filteredPredictions.map((pred) => (
              <div key={pred.id} className={`prediction-item ${pred.predictionStatus}`}>
                <div className="prediction-info">
                  <div className="prediction-age">
                    {pred.predictionStatus === 'COMPLETED' ? (
                      <>
                        <span className="age">{pred.predictedAge}</span>
                        <span className="label">лет</span>
                      </>
                    ) : (
                      <span className="status">{pred.predictionStatus}</span>
                    )}
                  </div>

                  <div className="prediction-details">
                    <div className="detail">
                      <span className="label">Уверенность:</span>
                      {pred.confidence ? (
                        <span className="value">
                          {(pred.confidence * 100).toFixed(1)}%
                        </span>
                      ) : (
                        <span className="value">—</span>
                      )}
                    </div>
                    <div className="detail">
                      <span className="label">Дата:</span>
                      <span className="value">
                        {new Date(pred.createdAt).toLocaleString('ru-RU')}
                      </span>
                    </div>
                    <div className="detail">
                      <span className="label">Модель:</span>
                      <span className="value">{pred.modelVersion}</span>
                    </div>
                  </div>
                </div>

                <button
                  className="btn-delete"
                  onClick={() => handleDelete(pred.id)}
                  title="Удалить"
                >
                  <FiTrash2 />
                </button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

