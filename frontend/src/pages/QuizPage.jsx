import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { useMutation } from '@tanstack/react-query';
import { 
  Play, 
  CheckCircle, 
  XCircle, 
  ArrowRight, 
  Trophy,
  RotateCcw,
  Loader2,
  Target,
  Zap
} from 'lucide-react';
import { learningApi } from '../api';
import useStore from '../store/useStore';

const quizTypes = [
  { 
    value: 'WORD_TO_MEANING', 
    label: 'Word to Meaning',
    description: 'See Tatar word, find English meaning',
    icon: Target
  },
  { 
    value: 'MEANING_TO_WORD', 
    label: 'Meaning to Word',
    description: 'See English meaning, find Tatar word',
    icon: Zap
  },
];

function QuizPage() {
  const { user, incrementQuizzes, addCorrectAnswers } = useStore();
  const [selectedType, setSelectedType] = useState('WORD_TO_MEANING');
  const [questionCount, setQuestionCount] = useState(5);
  const [quizState, setQuizState] = useState('idle'); // idle, playing, finished
  const [currentQuiz, setCurrentQuiz] = useState(null);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [selectedAnswer, setSelectedAnswer] = useState(null);
  const [answerResult, setAnswerResult] = useState(null);
  const [score, setScore] = useState(0);
  const [answers, setAnswers] = useState([]);

  // Create quiz mutation
  const createQuizMutation = useMutation({
    mutationFn: () => learningApi.createQuiz(user.id, selectedType, questionCount),
    onSuccess: (data) => {
      setCurrentQuiz(data);
      setQuizState('playing');
      setCurrentQuestionIndex(0);
      setScore(0);
      setAnswers([]);
    },
  });

  // Submit answer mutation
  const submitAnswerMutation = useMutation({
    mutationFn: ({ questionId, answer }) => 
      learningApi.submitAnswer(currentQuiz.id, questionId, user.id, answer),
    onSuccess: (result) => {
      setAnswerResult(result);
      if (result.isCorrect) {
        setScore((s) => s + 1);
      }
      setAnswers((prev) => [...prev, {
        questionIndex: currentQuestionIndex,
        isCorrect: result.isCorrect,
        selectedAnswer,
        correctAnswer: result.correctAnswer,
      }]);
    },
  });

  const currentQuestion = currentQuiz?.questions?.[currentQuestionIndex];
  const isLastQuestion = currentQuestionIndex >= (currentQuiz?.questions?.length || 0) - 1;

  const handleStartQuiz = () => {
    createQuizMutation.mutate();
  };

  const handleSelectAnswer = (answer) => {
    if (answerResult) return; // Already answered
    setSelectedAnswer(answer);
    submitAnswerMutation.mutate({
      questionId: currentQuestion.id,
      answer: answer,
    });
  };

  const handleNextQuestion = () => {
    if (isLastQuestion) {
      setQuizState('finished');
      incrementQuizzes();
      addCorrectAnswers(score);
    } else {
      setCurrentQuestionIndex((i) => i + 1);
      setSelectedAnswer(null);
      setAnswerResult(null);
    }
  };

  const handleRestartQuiz = () => {
    setQuizState('idle');
    setCurrentQuiz(null);
    setCurrentQuestionIndex(0);
    setSelectedAnswer(null);
    setAnswerResult(null);
    setScore(0);
    setAnswers([]);
  };

  return (
    <div className="max-w-3xl mx-auto space-y-8 py-4">
      <AnimatePresence mode="wait">
        {quizState === 'idle' && (
          <QuizSetup
            key="setup"
            selectedType={selectedType}
            setSelectedType={setSelectedType}
            questionCount={questionCount}
            setQuestionCount={setQuestionCount}
            onStart={handleStartQuiz}
            isLoading={createQuizMutation.isPending}
          />
        )}

        {quizState === 'playing' && currentQuestion && (
          <QuizQuestion
            key={`question-${currentQuestionIndex}`}
            question={currentQuestion}
            questionNumber={currentQuestionIndex + 1}
            totalQuestions={currentQuiz.questions.length}
            selectedAnswer={selectedAnswer}
            answerResult={answerResult}
            onSelectAnswer={handleSelectAnswer}
            onNext={handleNextQuestion}
            isLastQuestion={isLastQuestion}
            isLoading={submitAnswerMutation.isPending}
            score={score}
          />
        )}

        {quizState === 'finished' && (
          <QuizResults
            key="results"
            score={score}
            totalQuestions={currentQuiz?.questions?.length || 0}
            answers={answers}
            onRestart={handleRestartQuiz}
          />
        )}
      </AnimatePresence>
    </div>
  );
}

function QuizSetup({ selectedType, setSelectedType, questionCount, setQuestionCount, onStart, isLoading }) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -20 }}
      className="space-y-8"
    >
      {/* Header */}
      <div className="text-center space-y-4">
        <h1 className="text-4xl font-display font-bold text-white">Start Quiz</h1>
        <p className="text-dark-300">Test your Tatar knowledge!</p>
      </div>

      {/* Quiz Type Selection */}
      <div className="glass rounded-2xl p-6 space-y-4">
        <h3 className="text-lg font-semibold text-white">Quiz Type</h3>
        <div className="grid md:grid-cols-2 gap-4">
          {quizTypes.map((type) => (
            <button
              key={type.value}
              onClick={() => setSelectedType(type.value)}
              className={`p-4 rounded-xl text-left transition-all duration-300 ${
                selectedType === type.value
                  ? 'bg-primary-500/20 border-2 border-primary-500'
                  : 'bg-dark-700/50 border-2 border-transparent hover:border-dark-500'
              }`}
            >
              <type.icon className={`w-6 h-6 mb-2 ${
                selectedType === type.value ? 'text-primary-400' : 'text-dark-400'
              }`} />
              <h4 className="font-semibold text-white">{type.label}</h4>
              <p className="text-sm text-dark-400 mt-1">{type.description}</p>
            </button>
          ))}
        </div>
      </div>

      {/* Question Count */}
      <div className="glass rounded-2xl p-6 space-y-4">
        <h3 className="text-lg font-semibold text-white">Number of Questions</h3>
        <div className="flex gap-3">
          {[5, 10, 15, 20].map((count) => (
            <button
              key={count}
              onClick={() => setQuestionCount(count)}
              className={`flex-1 py-3 rounded-xl font-medium transition-all duration-300 ${
                questionCount === count
                  ? 'bg-primary-500 text-white'
                  : 'bg-dark-700 text-dark-300 hover:bg-dark-600'
              }`}
            >
              {count}
            </button>
          ))}
        </div>
      </div>

      {/* Start Button */}
      <button
        onClick={onStart}
        disabled={isLoading}
        className="btn-primary w-full py-4 text-lg flex items-center justify-center gap-2"
      >
        {isLoading ? (
          <Loader2 className="w-5 h-5 animate-spin" />
        ) : (
          <>
            <Play className="w-5 h-5" />
            Start Quiz
          </>
        )}
      </button>
    </motion.div>
  );
}

function QuizQuestion({ 
  question, 
  questionNumber, 
  totalQuestions, 
  selectedAnswer, 
  answerResult,
  onSelectAnswer, 
  onNext, 
  isLastQuestion,
  isLoading,
  score
}) {
  return (
    <motion.div
      initial={{ opacity: 0, x: 50 }}
      animate={{ opacity: 1, x: 0 }}
      exit={{ opacity: 0, x: -50 }}
      className="space-y-6"
    >
      {/* Progress */}
      <div className="glass rounded-xl p-4">
        <div className="flex items-center justify-between mb-2">
          <span className="text-dark-300">
            Question {questionNumber} / {totalQuestions}
          </span>
          <span className="text-primary-400 font-medium">
            Score: {score}
          </span>
        </div>
        <div className="w-full h-2 bg-dark-700 rounded-full overflow-hidden">
          <motion.div
            initial={{ width: 0 }}
            animate={{ width: `${(questionNumber / totalQuestions) * 100}%` }}
            className="h-full bg-gradient-to-r from-primary-500 to-primary-400"
          />
        </div>
      </div>

      {/* Question */}
      <div className="glass rounded-2xl p-8 text-center">
        <h2 className="text-2xl font-display font-bold text-white">
          {question.questionText}
        </h2>
      </div>

      {/* Options */}
      <div className="grid gap-3">
        {question.options.map((option) => {
          const isSelected = selectedAnswer === option.text;
          const isCorrect = answerResult && option.text === answerResult.correctAnswer;
          const isWrong = answerResult && isSelected && !answerResult.isCorrect;

          return (
            <button
              key={option.id}
              onClick={() => onSelectAnswer(option.text)}
              disabled={!!answerResult || isLoading}
              className={`p-4 rounded-xl text-left transition-all duration-300 flex items-center gap-4 ${
                isCorrect
                  ? 'bg-primary-500/20 border-2 border-primary-500'
                  : isWrong
                  ? 'bg-accent-500/20 border-2 border-accent-500'
                  : isSelected
                  ? 'bg-dark-600 border-2 border-primary-500'
                  : 'bg-dark-700/50 border-2 border-transparent hover:border-dark-500'
              } ${!answerResult && !isLoading ? 'cursor-pointer' : 'cursor-default'}`}
            >
              <div className={`w-8 h-8 rounded-full flex items-center justify-center ${
                isCorrect
                  ? 'bg-primary-500'
                  : isWrong
                  ? 'bg-accent-500'
                  : 'bg-dark-600'
              }`}>
                {isCorrect ? (
                  <CheckCircle className="w-5 h-5 text-white" />
                ) : isWrong ? (
                  <XCircle className="w-5 h-5 text-white" />
                ) : (
                  <span className="text-dark-300 font-medium">
                    {String.fromCharCode(65 + question.options.indexOf(option))}
                  </span>
                )}
              </div>
              <span className={`flex-1 font-medium ${
                isCorrect || isWrong ? 'text-white' : 'text-dark-200'
              }`}>
                {option.text}
              </span>
            </button>
          );
        })}
      </div>

      {/* Answer Feedback */}
      {answerResult && (
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          className={`p-4 rounded-xl flex items-center gap-4 ${
            answerResult.isCorrect ? 'bg-primary-500/20' : 'bg-accent-500/20'
          }`}
        >
          {answerResult.isCorrect ? (
            <CheckCircle className="w-6 h-6 text-primary-400" />
          ) : (
            <XCircle className="w-6 h-6 text-accent-400" />
          )}
          <span className={answerResult.isCorrect ? 'text-primary-300' : 'text-accent-300'}>
            {answerResult.isCorrect ? 'Correct!' : `Wrong. Correct answer: ${answerResult.correctAnswer}`}
          </span>
        </motion.div>
      )}

      {/* Next Button */}
      {answerResult && (
        <motion.button
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          onClick={onNext}
          className="btn-primary w-full py-4 flex items-center justify-center gap-2"
        >
          {isLastQuestion ? (
            <>
              <Trophy className="w-5 h-5" />
              See Results
            </>
          ) : (
            <>
              Next Question
              <ArrowRight className="w-5 h-5" />
            </>
          )}
        </motion.button>
      )}
    </motion.div>
  );
}

function QuizResults({ score, totalQuestions, answers, onRestart }) {
  const percentage = Math.round((score / totalQuestions) * 100);
  
  return (
    <motion.div
      initial={{ opacity: 0, scale: 0.9 }}
      animate={{ opacity: 1, scale: 1 }}
      exit={{ opacity: 0, scale: 0.9 }}
      className="space-y-8"
    >
      {/* Score Card */}
      <div className="glass rounded-2xl p-8 text-center space-y-6">
        <div className="w-24 h-24 mx-auto rounded-full bg-gradient-to-br from-primary-500 to-primary-600 flex items-center justify-center">
          <Trophy className="w-12 h-12 text-white" />
        </div>
        
        <div>
          <h2 className="text-4xl font-display font-bold text-gradient">
            {score} / {totalQuestions}
          </h2>
          <p className="text-dark-300 mt-2">
            {percentage}% Success Rate
          </p>
        </div>

        <div className={`inline-block px-4 py-2 rounded-full text-sm font-medium ${
          percentage >= 80
            ? 'bg-primary-500/20 text-primary-400'
            : percentage >= 60
            ? 'bg-amber-500/20 text-amber-400'
            : 'bg-accent-500/20 text-accent-400'
        }`}>
          {percentage >= 80
            ? 'Excellent! 🎉'
            : percentage >= 60
            ? 'Good job! 👍'
            : 'Keep practicing! 💪'}
        </div>
      </div>

      {/* Answer Summary */}
      <div className="glass rounded-2xl p-6">
        <h3 className="text-lg font-semibold text-white mb-4">Answer Summary</h3>
        <div className="flex gap-2">
          {answers.map((answer, i) => (
            <div
              key={i}
              className={`w-8 h-8 rounded-lg flex items-center justify-center ${
                answer.isCorrect ? 'bg-primary-500' : 'bg-accent-500'
              }`}
            >
              {answer.isCorrect ? (
                <CheckCircle className="w-4 h-4 text-white" />
              ) : (
                <XCircle className="w-4 h-4 text-white" />
              )}
            </div>
          ))}
        </div>
      </div>

      {/* Restart Button */}
      <button
        onClick={onRestart}
        className="btn-secondary w-full py-4 flex items-center justify-center gap-2"
      >
        <RotateCcw className="w-5 h-5" />
        Start New Quiz
      </button>
    </motion.div>
  );
}

export default QuizPage;
