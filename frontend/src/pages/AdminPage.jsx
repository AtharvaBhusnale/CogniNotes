import { useEffect, useState } from "react";
import api from "../api/client";
import StatCard from "../components/StatCard.jsx";

export default function AdminPage() {
  const [stats, setStats] = useState({});
  const [users, setUsers] = useState([]);
  useEffect(() => {
    api.get("/admin/stats").then(({ data }) => setStats(data.data));
    api.get("/admin/users").then(({ data }) => setUsers(data.data.content || []));
  }, []);

  return (
    <section className="space-y-5">
      <h1 className="text-2xl font-bold">Admin Dashboard</h1>
      <div className="grid gap-4 md:grid-cols-3"><StatCard label="Users" value={stats.users ?? 0} /><StatCard label="Documents" value={stats.documents ?? 0} tone="coral" /><StatCard label="Quizzes" value={stats.quizzes ?? 0} tone="gold" /></div>
      <div className="panel rounded-md p-5"><h2 className="mb-4 font-bold">User management</h2>{users.map((user) => <div className="flex justify-between border-t border-black/10 py-3 text-sm dark:border-white/10" key={user.id}><span>{user.name}</span><span className="text-black/50 dark:text-white/50">{user.email}</span></div>)}</div>
    </section>
  );
}
