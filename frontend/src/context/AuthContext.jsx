import React, { createContext, useState, useEffect, useContext } from 'react';
import { registerUser, loginUser } from '../api/auth';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('voxra_token') || null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (token) {
      // Mock parsing user details from token payload
      setUser({ email: 'arnoldjunior222@gmail.com', name: 'Arnold Junior', plan: 'pro' });
    }
  }, [token]);

  const login = async (email, password) => {
    setLoading(true);
    try {
      const data = await loginUser(email, password);
      localStorage.setItem('voxra_token', data.access_token);
      setToken(data.access_token);
      setUser({ email: data.email, name: data.name, plan: 'pro' });
    } catch (e) {
      throw e;
    } finally {
      setLoading(false);
    }
  };

  const register = async (name, email, password) => {
    setLoading(true);
    try {
      const data = await registerUser(name, email, password);
      localStorage.setItem('voxra_token', data.access_token);
      setToken(data.access_token);
      setUser({ email: data.email, name: data.name, plan: 'pro' });
    } catch (e) {
      throw e;
    } finally {
      setLoading(false);
    }
  };

  const logout = () => {
    localStorage.removeItem('voxra_token');
    setToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, token, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
