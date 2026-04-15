import { createContext, useContext, useState } from 'react';

import { jwtDecode } from 'jwt-decode';
 
const AuthContext = createContext();
 
export const AuthProvider = ({ children }) => {

  const [token, setToken] = useState(localStorage.getItem('token') || null);

  const [user,  setUser]  = useState(() => {

    const t = localStorage.getItem('token');

    try { return t ? jwtDecode(t) : null; } catch { return null; }

  });
 
  const login = (jwtToken) => {

    localStorage.setItem('token', jwtToken);

    const decoded = jwtDecode(jwtToken);

    setToken(jwtToken);

    setUser(decoded);

    return decoded;

  };
 
  const logout = () => {

    localStorage.clear();

    setToken(null);

    setUser(null);

  };
 
  return (
<AuthContext.Provider value={{ token, user, login, logout }}>

      {children}
</AuthContext.Provider>

  );

};
 
export const useAuth = () => useContext(AuthContext);
 