import { NavLink, Outlet } from "react-router-dom";
import { BarChart3, Bot, Brain, FileText, LayoutDashboard, LogOut, Moon, Shield, Sparkles, Sun, Upload } from "lucide-react";
import { useEffect, useState } from "react";
import { useAuth } from "../state/AuthContext.jsx";

const links = [
  ["Dashboard", "/", LayoutDashboard],
  ["Documents", "/documents", Upload],
  ["Notes", "/notes", FileText],
  ["Quiz", "/quiz", Brain],
  ["Flashcards", "/flashcards", Sparkles],
  ["Chat", "/chat", Bot],
  ["Analytics", "/analytics", BarChart3]
];

export default function Layout() {
  const { user, logout, isAdmin } = useAuth();
  const [dark, setDark] = useState(false);

  useEffect(() => {
    document.documentElement.classList.toggle("dark", dark);
  }, [dark]);

  return (
    <div className="min-h-screen bg-[#f6f8f7] text-ink dark:bg-[#121719] dark:text-white">
      <aside className="fixed inset-y-0 left-0 hidden w-64 border-r border-black/10 bg-white px-4 py-5 dark:border-white/10 dark:bg-[#171d20] lg:block">
        <div className="mb-8 flex items-center gap-3">
          <div className="grid h-10 w-10 place-items-center rounded-md bg-mint text-white">
            <Brain size={20} />
          </div>
          <div>
            <p className="text-sm font-bold">AI Study</p>
            <p className="text-xs text-black/50 dark:text-white/50">Assistant SaaS</p>
          </div>
        </div>
        <nav className="space-y-1">
          {links.map(([label, to, Icon]) => (
            <NavLink key={to} to={to} end={to === "/"} className={({ isActive }) => `flex items-center gap-3 rounded-md px-3 py-2 text-sm ${isActive ? "bg-mint text-white" : "hover:bg-black/5 dark:hover:bg-white/10"}`}>
              <Icon size={17} /> {label}
            </NavLink>
          ))}
          {isAdmin && (
            <NavLink to="/admin" className={({ isActive }) => `flex items-center gap-3 rounded-md px-3 py-2 text-sm ${isActive ? "bg-mint text-white" : "hover:bg-black/5 dark:hover:bg-white/10"}`}>
              <Shield size={17} /> Admin
            </NavLink>
          )}
        </nav>
      </aside>
      <main className="lg:pl-64">
        <header className="sticky top-0 z-10 flex items-center justify-between border-b border-black/10 bg-white/90 px-4 py-3 backdrop-blur dark:border-white/10 dark:bg-[#171d20]/90">
          <div>
            <p className="text-sm font-semibold">{user?.fullName}</p>
            <p className="text-xs text-black/50 dark:text-white/50">{user?.email}</p>
          </div>
          <div className="flex gap-2">
            <button className="btn-secondary" onClick={() => setDark((value) => !value)}>{dark ? <Sun size={16} /> : <Moon size={16} />}</button>
            <button className="btn-secondary" onClick={logout}><LogOut size={16} /></button>
          </div>
        </header>
        <div className="mx-auto max-w-7xl p-4 pb-24 md:p-6 lg:pb-6">
          <Outlet />
        </div>
      </main>
      <nav className="fixed inset-x-0 bottom-0 z-20 grid grid-cols-5 border-t border-black/10 bg-white p-2 dark:border-white/10 dark:bg-[#171d20] lg:hidden">
        {links.slice(0, 5).map(([label, to, Icon]) => (
          <NavLink key={to} to={to} end={to === "/"} className={({ isActive }) => `grid place-items-center rounded-md px-2 py-2 text-[11px] ${isActive ? "bg-mint text-white" : "text-black/65 dark:text-white/65"}`}>
            <Icon size={17} />
            <span className="mt-1">{label.split(" ")[0]}</span>
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
