import React, { useState, useRef } from 'react';
import { useAuthStore } from '../stores/authStore';
import { predictionsAPI } from '../services/api';
import { FiUpload } from 'react-icons/fi';
import '../styles/Prediction.css';

export default function PredictionPage() {
    const { user } = useAuthStore();
    const fileInputRef = useRef(null);

    const [selectedImage, setSelectedImage] = useState(null);
    const [imagePreview, setImagePreview] = useState(null);
    const [modelVersion, setModelVersion] = useState('v1.0');

    const [loading, setLoading] = useState(false);
    const [result, setResult] = useState(null);
    const [error, setError] = useState('');



    const handleImageSelect = (e) => {
        const file = e.target.files[0];
        if (!file) return;

        if (!file.type.startsWith('image/')) {
            setError('Пожалуйста выберите изображение');
            return;
        }

        if (file.size > 10 * 1024 * 1024) {
            setError('Размер файла не должен превышать 10MB');
            return;
        }

        setSelectedImage(file);
        setError('');

        const reader = new FileReader();
        reader.onload = (e) => setImagePreview(e.target.result);
        reader.readAsDataURL(file);
    };

    const handlePrediction = async () => {
        if (!selectedImage) {
            setError('Пожалуйста выберите изображение');
            return;
        }

        setLoading(true);
        setError('');
        setResult(null);

        try {
            const formData = new FormData();
            formData.append('image', selectedImage);
            formData.append('modelVersion', modelVersion);

            const response = await predictionsAPI.createPrediction(formData);

            console.log("API RESPONSE:", response.data);

            console.log("RESULT (raw):", response.data);

            setResult(response.data);
        } catch (err) {
            console.log(err);

            setError(
                err.response?.data?.errorMessage ||
                err.response?.data?.message ||
                'Ошибка при определении возраста'
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="prediction-container">

            <div className="prediction-header">
                <h1>📸 Определение возраста</h1>
                <p>Загрузите фотографию, и нейросеть определит возраст</p>
            </div>

            {error && <div className="error-banner">{error}</div>}

            <div className="prediction-content">

                <div className="upload-zone">
                    {imagePreview ? (
                        <div className="image-preview-container">
                            <img src={imagePreview} alt="Preview" className="preview-image" />
                        </div>
                    ) : (
                        <div
                            className="upload-area"
                            onClick={() => fileInputRef.current?.click()}
                        >
                            <FiUpload size={48} />
                            <h3>Перетащите фото сюда</h3>
                            <p>или нажмите для выбора</p>
                        </div>
                    )}

                    <input
                        ref={fileInputRef}
                        type="file"
                        accept="image/*"
                        onChange={handleImageSelect}
                        style={{ display: 'none' }}
                    />
                </div>

                <div className="prediction-settings">

                    <div className="form-group">
                        <label>Версия модели</label>
                        <select
                            value={modelVersion}
                            onChange={(e) => setModelVersion(e.target.value)}
                            disabled={loading}
                        >
                            <option value="v1.0">v1.0</option>
                            <option value="v2.0">v2.0</option>
                        </select>
                    </div>

                    <button
                        className="btn btn-primary btn-large"
                        onClick={handlePrediction}
                        disabled={!selectedImage || loading}
                    >
                        {loading ? '⏳ Обработка...' : '🚀 Определить возраст'}
                    </button>
                </div>
            </div>

            {/* RESULT */}
            {result && (
                <div className="result-card">

                    {result.predictionStatus === 'SUCCESS' ? (
                        <div>
                            <h2>✨ Результат</h2>

                            <div className="age-display">
                                <span className="age-number">{result?.predictedAge ?? result?.data?.predictedAge ?? result?.prediction?.predictedAge}</span>
                                <span className="age-label">лет</span>
                            </div>

                            <div className="result-details">
                                <p>Версия модели: {result.modelVersion}</p>
                            </div>
                        </div>
                    ) : (
                        <div className="result-error">
                            <h2>❌ Ошибка</h2>
                            <p>{result.errorMessage}</p>
                        </div>
                    )}

                    <button
                        className="btn btn-secondary"
                        onClick={() => {
                            setResult(null);
                            setImagePreview(null);
                            setSelectedImage(null);
                        }}
                    >
                        Загрузить новое фото
                    </button>
                </div>
            )}

        </div>
    );
}