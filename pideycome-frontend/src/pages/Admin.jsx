import { useEffect, useMemo, useState } from "react";
import api from "../services/api";
import PageScreen from "../components/PageScreen";
import { jwtDecode } from "jwt-decode";

export default function Admin({ authToken }) {
  const [seccion, setSeccion] = useState("usuarios");

  const [productos, setProductos] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [facturas, setFacturas] = useState([]);
  const [data, setData] = useState({});

  const [nombre, setNombre] = useState("");
  const [precio, setPrecio] = useState("");
  const [stock, setStock] = useState("");
  const [categoria, setCategoria] = useState("");
  const [editando, setEditando] = useState(null);

  const [userForm, setUserForm] = useState({
    username: "",
    password: "",
    rol: "CAJERA",
  });

  const [vistaFacturas, setVistaFacturas] = useState("cobradas");
  const [fechaFacturas, setFechaFacturas] = useState("");
  const [modalDetalle, setModalDetalle] = useState(null);

  const getToken = () => authToken || localStorage.getItem("token");
  const getCurrentUser = () => {
    const token = getToken();

    if (token) {
      try {
        const decoded = jwtDecode(token);
        return {
          username: decoded.sub,
          rol: decoded.rol,
        };
      } catch {
        // Si el token no se puede leer, usamos el usuario guardado como respaldo.
      }
    }

    try {
      return JSON.parse(localStorage.getItem("user") || "{}");
    } catch {
      return {};
    }
  };

  const currentUsername = (getCurrentUser().username || "").toLowerCase();
  const isCurrentUser = (usuario) =>
    (usuario.username || "").toLowerCase() === currentUsername;

  const authConfig = () => ({
    headers: {
      Authorization: `Bearer ${getToken()}`,
    },
  });
  const getApiMessage = (err, fallback) => {
    const errors = err.response?.data?.errors;

    if (errors) {
      return Object.values(errors).join("\n");
    }

    return err.response?.data?.message || fallback;
  };

  const esMismaFecha = (fecha, filtro) => {
    if (!fecha || !filtro) return true;
    return new Date(fecha).toISOString().slice(0, 10) === filtro;
  };

  const esHoy = (fecha) => {
    if (!fecha) return false;
    return new Date(fecha).toDateString() === new Date().toDateString();
  };

  const ordenarFacturas = (lista) =>
    [...lista].sort((a, b) => {
      const fechaA = a.fecha ? new Date(a.fecha).getTime() : 0;
      const fechaB = b.fecha ? new Date(b.fecha).getTime() : 0;
      return fechaB - fechaA || (b.id || 0) - (a.id || 0);
    });

  const facturasCobradasDia = useMemo(
    () => facturas.filter((f) => f.estado === "COBRADA" && esHoy(f.fecha)),
    [facturas]
  );

  const facturasFiltradas = useMemo(
    () =>
      ordenarFacturas(
        facturas.filter((f) => {
          const estadoOk =
            vistaFacturas === "cobradas"
              ? f.estado === "COBRADA"
              : f.estado === "ANULADA";

          return estadoOk && esMismaFecha(f.fecha, fechaFacturas);
        })
      ),
    [facturas, vistaFacturas, fechaFacturas]
  );

  useEffect(() => {
    if (!getToken()) return;

    obtenerProductos();
    obtenerUsuarios();
    obtenerFacturas();
    obtenerReporte();
  }, [authToken]);

  const obtenerProductos = async () => {
    const res = await api.get("/products", authConfig());
    setProductos(res.data || []);
  };

  const obtenerUsuarios = async () => {
    const res = await api.get("/usuarios", authConfig());
    setUsuarios(res.data || []);
  };

  const obtenerFacturas = async () => {
    const res = await api.get("/facturas", authConfig());
    setFacturas(ordenarFacturas(res.data || []));
  };

  const obtenerReporte = async () => {
    const res = await api.get("/orders/reporte", authConfig());
    setData(res.data || {});
  };

  const limpiarProducto = () => {
    setNombre("");
    setPrecio("");
    setStock("");
    setCategoria("");
    setEditando(null);
  };

  const guardarProducto = async () => {
    const payload = {
      nombre,
      precio: parseFloat(precio),
      stock: parseInt(stock),
      categoria,
    };

    try {
      if (editando) {
        await api.put(`/products/${editando.id}`, payload, authConfig());
      } else {
        await api.post("/products", payload, authConfig());
      }

      limpiarProducto();
      await obtenerProductos();
    } catch (err) {
      alert(getApiMessage(err, "Error guardando producto"));
    }
  };

  const editarProducto = (producto) => {
    setEditando(producto);
    setNombre(producto.nombre);
    setPrecio(producto.precio);
    setStock(producto.stock);
    setCategoria(producto.categoria || "");
  };

  const eliminarProducto = async (id) => {
    if (!window.confirm("¿Eliminar producto?")) return;

    try {
      await api.delete(`/products/${id}`, authConfig());
      await obtenerProductos();
    } catch {
      alert("No se puede eliminar el producto porque puede estar en uso.");
    }
  };

  const crearUsuario = async () => {
    try {
      await api.post("/usuarios", userForm, authConfig());
      setUserForm({ username: "", password: "", rol: "CAJERA" });
      await obtenerUsuarios();
    } catch (err) {
      alert(getApiMessage(err, "Error creando usuario"));
    }
  };

  const eliminarUsuario = async (id) => {
    if (!window.confirm("¿Eliminar usuario?")) return;

    try {
      await api.delete(`/usuarios/${id}`, authConfig());
      await obtenerUsuarios();
    } catch (err) {
      const message =
        err.response?.data?.message ||
        Object.values(err.response?.data?.errors || {}).join("\n") ||
        "No se puede eliminar el usuario.";
      alert(message);
    }
  };

  const cards = [
    {
      id: "usuarios",
      titulo: "Usuarios",
      valor: usuarios.length,
      detalle: "Crear y administrar accesos",
    },
    {
      id: "productos",
      titulo: "Productos",
      valor: productos.length,
      detalle: "Menú, precios y existencias",
    },
    {
      id: "facturas",
      titulo: "Facturas",
      valor: facturasFiltradas.length,
      detalle: "Cobradas y anuladas",
    },
  ];

  return (
    <PageScreen
      title="Panel Administrador"
      subtitle="Gestiona usuarios, productos, facturas y reportes"
    >
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="bg-white p-6 rounded-xl shadow text-center">
          <h2 className="text-gray-500">Órdenes del día</h2>
          <p className="text-2xl font-bold text-green-600">
            {data.totalOrdenesDia || 0}
          </p>
        </div>

        <div className="bg-white p-6 rounded-xl shadow text-center">
          <h2 className="text-gray-500">Vendido del día</h2>
          <p className="text-2xl font-bold text-blue-600">
            ${(data.totalVendidoDia || 0).toFixed(2)}
          </p>
        </div>

        <div className="bg-white p-6 rounded-xl shadow text-center">
          <h2 className="text-gray-500">Facturas cobradas del día</h2>
          <p className="text-2xl font-bold text-orange-600">
            {facturasCobradasDia.length}
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        {cards.map((card) => (
          <button
            key={card.id}
            onClick={() => setSeccion(card.id)}
            className={`bg-white p-6 rounded-xl shadow text-left border transition ${
              seccion === card.id ? "border-orange-500" : "border-transparent"
            }`}
          >
            <div className="flex items-start justify-between gap-4">
              <div>
                <h2 className="text-lg font-bold">{card.titulo}</h2>
                <p className="text-sm text-gray-500 mt-1">{card.detalle}</p>
              </div>
              <span className="text-2xl font-bold text-orange-600">
                {card.valor}
              </span>
            </div>
          </button>
        ))}
      </div>

      {seccion === "usuarios" && (
        <div className="bg-white p-6 rounded-xl shadow">
          <h2 className="font-bold mb-4">Usuarios</h2>

          <div className="flex flex-wrap gap-2 mb-4">
            <input
              placeholder="Usuario"
              value={userForm.username}
              onChange={(e) =>
                setUserForm({ ...userForm, username: e.target.value })
              }
              className="border p-2 rounded"
            />

            <input
              type="password"
              placeholder="Contraseña"
              value={userForm.password}
              onChange={(e) =>
                setUserForm({ ...userForm, password: e.target.value })
              }
              className="border p-2 rounded"
            />

            <select
              value={userForm.rol}
              onChange={(e) =>
                setUserForm({ ...userForm, rol: e.target.value })
              }
              className="border p-2 rounded"
            >
              <option value="ADMIN">ADMIN</option>
              <option value="CAJERA">CAJERA</option>
              <option value="MESERO">MESERO</option>
              <option value="COCINA">COCINA</option>
            </select>

            <button
              onClick={crearUsuario}
              className="bg-green-500 text-white px-4 py-2 rounded"
            >
              Crear
            </button>
          </div>

          {usuarios.map((usuario) => (
            <div
              key={usuario.id}
              className="flex justify-between items-center border-b py-2"
            >
              <span>{usuario.username}</span>
              <div className="flex items-center gap-3">
                <span className="text-sm text-gray-500">{usuario.rol}</span>
                {!isCurrentUser(usuario) && (
                  <button
                    onClick={() => eliminarUsuario(usuario.id)}
                    className="bg-red-500 text-white px-3 py-1 rounded text-sm"
                  >
                    Eliminar
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {seccion === "productos" && (
        <>
          <div className="bg-white p-4 rounded-xl shadow mb-6">
            <h2 className="font-bold mb-2">
              {editando ? "Editar producto" : "Nuevo producto"}
            </h2>

            <div className="flex flex-wrap gap-2">
              <input
                placeholder="Nombre"
                value={nombre}
                onChange={(e) => setNombre(e.target.value)}
                className="border p-2 rounded"
              />

              <input
                placeholder="Precio"
                type="number"
                value={precio}
                onChange={(e) => setPrecio(e.target.value)}
                className="border p-2 rounded"
              />

              <input
                placeholder="Stock"
                type="number"
                value={stock}
                onChange={(e) => setStock(e.target.value)}
                className="border p-2 rounded"
              />

              <select
                value={categoria}
                onChange={(e) => setCategoria(e.target.value)}
                className="border p-2 rounded"
              >
                <option value="">Categoría</option>
                <option value="COMIDA">Comida</option>
                <option value="BEBIDA">Bebida</option>
                <option value="POSTRE">Postre</option>
              </select>

              <button
                onClick={guardarProducto}
                className="bg-orange-500 text-white px-4 py-2 rounded"
              >
                {editando ? "Actualizar" : "Crear"}
              </button>

              {editando && (
                <button
                  onClick={limpiarProducto}
                  className="bg-gray-400 text-white px-4 py-2 rounded"
                >
                  Cancelar
                </button>
              )}
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {productos.map((producto) => (
              <div key={producto.id} className="bg-white p-4 shadow rounded-xl">
                <h3 className="font-bold">{producto.nombre}</h3>
                <p>${producto.precio}</p>
                <p className="text-sm text-gray-500">Stock: {producto.stock}</p>
                <p className="text-xs text-gray-400">{producto.categoria}</p>

                <div className="flex gap-2 mt-3">
                  <button
                    onClick={() => editarProducto(producto)}
                    className="bg-blue-500 text-white px-3 py-1 rounded"
                  >
                    Editar
                  </button>

                  <button
                    onClick={() => eliminarProducto(producto.id)}
                    className="bg-red-500 text-white px-3 py-1 rounded"
                  >
                    Eliminar
                  </button>
                </div>
              </div>
            ))}
          </div>
        </>
      )}

      {seccion === "facturas" && (
        <div className="bg-white p-6 rounded-xl shadow">
          <div className="flex flex-wrap items-center justify-between gap-3 mb-6">
            <div className="flex gap-3">
              <button
                onClick={() => setVistaFacturas("cobradas")}
                className={`px-5 py-2 rounded-xl font-semibold transition ${
                  vistaFacturas === "cobradas"
                    ? "bg-green-600 text-white"
                    : "bg-gray-100"
                }`}
              >
                Cobradas
              </button>

              <button
                onClick={() => setVistaFacturas("anuladas")}
                className={`px-5 py-2 rounded-xl font-semibold transition ${
                  vistaFacturas === "anuladas"
                    ? "bg-red-600 text-white"
                    : "bg-gray-100"
                }`}
              >
                Anuladas
              </button>
            </div>

            <input
              type="date"
              value={fechaFacturas}
              onChange={(e) => setFechaFacturas(e.target.value)}
              className="border p-2 rounded-xl"
            />
          </div>

          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
            {facturasFiltradas.length === 0 && (
              <p className="text-gray-500">No hay facturas en esta vista.</p>
            )}

            {facturasFiltradas.map((factura) => (
              <div
                key={factura.id}
                className="bg-white rounded-2xl shadow p-5 border"
              >
                <div className="flex justify-between items-center mb-4">
                  <h2 className="font-bold text-xl">Factura #{factura.id}</h2>
                  <span
                    className={`text-xs px-3 py-1 rounded-full text-white ${
                      factura.estado === "COBRADA"
                        ? "bg-green-500"
                        : "bg-red-500"
                    }`}
                  >
                    {factura.estado}
                  </span>
                </div>

                <p className="mb-1">
                  <strong>Cliente:</strong> {factura.cliente}
                </p>
                <p className="text-sm text-gray-500">
                  {factura.fecha
                    ? new Date(factura.fecha).toLocaleString()
                    : "Sin fecha"}
                </p>

                <div className="flex justify-between mt-5 text-lg font-bold">
                  <span>Total</span>
                  <span>${factura.total?.toFixed(2)}</span>
                </div>

                <button
                  onClick={() => setModalDetalle(factura)}
                  className="bg-orange-500 hover:bg-orange-600 text-white w-full py-3 rounded-xl mt-5 font-semibold"
                >
                  Ver detalle
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {modalDetalle && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-2xl p-6 w-[500px] max-h-[80vh] overflow-y-auto shadow-2xl">
            <h2 className="text-2xl font-bold mb-5">
              Factura #{modalDetalle.id}
            </h2>

            <div className="space-y-2 mb-5">
              <p>
                <strong>Cliente:</strong> {modalDetalle.cliente}
              </p>
              <p>
                <strong>Mesero:</strong> {modalDetalle.mesero || "Sistema"}
              </p>
              <p>
                <strong>Fecha:</strong>{" "}
                {modalDetalle.fecha
                  ? new Date(modalDetalle.fecha).toLocaleString()
                  : "Sin fecha"}
              </p>
              <p>
                <strong>Estado:</strong> {modalDetalle.estado}
              </p>
            </div>

            {modalDetalle.items?.map((item, idx) => (
              <div key={idx} className="flex justify-between mb-2">
                <span>
                  {item.producto} x{item.cantidad}
                </span>
                <span>${(item.precio * item.cantidad).toFixed(2)}</span>
              </div>
            ))}

            <hr className="my-4" />

            <div className="flex justify-between text-2xl font-bold">
              <span>Total</span>
              <span>${modalDetalle.total?.toFixed(2)}</span>
            </div>

            <button
              onClick={() => setModalDetalle(null)}
              className="bg-gray-500 hover:bg-gray-600 text-white w-full py-3 rounded-xl mt-6"
            >
              Cerrar
            </button>
          </div>
        </div>
      )}
    </PageScreen>
  );
}
