import { useParams, Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { useQuery } from '@tanstack/react-query';
import { 
  ArrowLeft, 
  Heart, 
  BookOpen, 
  Quote,
  GitBranch,
  Tag,
  Loader2
} from 'lucide-react';
import { dictionaryApi } from '../api';
import useStore from '../store/useStore';

function WordDetailPage() {
  const { wordId } = useParams();
  const { addFavorite, removeFavorite, isFavorite } = useStore();

  const { data: word, isLoading, error } = useQuery({
    queryKey: ['word', wordId],
    queryFn: () => dictionaryApi.getWordById(wordId),
    enabled: !!wordId,
    retry: false,
  });

  const handleToggleFavorite = () => {
    if (!word) return;
    if (isFavorite(word.id)) {
      removeFavorite(word.id);
    } else {
      addFavorite(word);
    }
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <Loader2 className="w-8 h-8 text-primary-500 animate-spin" />
      </div>
    );
  }

  if (error || !word) {
    return (
      <div className="glass rounded-2xl p-12 text-center">
        <BookOpen className="w-16 h-16 text-dark-500 mx-auto mb-4" />
        <h3 className="text-xl font-semibold text-white mb-2">
          Word Not Found
        </h3>
        <p className="text-dark-400 mb-4">
          The requested word was not found in the database.
        </p>
        <Link to="/dictionary" className="btn-secondary inline-flex items-center gap-2">
          <ArrowLeft className="w-4 h-4" />
          Back to Dictionary
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6 py-4">
      {/* Back Button */}
      <Link 
        to="/dictionary" 
        className="inline-flex items-center gap-2 text-dark-400 hover:text-white transition-colors"
      >
        <ArrowLeft className="w-4 h-4" />
        Back to Dictionary
      </Link>

      {/* Main Word Card */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        className="glass rounded-2xl p-8"
      >
        <div className="flex items-start justify-between mb-6">
          <div>
            <h1 className="text-4xl font-display font-bold text-gradient mb-2">
              {word.word}
            </h1>
            <div className="flex items-center gap-3">
              <span className="px-3 py-1 bg-primary-500/20 text-primary-400 rounded-full text-sm font-medium uppercase">
                {word.pos}
              </span>
              <span className="text-dark-400">
                {word.lang} ({word.langCode})
              </span>
            </div>
          </div>
          <button
            onClick={handleToggleFavorite}
            className={`p-3 rounded-xl transition-all duration-300 ${
              isFavorite(word.id)
                ? 'bg-accent-500/20 text-accent-400'
                : 'bg-dark-700 text-dark-400 hover:text-accent-400'
            }`}
          >
            <Heart className={`w-6 h-6 ${isFavorite(word.id) ? 'fill-current' : ''}`} />
          </button>
        </div>

        {/* Etymology */}
        {word.etymologyText && (
          <div className="mb-6 p-4 rounded-xl bg-dark-700/30 border border-dark-600">
            <div className="flex items-center gap-2 text-dark-300 mb-2">
              <GitBranch className="w-4 h-4" />
              <span className="font-medium">Etymology</span>
            </div>
            <p className="text-dark-200">{word.etymologyText}</p>
          </div>
        )}

        {/* Senses */}
        {word.senses && word.senses.length > 0 && (
          <div className="space-y-4">
            <h3 className="text-lg font-semibold text-white flex items-center gap-2">
              <BookOpen className="w-5 h-5 text-primary-400" />
              Meanings
            </h3>
            {word.senses.map((sense, index) => (
              <div 
                key={sense.id || index} 
                className="p-4 rounded-xl bg-dark-700/30 border border-dark-600"
              >
                <div className="flex items-start gap-3">
                  <span className="w-6 h-6 rounded-full bg-primary-500/20 text-primary-400 flex items-center justify-center text-sm font-medium">
                    {index + 1}
                  </span>
                  <div className="flex-1">
                    {sense.glosses && (
                      <div className="text-white mb-2">
                        {sense.glosses.join('; ')}
                      </div>
                    )}
                    
                    {/* Tags */}
                    {sense.tags && sense.tags.length > 0 && (
                      <div className="flex flex-wrap gap-2 mb-3">
                        {sense.tags.map((tag, i) => (
                          <span
                            key={i}
                            className="px-2 py-0.5 bg-dark-600 text-dark-300 rounded text-xs"
                          >
                            {tag}
                          </span>
                        ))}
                      </div>
                    )}

                    {/* Examples */}
                    {sense.examples && sense.examples.length > 0 && (
                      <div className="space-y-2 mt-3">
                        {sense.examples.map((example, i) => (
                          <div 
                            key={i} 
                            className="pl-4 border-l-2 border-primary-500/30"
                          >
                            <div className="flex items-start gap-2">
                              <Quote className="w-4 h-4 text-dark-400 mt-1 flex-shrink-0" />
                              <div>
                                <p className="text-dark-200 italic">{example.text}</p>
                                {example.english && (
                                  <p className="text-dark-400 text-sm mt-1">
                                    → {example.english}
                                  </p>
                                )}
                                {example.ref && (
                                  <p className="text-dark-500 text-xs mt-1">
                                    {example.ref}
                                  </p>
                                )}
                              </div>
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </motion.div>

      {/* Word Forms */}
      {word.forms && word.forms.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
          className="glass rounded-2xl p-6"
        >
          <h3 className="text-lg font-semibold text-white flex items-center gap-2 mb-4">
            <Tag className="w-5 h-5 text-primary-400" />
            Word Forms
          </h3>
          <div className="grid grid-cols-2 md:grid-cols-3 gap-3">
            {word.forms.map((form, index) => (
              <div
                key={index}
                className="p-3 rounded-lg bg-dark-700/30 border border-dark-600"
              >
                <div className="font-medium text-white">{form.form}</div>
                {form.tags && form.tags.length > 0 && (
                  <div className="text-sm text-dark-400">
                    {form.tags.join(', ')}
                  </div>
                )}
              </div>
            ))}
          </div>
        </motion.div>
      )}
    </div>
  );
}

export default WordDetailPage;
