import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        'Content-Type': 'application/json',
    },
});

// Добавляем JWT токен
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// Обработка ошибок
api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('userId');
            localStorage.removeItem('username');

            window.location.href = '/login';
        }

        return Promise.reject(error);
    }
);

// ==================== AUTH ====================

export const authAPI = {
    register: (username, email, password, passwordConfirm) =>
        api.post('/auth/register', {
            username,
            email,
            password,
            passwordConfirm,
        }),

    login: (username, password) =>
        api.post('/auth/login', {
            username,
            password,
        }),
};

// ==================== PREDICTIONS ====================

export const predictionsAPI = {
    createPrediction: (formData) =>
        api.post('/predictions', formData, {
            headers: {
                'Content-Type': 'multipart/form-data',
            },
        }),

    getPredictions: (userId) =>
        api.get(`/predictions/order/created/${userId}`),

    getPredictionsByStatus: (userId, status) =>
        api.get(`/predictions/order/created/${userId}/${status}`),

    deletePrediction: (id) =>
        api.delete(`/predictions/${id}`),

    getStats: (userId, startDate, endDate) =>
        api.get(`/predictions/stats/${userId}`, {
            params: {
                startDate,
                endDate,
            },
        }),

    getAverageAge: (userId) =>
        api.get(`/predictions/average/age/${userId}`),

    getAverageConfidence: (userId) =>
        api.get(`/predictions/average/conf/${userId}`),

    countByStatus: (userId, status) =>
        api.get('/predictions/count', {
            params: {
                userId,
                predictionStatus: status,
            },
        }),
};

// ==================== USERS ====================

export const userAPI = {
    getUserByUsername: (username) =>
        api.get(`/users/username/${username}`),

    updateUser: (userId, userData) =>
        api.put(`/users/${userId}`, userData),

    deleteUser: (userId) =>
        api.delete(`/users/${userId}`),

    getAllUsers: () =>
        api.get('/users'),
};

export default api;