import { motion } from 'framer-motion';
import { useQuery } from '@tanstack/react-query';
import { 
  Trophy, 
  Target, 
  Flame, 
  BookOpen,
  TrendingUp,
  CheckCircle,
  Clock,
  Calendar,
  Award
} from 'lucide-react';
import { 
  AreaChart, 
  Area, 
  XAxis, 
  YAxis, 
  CartesianGrid, 
  Tooltip, 
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell
} from 'recharts';
import { learningApi } from '../api';
import useStore from '../store/useStore';

const COLORS = ['#22c55e', '#eab308', '#3b82f6', '#94a3b8'];

function ProgressPage() {
  const { user, stats, favoriteWords } = useStore();

  const { data: progress } = useQuery({
    queryKey: ['user-progress', user.id],
    queryFn: () => learningApi.getUserProgress(user.id),
    retry: false,
  });

  // Mock data for charts
  const weeklyData = [
    { day: 'Mon', words: 12, quizzes: 2 },
    { day: 'Tue', words: 8, quizzes: 1 },
    { day: 'Wed', words: 15, quizzes: 3 },
    { day: 'Thu', words: 10, quizzes: 2 },
    { day: 'Fri', words: 20, quizzes: 4 },
    { day: 'Sat', words: 5, quizzes: 1 },
    { day: 'Sun', words: 18, quizzes: 3 },
  ];

  const wordStatusData = [
    { name: 'Mastered', value: progress?.stats?.totalWordsMastered || 0 },
    { name: 'Reviewing', value: (progress?.learnedWords?.filter(w => w.status === 'REVIEWING')?.length) || 0 },
    { name: 'Learning', value: (progress?.learnedWords?.filter(w => w.status === 'LEARNING')?.length) || 0 },
    { name: 'New', value: (progress?.learnedWords?.filter(w => w.status === 'NEW')?.length) || 0 },
  ].filter(d => d.value > 0);

  return (
    <div className="space-y-8 py-4">
      {/* Header */}
      <div className="text-center space-y-4">
        <h1 className="text-4xl font-display font-bold text-white">
          Learning Progress
        </h1>
        <p className="text-dark-300">
          Track your progress in learning Tatar
        </p>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <StatCard
          icon={Trophy}
          label="Total Points"
          value={progress?.totalPoints || stats.totalCorrectAnswers * 10}
          color="from-amber-500 to-amber-600"
        />
        <StatCard
          icon={Flame}
          label="Day Streak"
          value={progress?.streakDays || 0}
          color="from-accent-500 to-accent-600"
        />
        <StatCard
          icon={BookOpen}
          label="Words Learned"
          value={progress?.learnedWords?.length || 0}
          color="from-primary-500 to-primary-600"
        />
        <StatCard
          icon={Target}
          label="Quizzes Completed"
          value={stats.totalQuizzes}
          color="from-blue-500 to-blue-600"
        />
      </div>

      {/* Charts Row */}
      <div className="grid md:grid-cols-2 gap-6">
        {/* Weekly Progress Chart */}
        <div className="glass rounded-2xl p-6">
          <h3 className="text-lg font-semibold text-white mb-4 flex items-center gap-2">
            <TrendingUp className="w-5 h-5 text-primary-400" />
            Weekly Progress
          </h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={weeklyData}>
                <defs>
                  <linearGradient id="colorWords" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#22c55e" stopOpacity={0.3} />
                    <stop offset="95%" stopColor="#22c55e" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#334155" />
                <XAxis dataKey="day" stroke="#94a3b8" />
                <YAxis stroke="#94a3b8" />
                <Tooltip
                  contentStyle={{
                    backgroundColor: '#1e293b',
                    border: '1px solid #334155',
                    borderRadius: '8px',
                  }}
                />
                <Area
                  type="monotone"
                  dataKey="words"
                  stroke="#22c55e"
                  fillOpacity={1}
                  fill="url(#colorWords)"
                  name="Words"
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Word Status Pie Chart */}
        <div className="glass rounded-2xl p-6">
          <h3 className="text-lg font-semibold text-white mb-4 flex items-center gap-2">
            <Award className="w-5 h-5 text-primary-400" />
            Word Status
          </h3>
          <div className="h-64 flex items-center justify-center">
            {wordStatusData.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={wordStatusData}
                    cx="50%"
                    cy="50%"
                    innerRadius={60}
                    outerRadius={80}
                    paddingAngle={5}
                    dataKey="value"
                  >
                    {wordStatusData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#1e293b',
                      border: '1px solid #334155',
                      borderRadius: '8px',
                    }}
                  />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <div className="text-center text-dark-400">
                <BookOpen className="w-12 h-12 mx-auto mb-2 opacity-50" />
                <p>No words learned yet</p>
              </div>
            )}
          </div>
          {wordStatusData.length > 0 && (
            <div className="flex flex-wrap justify-center gap-4 mt-4">
              {wordStatusData.map((entry, index) => (
                <div key={entry.name} className="flex items-center gap-2">
                  <div
                    className="w-3 h-3 rounded-full"
                    style={{ backgroundColor: COLORS[index % COLORS.length] }}
                  />
                  <span className="text-sm text-dark-300">{entry.name}: {entry.value}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Accuracy Stats */}
      <div className="glass rounded-2xl p-6">
        <h3 className="text-lg font-semibold text-white mb-4 flex items-center gap-2">
          <CheckCircle className="w-5 h-5 text-primary-400" />
          Performance Metrics
        </h3>
        <div className="grid md:grid-cols-3 gap-6">
          <MetricCard
            label="Accuracy Rate"
            value={`${Math.round(progress?.stats?.accuracyRate || 0)}%`}
            icon={Target}
            description="Average correct answer percentage"
          />
          <MetricCard
            label="Total Study Time"
            value={`${progress?.stats?.totalReviewTimeMinutes || 0} min`}
            icon={Clock}
            description="Time spent learning"
          />
          <MetricCard
            label="Learned Today"
            value={progress?.stats?.wordsToday || 0}
            icon={Calendar}
            description="Words studied today"
          />
        </div>
      </div>

      {/* Favorite Words */}
      {favoriteWords.length > 0 && (
        <div className="glass rounded-2xl p-6">
          <h3 className="text-lg font-semibold text-white mb-4 flex items-center gap-2">
            <Award className="w-5 h-5 text-accent-400" />
            Favorite Words ({favoriteWords.length})
          </h3>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
            {favoriteWords.slice(0, 8).map((word) => (
              <div
                key={word.id}
                className="p-3 rounded-lg bg-dark-700/50 border border-dark-600"
              >
                <div className="font-medium text-primary-400">{word.word}</div>
                <div className="text-sm text-dark-400">{word.pos}</div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Learned Words List */}
      {progress?.learnedWords?.length > 0 && (
        <div className="glass rounded-2xl p-6">
          <h3 className="text-lg font-semibold text-white mb-4 flex items-center gap-2">
            <BookOpen className="w-5 h-5 text-primary-400" />
            Studied Words ({progress.learnedWords.length})
          </h3>
          <div className="space-y-2 max-h-64 overflow-y-auto">
            {progress.learnedWords.map((word, index) => (
              <motion.div
                key={word.wordId}
                initial={{ opacity: 0, x: -20 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: index * 0.05 }}
                className="flex items-center justify-between p-3 rounded-lg bg-dark-700/30"
              >
                <div>
                  <span className="text-white font-medium">{word.word || word.wordId}</span>
                  <span className={`ml-2 px-2 py-0.5 text-xs rounded-full ${
                    word.status === 'MASTERED' ? 'bg-primary-500/20 text-primary-400' :
                    word.status === 'REVIEWING' ? 'bg-amber-500/20 text-amber-400' :
                    word.status === 'LEARNING' ? 'bg-blue-500/20 text-blue-400' :
                    'bg-dark-600 text-dark-400'
                  }`}>
                    {word.status === 'MASTERED' ? 'Mastered' :
                     word.status === 'REVIEWING' ? 'Reviewing' :
                     word.status === 'LEARNING' ? 'Learning' : 'New'}
                  </span>
                </div>
                <div className="text-sm text-dark-400">
                  {word.correctCount} ✓ / {word.incorrectCount} ✗
                </div>
              </motion.div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

function StatCard({ icon: Icon, label, value, color }) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      className="glass rounded-xl p-4 card-hover"
    >
      <div className={`w-10 h-10 rounded-lg bg-gradient-to-br ${color} flex items-center justify-center mb-3`}>
        <Icon className="w-5 h-5 text-white" />
      </div>
      <div className="text-2xl font-bold text-white">{value}</div>
      <div className="text-sm text-dark-400">{label}</div>
    </motion.div>
  );
}

function MetricCard({ label, value, icon: Icon, description }) {
  return (
    <div className="p-4 rounded-xl bg-dark-700/30 border border-dark-600">
      <div className="flex items-center gap-3 mb-2">
        <Icon className="w-5 h-5 text-primary-400" />
        <span className="text-dark-300">{label}</span>
      </div>
      <div className="text-2xl font-bold text-white mb-1">{value}</div>
      <div className="text-sm text-dark-500">{description}</div>
    </div>
  );
}

export default ProgressPage;
