import { useState } from "react";
import { CheckCircle2, Circle, RotateCcw, Sparkles, XCircle } from "lucide-react";
import api from "../api/client";
import DocumentSelect from "../components/DocumentSelect.jsx";

export default function QuizPage() {
  const [documentId, setDocumentId] = useState("");
  const [quiz, setQuiz] = useState(null);
  const [difficulty, setDifficulty] = useState("MEDIUM");
  const [answers, setAnswers] = useState({});
  const [submitted, setSubmitted] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const generate = async () => {
    setLoading(true);
    setError("");
    setSubmitted(false);
    setAnswers({});
    try {
      const { data } = await api.post("/quizzes/generate", { documentId: Number(documentId), difficulty, questionCount: 5 });
      setQuiz(data.data);
    } catch (ex) {
      setError(ex.response?.data?.message || ex.message || "Could not generate quiz.");
    } finally {
      setLoading(false);
    }
  };

  const selectAnswer = (questionIndex, option) => {
    if (submitted) return;
    setAnswers((current) => ({ ...current, [questionIndex]: option }));
  };

  const score = quiz?.questions.reduce((total, question, index) => (
    answers[index] === question.correctAnswer ? total + 1 : total
  ), 0) || 0;

  const answeredCount = Object.keys(answers).length;
  const canSubmit = quiz && answeredCount === quiz.questions.length;

  return (
    <section className="space-y-5">
      <div className="flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold">Quiz Section</h1>
          <p className="mt-1 text-sm text-black/55 dark:text-white/55">Generate focused questions from your uploaded material.</p>
        </div>
        {quiz && (
          <div className="flex items-center gap-2 rounded-md border border-black/10 bg-white px-3 py-2 text-sm shadow-soft dark:border-white/10 dark:bg-white/5">
            <span className="text-black/55 dark:text-white/55">Progress</span>
            <span className="font-bold text-mint">{answeredCount}/{quiz.questions.length}</span>
          </div>
        )}
      </div>

      <div className="panel rounded-md p-4">
        <div className="grid gap-3 lg:grid-cols-[1fr_180px_180px]">
          <DocumentSelect value={documentId} onChange={setDocumentId} />
          <select className="input" value={difficulty} onChange={(e) => setDifficulty(e.target.value)}>
            <option>EASY</option>
            <option>MEDIUM</option>
            <option>HARD</option>
          </select>
          <button className="btn-primary" disabled={!documentId || loading} onClick={generate}>
            <Sparkles size={16} />
            {loading ? "Generating..." : "Generate quiz"}
          </button>
        </div>
      </div>

      {error && <p className="rounded-md bg-coral/10 p-3 text-sm text-coral">{error}</p>}

      {quiz && (
        <div className="space-y-4">
          <div className="panel flex flex-col gap-3 rounded-md p-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <p className="font-bold">{quiz.title}</p>
              <p className="mt-1 text-sm text-black/55 dark:text-white/55">{quiz.difficulty} - {quiz.questions.length} questions</p>
            </div>
            <div className="flex gap-2">
              <button
                className="btn-secondary"
                disabled={!quiz.questions.length}
                onClick={() => {
                  setAnswers({});
                  setSubmitted(false);
                }}
              >
                <RotateCcw size={16} />
                Reset
              </button>
              <button className="btn-primary" disabled={!canSubmit || submitted} onClick={() => setSubmitted(true)}>
                <CheckCircle2 size={16} />
                Submit
              </button>
            </div>
          </div>

          {submitted && (
            <div className="rounded-md border border-mint/25 bg-mint/10 p-4">
              <p className="text-sm font-semibold text-mint">Score</p>
              <p className="mt-1 text-3xl font-bold text-ink dark:text-white">{score}/{quiz.questions.length}</p>
            </div>
          )}

          {quiz.questions.map((question, index) => {
            const selected = answers[index];
            const isCorrect = selected === question.correctAnswer;

            return (
              <div className="panel rounded-md p-5" key={`${question.prompt}-${index}`}>
                <div className="flex gap-3">
                  <div className="grid h-8 w-8 shrink-0 place-items-center rounded-md bg-mint/10 text-sm font-bold text-mint">
                    {index + 1}
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="font-bold leading-6">{question.prompt}</p>
                    <div className="mt-4 grid gap-2 md:grid-cols-2">
                      {question.options.map((option) => {
                        const optionSelected = selected === option;
                        const optionCorrect = submitted && option === question.correctAnswer;
                        const optionWrong = submitted && optionSelected && !optionCorrect;
                        const Icon = optionCorrect ? CheckCircle2 : optionWrong ? XCircle : optionSelected ? CheckCircle2 : Circle;

                        return (
                          <button
                            className={[
                              "flex min-h-12 items-center gap-3 rounded-md border px-3 py-2 text-left text-sm font-semibold transition",
                              optionCorrect
                                ? "border-mint bg-mint/10 text-mint"
                                : optionWrong
                                  ? "border-coral bg-coral/10 text-coral"
                                  : optionSelected
                                    ? "border-gold bg-gold/10 text-ink dark:text-white"
                                    : "border-black/10 bg-white hover:bg-black/5 dark:border-white/10 dark:bg-white/5 dark:hover:bg-white/10"
                            ].join(" ")}
                            disabled={submitted}
                            key={option}
                            onClick={() => selectAnswer(index, option)}
                            type="button"
                          >
                            <Icon className="shrink-0" size={17} />
                            <span>{option}</span>
                          </button>
                        );
                      })}
                    </div>
                    {submitted && (
                      <div className={`mt-4 rounded-md p-3 text-sm ${isCorrect ? "bg-mint/10 text-mint" : "bg-coral/10 text-coral"}`}>
                        <p className="font-bold">{isCorrect ? "Correct" : `Correct answer: ${question.correctAnswer}`}</p>
                        {question.explanation && <p className="mt-1 text-ink/75 dark:text-white/75">{question.explanation}</p>}
                      </div>
                    )}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}
