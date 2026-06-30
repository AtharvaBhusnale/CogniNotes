import { Link } from "react-router-dom";
import { MessageSquare, Upload, Zap } from "lucide-react";
import { useEffect, useState } from "react";
import api from "../api/client";
import StatCard from "../components/StatCard.jsx";

export default function Dashboard() {
  const [analytics, setAnalytics] = useState(null);
  useEffect(() => {
    api.get("/analytics").then(({ data }) => setAnalytics(data.data));
  }, []);

  return (
    <section className="space-y-6">
      <div className="flex flex-col justify-between gap-4 md:flex-row md:items-end">
        <div>
          <h1 className="text-3xl font-bold">Study Command Center</h1>
          <p className="mt-1 text-black/60 dark:text-white/60">Upload material, generate AI learning assets, and study against your own sources.</p>
        </div>
        <Link className="btn-primary" to="/documents"><Upload size={16} /> Upload material</Link>
      </div>
      <div className="grid gap-4 md:grid-cols-4">
        <StatCard label="Documents" value={analytics?.documentsUploaded ?? "..."} />
        <StatCard label="Quizzes" value={analytics?.quizzesCreated ?? "..."} tone="coral" />
        <StatCard label="Minutes studied" value={analytics?.totalMinutesStudied ?? "..."} tone="gold" />
        <StatCard label="Study streak" value={`${analytics?.studyStreakDays ?? 0} days`} />
      </div>
      <div className="grid gap-4 lg:grid-cols-3">
        {[["Generate notes", "Turn PDFs and images into concise markdown notes.", "/notes", Zap], ["Quiz yourself", "Create MCQs with difficulty control.", "/quiz", MessageSquare], ["Chat with docs", "Ask contextual questions using RAG.", "/chat", MessageSquare]].map(([title, text, to, Icon]) => (
          <Link key={title} to={to} className="panel rounded-md p-5 transition hover:-translate-y-0.5 hover:shadow-lg">
            <Icon className="mb-4 text-mint" />
            <h2 className="text-lg font-bold">{title}</h2>
            <p className="mt-2 text-sm text-black/60 dark:text-white/60">{text}</p>
          </Link>
        ))}
      </div>
    </section>
  );
}
