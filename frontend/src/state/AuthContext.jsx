import { createContext, useContext, useMemo, useState } from "react";
import api from "../api/client";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem("study_user");
      return saved ? JSON.parse(saved) : null;
    } catch {
      localStorage.removeItem("study_user");
      localStorage.removeItem("study_token");
      return null;
    }
  });

  const login = async (payload, mode = "login") => {
    const { data } = await api.post(`/auth/${mode}`, payload);
    localStorage.setItem("study_token", data.data.token);
    localStorage.setItem("study_user", JSON.stringify(data.data));
    setUser(data.data);
    return data.data;
  };

  const logout = () => {
    localStorage.removeItem("study_token");
    localStorage.removeItem("study_user");
    setUser(null);
  };

  const value = useMemo(() => ({ user, login, logout, isAdmin: user?.roles?.includes("ROLE_ADMIN") }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
