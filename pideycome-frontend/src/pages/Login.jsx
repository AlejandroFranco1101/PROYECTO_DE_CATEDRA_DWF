
import { useState } from "react";
import api from "../services/api";
import { jwtDecode } from "jwt-decode";

export default function Login({ setUser }) {

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const normalizeRole = (role) => (role || "").replace(/^ROLE_/, "").toUpperCase();
  const getApiMessage = (err) => {
    const errors = err.response?.data?.errors;

    if (errors) {
      return Object.values(errors).join("\n");
    }

    return err.response?.data?.message || err.message || "Error en login";
  };

  const login = async () => {
    try {

      const res = await api.post("/auth/login", {
        username: username.trim(),
        password,
      });

      console.log("LOGIN RESPONSE:", res.data); // ✅ DEBUG

      const token = res.data.token;

      if (!token) {
        alert("No se recibió token");
        return;
      }

      console.log("✅ Token recibido:", token.substring(0, 20) + "...");

      // ✅ guardar token
      localStorage.setItem("token", token);
      console.log("✅ Token guardado en localStorage");

      // ✅ decodificar
      console.log("🔍 Decodificando token...");
      const decoded = jwtDecode(token);
      console.log("✅ Token decodificado:", decoded);

      const userData = {
        username: decoded.sub,
        rol: normalizeRole(decoded.rol || decoded.role || decoded.authorities?.[0])
      };
      console.log("✅ User data creado:", userData);

      // ✅ guardar usuario
      localStorage.setItem("user", JSON.stringify(userData));
      console.log("✅ User guardado en localStorage");
      
      setUser(userData, token);
      console.log("✅ setUser ejecutado");

    } catch (err) {
      console.error("LOGIN ERROR:", err);
      alert(getApiMessage(err));
    }
  };

  return (
    <div className="flex items-center justify-center min-h-screen bg-gray-100">
      <div className="bg-white p-8 rounded-3xl shadow-2xl w-96">
        <h2 className="text-xl font-bold mb-4 text-center">Login</h2>

        <input
          placeholder="Usuario"
          onChange={(e) => setUsername(e.target.value)}
          className="border p-2 w-full mb-3 rounded"
        />

        <input
          type="password"
          placeholder="Contraseña"
          onChange={(e) => setPassword(e.target.value)}
          className="border p-2 w-full mb-4 rounded"
        />

        <button
          onClick={login}
          className="w-full bg-orange-500 text-white py-2 rounded hover:bg-orange-600"
        >
          Entrar
        </button>
      </div>
    </div>
  );
}
