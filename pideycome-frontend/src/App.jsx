import { useState, useEffect } from "react";
import MainLayout from "./layout/MainLayout";
import Mesero from "./pages/Mesero";
import Cocina from "./pages/Cocina";
import Caja from "./pages/Caja";
import Login from "./pages/Login";
import Admin from "./pages/Admin";


function App() {
  const [user, setUser] = useState(null);
  const [authToken, setAuthToken] = useState(null);

  // ✅ cargar sesión guardada
  useEffect(() => {
    const userGuardado = localStorage.getItem("user");
    const tokenGuardado = localStorage.getItem("token");

    if (userGuardado && tokenGuardado) {
      setUser(JSON.parse(userGuardado));
      setAuthToken(tokenGuardado);
    }
  }, []);


  // ✅ guardar sesión
  const guardarUsuario = (u, token) => {
    if (token) {
      localStorage.setItem("token", token);
      setAuthToken(token);
    }
    localStorage.setItem("user", JSON.stringify(u));
    setUser(u);
  };

  // ✅ logout limpio
  const logout = () => {
    localStorage.removeItem("user");
    localStorage.removeItem("token");
    setAuthToken(null);
    setUser(null);
  };

  if (!user) return <Login setUser={guardarUsuario} />;

  const renderVista = () => {
    switch (user.rol) {
      case "MESERO":
        return <Mesero authToken={authToken} />;
      case "COCINA":
        return <Cocina authToken={authToken} />;
      case "CAJERA":
        return <Caja />;
      case "ADMIN":
        return <Admin authToken={authToken} />;
      default:
        return <Mesero />;
    }
  };

  return (
    <MainLayout user={user} logout={logout}>
      {renderVista()}
    </MainLayout>
  );
}

export default App;
