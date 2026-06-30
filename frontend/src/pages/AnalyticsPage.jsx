import { useEffect, useState } from "react";
import api from "../api/client";
import StatCard from "../components/StatCard.jsx";

export default function AnalyticsPage() {
  const [analytics, setAnalytics] = useState(null);
  useEffect(() => { api.get("/analytics").then(({ data }) => setAnalytics(data.data)); }, []);
  const bars = [
    ["Notes", 65],
    ["Quizzes", analytics?.averageScore || 30],
    ["Flashcards", 52],
    ["Chat", 76]
  ];
  return (
    <section className="space-y-5">
      <h1 className="text-2xl font-bold">Analytics Dashboard</h1>
      <div className="grid gap-4 md:grid-cols-4"><StatCard label="Documents" value={analytics?.documentsUploaded ?? 0} /><StatCard label="Quizzes" value={analytics?.quizzesCreated ?? 0} tone="coral" /><StatCard label="Minutes" value={analytics?.totalMinutesStudied ?? 0} tone="gold" /><StatCard label="Avg score" value={`${analytics?.averageScore ?? 0}%`} /></div>
      <div className="panel rounded-md p-5">
        <h2 className="mb-4 font-bold">Performance tracking</h2>
        <div className="space-y-4">{bars.map(([label, value]) => <div key={label}><div className="mb-1 flex justify-between text-sm"><span>{label}</span><span>{value}%</span></div><div className="h-3 rounded bg-black/10 dark:bg-white/10"><div className="h-3 rounded bg-mint" style={{ width: `${value}%` }} /></div></div>)}</div>
      </div>
    </section>
  );
}
