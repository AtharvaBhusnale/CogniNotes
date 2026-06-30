import { useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import { Brain } from "lucide-react";
import { useAuth } from "../state/AuthContext.jsx";

export default function AuthPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState("login");
  const [form, setForm] = useState({ fullName: "", email: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  if (user) return <Navigate to="/" replace />;

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError("");
    try {
      await login(mode === "login" ? { email: form.email, password: form.password } : form, mode);
      navigate("/");
    } catch (ex) {
      setError(ex.response?.data?.message || "Authentication failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="grid min-h-screen place-items-center bg-[#eef5f2] p-4">
      <form onSubmit={submit} className="panel w-full max-w-md rounded-md p-6">
        <div className="mb-6 flex items-center gap-3">
          <div className="grid h-11 w-11 place-items-center rounded-md bg-mint text-white"><Brain /></div>
          <div>
            <h1 className="text-xl font-bold">AI Study Assistant</h1>
            <p className="text-sm text-black/55">Sign in to your learning workspace</p>
          </div>
        </div>
        <div className="mb-5 grid grid-cols-2 rounded-md border border-black/10 p-1">
          {["login", "register"].map((item) => (
            <button key={item} type="button" onClick={() => setMode(item)} className={`rounded px-3 py-2 text-sm font-semibold capitalize ${mode === item ? "bg-mint text-white" : ""}`}>{item}</button>
          ))}
        </div>
        {mode === "register" && (
          <label className="mb-3 block text-sm">Full name<input className="input mt-1" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} /></label>
        )}
        <label className="mb-3 block text-sm">Email<input className="input mt-1" type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
        <label className="mb-4 block text-sm">Password<input className="input mt-1" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        {error && <p className="mb-3 rounded-md bg-coral/10 p-2 text-sm text-coral">{error}</p>}
        <button className="btn-primary w-full" disabled={loading}>{loading ? "Working..." : mode === "login" ? "Sign in" : "Create account"}</button>
      </form>
    </main>
  );
}
