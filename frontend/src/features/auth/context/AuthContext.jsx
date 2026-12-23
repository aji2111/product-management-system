import { createContext, useContext, useState } from "react";
import axiosClient from "../../../api/axiosClient";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem("user");
    return saved ? JSON.parse(saved) : null;
  });

  const saveSession = (authData) => {
    localStorage.setItem("token", authData.token);
    const userInfo = {
      username: authData.username,
      email: authData.email,
      role: authData.role,
    };
    localStorage.setItem("user", JSON.stringify(userInfo));
    setUser(userInfo);
  };

  const login = async (credentials) => {
    const { data } = await axiosClient.post("/auth/login", credentials);
    saveSession(data.data);
    return data.data;
  };

  const register = async (payload) => {
    const { data } = await axiosClient.post("/auth/register", payload);
    saveSession(data.data);
    return data.data;
  };

  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setUser(null);
  };

  const isAdmin = user?.role === "ADMIN";

  return (
    <AuthContext.Provider value={{ user, isAdmin, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
