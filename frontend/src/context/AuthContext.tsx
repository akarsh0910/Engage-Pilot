// frontend/src/context/AuthContext.tsx
"use client";

import React, { createContext, useContext, useState, useEffect } from 'react';

interface AuthContextType {
  isAuthenticated: boolean;
  isLoading: boolean;
  userId: string | null;
  workspaceId: string | null;
  login: (token: string, userId: string, workspaceId: string) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [userId, setUserId] = useState<string | null>(null);
  const [workspaceId, setWorkspaceId] = useState<string | null>(null);

  useEffect(() => {
    // Check local storage on initial load
    const token = localStorage.getItem('token');
    const storedUserId = localStorage.getItem('userId');
    const storedWorkspaceId = localStorage.getItem('workspaceId');

    if (token && storedUserId && storedWorkspaceId) {
      setIsAuthenticated(true);
      setUserId(storedUserId);
      setWorkspaceId(storedWorkspaceId);
    }
    setIsLoading(false);
  }, []);

  const login = (token: string, uid: string, wid: string) => {
    localStorage.setItem('token', token);
    localStorage.setItem('userId', uid);
    localStorage.setItem('workspaceId', wid);
    setIsAuthenticated(true);
    setUserId(uid);
    setWorkspaceId(wid);
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('workspaceId');
    setIsAuthenticated(false);
    setUserId(null);
    setWorkspaceId(null);
  };

  return (
    <AuthContext.Provider value={{ isAuthenticated, isLoading, userId, workspaceId, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}