import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import { useQuery } from '@tanstack/react-query';
import { 
  Search, 
  Filter, 
  ChevronLeft, 
  ChevronRight,
  BookOpen,
  Heart,
  Loader2
} from 'lucide-react';
import { dictionaryApi } from '../api';
import useStore from '../store/useStore';

const wordTypes = [
  { value: '', label: 'All' },
  { value: 'noun', label: 'Noun' },
  { value: 'verb', label: 'Verb' },
  { value: 'adj', label: 'Adjective' },
  { value: 'adv', label: 'Adverb' },
  { value: 'name', label: 'Proper Noun' },
  { value: 'num', label: 'Numeral' },
  { value: 'pron', label: 'Pronoun' },
];

function DictionaryPage() {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedType, setSelectedType] = useState('');
  const [currentPage, setCurrentPage] = useState(0);
  const [debouncedQuery, setDebouncedQuery] = useState('');
  
  const { addToSearchHistory, addFavorite, removeFavorite, isFavorite } = useStore();

  // Debounce search
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(searchQuery);
      setCurrentPage(0);
    }, 300);
    return () => clearTimeout(timer);
  }, [searchQuery]);

  // Fetch words
  const { data, isLoading, error } = useQuery({
    queryKey: ['dictionary', debouncedQuery, selectedType, currentPage],
    queryFn: async () => {
      if (debouncedQuery) {
        addToSearchHistory(debouncedQuery);
        return dictionaryApi.searchWords(debouncedQuery, currentPage, 12);
      }
      if (selectedType) {
        return dictionaryApi.getWordsByType(selectedType, currentPage, 12);
      }
      return dictionaryApi.getAllWords(currentPage, 12);
    },
    retry: false,
  });

  const words = data?.content || [];
  const totalPages = data?.totalPages || 0;
  const totalElements = data?.totalElements || 0;

  const handleToggleFavorite = (word) => {
    if (isFavorite(word.id)) {
      removeFavorite(word.id);
    } else {
      addFavorite(word);
    }
  };

  return (
    <div className="space-y-8 py-4">
      {/* Header */}
      <div className="text-center space-y-4">
        <h1 className="text-4xl font-display font-bold text-white">
          Tatar Dictionary
        </h1>
        <p className="text-dark-300">
          {totalElements > 0 ? `${totalElements.toLocaleString()} words found` : 'Search or filter words'}
        </p>
      </div>

      {/* Search & Filter */}
      <div className="glass rounded-2xl p-6 space-y-4">
        {/* Search Input */}
        <div className="relative">
          <Search className="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-dark-400" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search Tatar or English words..."
            className="input-field pl-12"
          />
        </div>

        {/* Type Filter */}
        <div className="flex flex-wrap gap-2">
          <Filter className="w-5 h-5 text-dark-400 self-center" />
          {wordTypes.map((type) => (
            <button
              key={type.value}
              onClick={() => {
                setSelectedType(type.value);
                setCurrentPage(0);
              }}
              className={`px-4 py-2 rounded-lg text-sm font-medium transition-all duration-300 ${
                selectedType === type.value
                  ? 'bg-primary-500 text-white'
                  : 'bg-dark-700 text-dark-300 hover:bg-dark-600 hover:text-white'
              }`}
            >
              {type.label}
            </button>
          ))}
        </div>
      </div>

      {/* Loading State */}
      {isLoading && (
        <div className="flex items-center justify-center py-20">
          <Loader2 className="w-8 h-8 text-primary-500 animate-spin" />
        </div>
      )}

      {/* Error State */}
      {error && (
        <div className="glass rounded-2xl p-8 text-center">
          <p className="text-accent-400">Error loading data.</p>
          <p className="text-dark-400 text-sm mt-2">
            Make sure backend services are running.
          </p>
        </div>
      )}

      {/* Word Grid */}
      {!isLoading && !error && (
        <AnimatePresence mode="wait">
          <motion.div
            key={`${debouncedQuery}-${selectedType}-${currentPage}`}
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -20 }}
            transition={{ duration: 0.3 }}
            className="grid md:grid-cols-2 lg:grid-cols-3 gap-4"
          >
            {words.map((word, index) => (
              <WordCard 
                key={word.id} 
                word={word} 
                index={index}
                isFavorite={isFavorite(word.id)}
                onToggleFavorite={() => handleToggleFavorite(word)}
              />
            ))}
          </motion.div>
        </AnimatePresence>
      )}

      {/* Empty State */}
      {!isLoading && !error && words.length === 0 && (
        <div className="glass rounded-2xl p-12 text-center">
          <BookOpen className="w-16 h-16 text-dark-500 mx-auto mb-4" />
          <h3 className="text-xl font-semibold text-white mb-2">
            No Words Found
          </h3>
          <p className="text-dark-400">
            Try a different search term or change the filter.
          </p>
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-4">
          <button
            onClick={() => setCurrentPage((p) => Math.max(0, p - 1))}
            disabled={currentPage === 0}
            className="p-2 rounded-lg bg-dark-700 text-white disabled:opacity-50 disabled:cursor-not-allowed hover:bg-dark-600 transition-colors"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          
          <div className="flex items-center gap-2">
            {[...Array(Math.min(5, totalPages))].map((_, i) => {
              const pageNum = Math.min(
                Math.max(currentPage - 2, 0) + i,
                totalPages - 1
              );
              return (
                <button
                  key={pageNum}
                  onClick={() => setCurrentPage(pageNum)}
                  className={`w-10 h-10 rounded-lg font-medium transition-all duration-300 ${
                    currentPage === pageNum
                      ? 'bg-primary-500 text-white'
                      : 'bg-dark-700 text-dark-300 hover:bg-dark-600'
                  }`}
                >
                  {pageNum + 1}
                </button>
              );
            })}
          </div>
          
          <button
            onClick={() => setCurrentPage((p) => Math.min(totalPages - 1, p + 1))}
            disabled={currentPage >= totalPages - 1}
            className="p-2 rounded-lg bg-dark-700 text-white disabled:opacity-50 disabled:cursor-not-allowed hover:bg-dark-600 transition-colors"
          >
            <ChevronRight className="w-5 h-5" />
          </button>
        </div>
      )}
    </div>
  );
}

function WordCard({ word, index, isFavorite, onToggleFavorite }) {
  const mainGloss = word.senses?.[0]?.glosses?.[0] || 'No meaning';
  const pos = word.pos || 'unknown';

  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3, delay: index * 0.05 }}
      className="glass rounded-xl p-5 card-hover group"
    >
      <div className="flex items-start justify-between mb-3">
        <div className="flex-1">
          <Link 
            to={`/dictionary/${word.id}`}
            className="text-xl font-display font-bold text-primary-400 hover:text-primary-300 transition-colors"
          >
            {word.word}
          </Link>
          <span className="ml-2 px-2 py-0.5 text-xs font-medium bg-dark-600 text-dark-300 rounded-full uppercase">
            {pos}
          </span>
        </div>
        <button
          onClick={onToggleFavorite}
          className={`p-2 rounded-lg transition-all duration-300 ${
            isFavorite 
              ? 'text-accent-400 bg-accent-500/10' 
              : 'text-dark-400 hover:text-accent-400 hover:bg-dark-700'
          }`}
        >
          <Heart className={`w-4 h-4 ${isFavorite ? 'fill-current' : ''}`} />
        </button>
      </div>
      
      <p className="text-dark-200 text-sm line-clamp-2 mb-3">
        {mainGloss}
      </p>

      {word.forms && word.forms.length > 0 && (
        <div className="flex flex-wrap gap-1">
          {word.forms.slice(0, 3).map((form, i) => (
            <span 
              key={i} 
              className="px-2 py-0.5 text-xs bg-dark-700/50 text-dark-300 rounded"
            >
              {form.form}
            </span>
          ))}
          {word.forms.length > 3 && (
            <span className="px-2 py-0.5 text-xs bg-dark-700/50 text-dark-400 rounded">
              +{word.forms.length - 3}
            </span>
          )}
        </div>
      )}
    </motion.div>
  );
}

export default DictionaryPage;
