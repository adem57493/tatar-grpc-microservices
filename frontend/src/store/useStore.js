import { create } from 'zustand';
import { persist } from 'zustand/middleware';

// Main application store
const useStore = create(
  persist(
    (set, get) => ({
      // Auth state
      isAuthenticated: false,
      user: null,
      accessToken: null,
      refreshToken: null,

      // Login
      login: (userData, accessToken, refreshToken) => {
        localStorage.setItem('accessToken', accessToken);
        localStorage.setItem('refreshToken', refreshToken);
        set({
          isAuthenticated: true,
          user: userData,
          accessToken,
          refreshToken,
        });
      },

      // Logout
      logout: () => {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        set({
          isAuthenticated: false,
          user: null,
          accessToken: null,
          refreshToken: null,
        });
      },

      // Update user
      updateUser: (userData) => set({ user: userData }),

      // Check if authenticated (on app load)
      checkAuth: () => {
        const accessToken = localStorage.getItem('accessToken');
        const refreshToken = localStorage.getItem('refreshToken');
        if (accessToken && refreshToken) {
          set({ accessToken, refreshToken, isAuthenticated: true });
          return true;
        }
        return false;
      },

      // Theme state
      theme: 'dark',
      toggleTheme: () => set((state) => ({ 
        theme: state.theme === 'dark' ? 'light' : 'dark' 
      })),

      // Current quiz
      currentQuiz: null,
      setCurrentQuiz: (quiz) => set({ currentQuiz: quiz }),
      clearCurrentQuiz: () => set({ currentQuiz: null }),

      // Quiz question index
      currentQuestionIndex: 0,
      setCurrentQuestionIndex: (index) => set({ currentQuestionIndex: index }),
      nextQuestion: () => set((state) => ({ 
        currentQuestionIndex: state.currentQuestionIndex + 1 
      })),

      // Answers
      answers: [],
      addAnswer: (answer) => set((state) => ({ 
        answers: [...state.answers, answer] 
      })),
      clearAnswers: () => set({ answers: [], currentQuestionIndex: 0 }),

      // Favorite words
      favoriteWords: [],
      addFavorite: (word) => set((state) => ({
        favoriteWords: [...state.favoriteWords, word]
      })),
      removeFavorite: (wordId) => set((state) => ({
        favoriteWords: state.favoriteWords.filter((w) => w.id !== wordId)
      })),
      isFavorite: (wordId) => get().favoriteWords.some((w) => w.id === wordId),

      // Search history
      searchHistory: [],
      addToSearchHistory: (query) => set((state) => ({
        searchHistory: [query, ...state.searchHistory.filter(q => q !== query)].slice(0, 10)
      })),
      clearSearchHistory: () => set({ searchHistory: [] }),

      // Statistics
      stats: {
        totalSearches: 0,
        totalQuizzes: 0,
        totalCorrectAnswers: 0,
      },
      incrementSearches: () => set((state) => ({
        stats: { ...state.stats, totalSearches: state.stats.totalSearches + 1 }
      })),
      incrementQuizzes: () => set((state) => ({
        stats: { ...state.stats, totalQuizzes: state.stats.totalQuizzes + 1 }
      })),
      addCorrectAnswers: (count) => set((state) => ({
        stats: { ...state.stats, totalCorrectAnswers: state.stats.totalCorrectAnswers + count }
      })),

      // Loading states
      isLoading: false,
      setLoading: (loading) => set({ isLoading: loading }),

      // Error state
      error: null,
      setError: (error) => set({ error }),
      clearError: () => set({ error: null }),
    }),
    {
      name: 'tatarca-storage',
      partialize: (state) => ({
        user: state.user,
        isAuthenticated: state.isAuthenticated,
        theme: state.theme,
        favoriteWords: state.favoriteWords,
        searchHistory: state.searchHistory,
        stats: state.stats,
      }),
    }
  )
);

export default useStore;
