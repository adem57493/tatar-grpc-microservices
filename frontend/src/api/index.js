import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - add auth token and performance measurement
api.interceptors.request.use((config) => {
  config.metadata = { startTime: new Date() };
  
  // Add auth token if exists
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  
  return config;
});

// Response interceptor - performance measurement and token refresh
api.interceptors.response.use(
  (response) => {
    const endTime = new Date();
    const duration = endTime - response.config.metadata.startTime;
    response.duration = duration;
    console.log(`[API] ${response.config.method.toUpperCase()} ${response.config.url} - ${duration}ms`);
    return response;
  },
  async (error) => {
    const originalRequest = error.config;
    
    // If 401 and not already retrying, try to refresh token
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      
      const refreshToken = localStorage.getItem('refreshToken');
      if (refreshToken) {
        try {
          const response = await axios.post(`${API_BASE_URL}/api/v1/auth/refresh`, {
            refreshToken
          });
          
          if (response.data.success) {
            localStorage.setItem('accessToken', response.data.accessToken);
            localStorage.setItem('refreshToken', response.data.refreshToken);
            
            originalRequest.headers.Authorization = `Bearer ${response.data.accessToken}`;
            return api(originalRequest);
          }
        } catch (refreshError) {
          // Refresh failed, clear tokens
          localStorage.removeItem('accessToken');
          localStorage.removeItem('refreshToken');
          localStorage.removeItem('user');
          window.location.href = '/login';
        }
      }
    }
    
    console.error('[API Error]', error.response?.data || error.message);
    return Promise.reject(error);
  }
);

// Auth API
export const authApi = {
  // Register
  register: async (email, password, username, fullName) => {
    const response = await api.post('/api/v1/auth/register', {
      email,
      password,
      username,
      fullName,
    });
    return response.data;
  },

  // Login
  login: async (email, password) => {
    const response = await api.post('/api/v1/auth/login', {
      email,
      password,
    });
    return response.data;
  },

  // Validate token
  validateToken: async (token) => {
    const response = await api.post('/api/v1/auth/validate', { token });
    return response.data;
  },

  // Refresh token
  refreshToken: async (refreshToken) => {
    const response = await api.post('/api/v1/auth/refresh', { refreshToken });
    return response.data;
  },

  // Get profile
  getProfile: async () => {
    const response = await api.get('/api/v1/auth/me');
    return response.data;
  },

  // Update profile
  updateProfile: async (username, fullName, avatarUrl) => {
    const response = await api.put('/api/v1/auth/profile', {
      username,
      fullName,
      avatarUrl,
    });
    return response.data;
  },

  // Change password
  changePassword: async (currentPassword, newPassword) => {
    const response = await api.post('/api/v1/auth/change-password', {
      currentPassword,
      newPassword,
    });
    return response.data;
  },

  // Logout
  logout: async () => {
    const response = await api.post('/api/v1/auth/logout');
    return response.data;
  },
};

// Dictionary API
export const dictionaryApi = {
  // Search words
  searchWords: async (query, page = 0, size = 10) => {
    const response = await api.get('/api/v1/dictionary/search', {
      params: { query, page, size },
    });
    return response.data;
  },

  // Get all words
  getAllWords: async (page = 0, size = 10) => {
    const response = await api.get('/api/v1/dictionary', {
      params: { page, size },
    });
    return response.data;
  },

  // Get word by ID
  getWordById: async (id) => {
    const response = await api.get(`/api/v1/dictionary/${id}`);
    return response.data;
  },

  // Get word by name
  getWordByName: async (word) => {
    const response = await api.get(`/api/v1/dictionary/word/${word}`);
    return response.data;
  },

  // Get words by type
  getWordsByType: async (pos, page = 0, size = 10) => {
    const response = await api.get(`/api/v1/dictionary/type/${pos}`, {
      params: { page, size },
    });
    return response.data;
  },

  // Get random words
  getRandomWords: async (count = 5) => {
    const response = await api.get('/api/v1/dictionary/random', {
      params: { count },
    });
    return response.data;
  },

  // Search by gloss
  searchByGloss: async (query, page = 0, size = 10) => {
    const response = await api.get('/api/v1/dictionary/gloss', {
      params: { query, page, size },
    });
    return response.data;
  },

  // Get statistics
  getStatistics: async () => {
    const response = await api.get('/api/v1/dictionary/stats');
    return response.data;
  },

  // Load data
  loadData: async (filePath) => {
    const response = await api.post('/api/v1/dictionary/load', null, {
      params: { filePath },
    });
    return response.data;
  },
};

// Learning API
export const learningApi = {
  // Create quiz
  createQuiz: async (userId, quizType = 'WORD_TO_MEANING', questionCount = 5, wordType = null) => {
    const response = await api.post('/api/v1/learning/quiz', {
      userId,
      quizType,
      questionCount,
      wordType,
    });
    return response.data;
  },

  // Get quiz
  getQuiz: async (quizId) => {
    const response = await api.get(`/api/v1/learning/quiz/${quizId}`);
    return response.data;
  },

  // Submit answer
  submitAnswer: async (quizId, questionId, userId, selectedAnswer) => {
    const response = await api.post(`/api/v1/learning/quiz/${quizId}/answer`, {
      questionId,
      userId,
      selectedAnswer,
    });
    return response.data;
  },

  // Complete quiz
  completeQuiz: async (quizId) => {
    const response = await api.post(`/api/v1/learning/quiz/${quizId}/complete`);
    return response.data;
  },

  // Get user quizzes
  getUserQuizzes: async (userId) => {
    const response = await api.get(`/api/v1/learning/user/${userId}/quizzes`);
    return response.data;
  },

  // Get user progress
  getUserProgress: async (userId) => {
    const response = await api.get(`/api/v1/learning/user/${userId}/progress`);
    return response.data;
  },

  // Update word status
  updateWordStatus: async (userId, wordId, status) => {
    const response = await api.put(`/api/v1/learning/user/${userId}/word/${wordId}/status`, {
      status,
    });
    return response.data;
  },
};

export default api;
