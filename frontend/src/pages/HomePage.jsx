import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { useQuery } from '@tanstack/react-query';
import { 
  BookOpen, 
  Library,
  Brain,
  Flame,
  Rocket,
  Database,
  Server,
  Layers,
  ArrowRight,
  Sparkles
} from 'lucide-react';
import { dictionaryApi } from '../api';

const features = [
  {
    icon: Library,
    title: 'Rich Dictionary',
    description: '1800+ Tatar-English words from Kaikki.org source',
    color: 'from-primary-500 to-primary-600',
  },
  {
    icon: Brain,
    title: 'Smart Quiz',
    description: 'Effective learning experience with spaced repetition system',
    color: 'from-accent-500 to-accent-600',
  },
  {
    icon: Flame,
    title: 'Progress Tracking',
    description: 'Detailed statistics and learning analytics',
    color: 'from-blue-500 to-blue-600',
  },
  {
    icon: Rocket,
    title: 'High Performance',
    description: 'Low latency data transfer with gRPC protocol',
    color: 'from-amber-500 to-amber-600',
  },
];

const techStack = [
  { icon: Server, name: 'Spring Boot', desc: 'Microservice Backend' },
  { icon: Layers, name: 'gRPC', desc: 'Fast Communication' },
  { icon: Database, name: 'MinIO', desc: 'Object Storage' },
  { icon: Sparkles, name: 'React', desc: 'Modern Frontend' },
];

function HomePage() {
  const { data: stats } = useQuery({
    queryKey: ['dictionary-stats'],
    queryFn: dictionaryApi.getStatistics,
    retry: false,
  });

  const { data: randomWords } = useQuery({
    queryKey: ['random-words'],
    queryFn: () => dictionaryApi.getRandomWords(3),
    retry: false,
  });

  return (
    <div className="space-y-16 py-8">
      {/* Hero Section */}
      <section className="text-center space-y-8">
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6 }}
          className="space-y-4"
        >
          <h1 className="text-5xl md:text-7xl font-display font-bold">
            <span className="text-gradient">Learn Tatar</span>
            <br />
            <span className="text-white">Language Today</span>
          </h1>
          
          <p className="text-xl text-dark-300 max-w-2xl mx-auto">
            Learn Tatar, one of the Turkic languages, with modern technologies.
            Developed with Spring Boot, gRPC and React microservice architecture.
          </p>
        </motion.div>

        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6, delay: 0.2 }}
          className="flex flex-col sm:flex-row items-center justify-center gap-4"
        >
          <Link to="/quiz" className="btn-primary inline-flex items-center gap-2">
            Start Quiz
            <ArrowRight className="w-4 h-4" />
          </Link>
          <Link to="/dictionary" className="btn-secondary inline-flex items-center gap-2">
            Explore Dictionary
            <BookOpen className="w-4 h-4" />
          </Link>
        </motion.div>

        {/* Stats */}
        {stats && (
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6, delay: 0.4 }}
            className="grid grid-cols-2 md:grid-cols-4 gap-4 max-w-3xl mx-auto"
          >
            <StatCard label="Total Words" value={stats.totalWords} />
            <StatCard label="Nouns" value={stats.nouns} />
            <StatCard label="Verbs" value={stats.verbs} />
            <StatCard label="Adjectives" value={stats.adjectives} />
          </motion.div>
        )}
      </section>

      {/* Features */}
      <section className="space-y-8">
        <h2 className="text-3xl font-display font-bold text-center text-white">
          Features
        </h2>
        
        <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-6">
          {features.map((feature, index) => (
            <motion.div
              key={feature.title}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: index * 0.1 }}
              className="glass rounded-2xl p-6 card-hover"
            >
              <div className={`w-12 h-12 rounded-xl bg-gradient-to-br ${feature.color} flex items-center justify-center mb-4`}>
                <feature.icon className="w-6 h-6 text-white" />
              </div>
              <h3 className="text-lg font-semibold text-white mb-2">
                {feature.title}
              </h3>
              <p className="text-dark-400 text-sm">
                {feature.description}
              </p>
            </motion.div>
          ))}
        </div>
      </section>

      {/* Sample Words */}
      {randomWords && randomWords.length > 0 && (
        <section className="space-y-8">
          <h2 className="text-3xl font-display font-bold text-center text-white">
            Sample Words
          </h2>
          
          <div className="grid md:grid-cols-3 gap-6">
            {randomWords.map((word, index) => (
              <motion.div
                key={word.id}
                initial={{ opacity: 0, scale: 0.9 }}
                animate={{ opacity: 1, scale: 1 }}
                transition={{ duration: 0.5, delay: index * 0.1 }}
                className="glass rounded-2xl p-6 card-hover"
              >
                <div className="flex items-start justify-between mb-4">
                  <div>
                    <h3 className="text-2xl font-display font-bold text-primary-400">
                      {word.word}
                    </h3>
                    <span className="text-sm text-dark-400 uppercase tracking-wide">
                      {word.pos}
                    </span>
                  </div>
                </div>
                {word.senses && word.senses[0] && (
                  <p className="text-dark-200">
                    {word.senses[0].glosses?.[0] || 'No meaning'}
                  </p>
                )}
              </motion.div>
            ))}
          </div>
          
          <div className="text-center">
            <Link to="/dictionary" className="text-primary-400 hover:text-primary-300 inline-flex items-center gap-2 transition-colors">
              View all words
              <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </section>
      )}

      {/* Tech Stack */}
      <section className="space-y-8">
        <h2 className="text-3xl font-display font-bold text-center text-white">
          Technology Stack
        </h2>
        
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {techStack.map((tech, index) => (
            <motion.div
              key={tech.name}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: index * 0.1 }}
              className="glass rounded-xl p-4 text-center card-hover"
            >
              <tech.icon className="w-8 h-8 text-primary-400 mx-auto mb-2" />
              <h4 className="font-semibold text-white">{tech.name}</h4>
              <p className="text-sm text-dark-400">{tech.desc}</p>
            </motion.div>
          ))}
        </div>
      </section>
    </div>
  );
}

function StatCard({ label, value }) {
  return (
    <div className="glass rounded-xl p-4 text-center">
      <div className="text-3xl font-bold text-gradient">{value?.toLocaleString() || 0}</div>
      <div className="text-sm text-dark-400">{label}</div>
    </div>
  );
}

export default HomePage;
