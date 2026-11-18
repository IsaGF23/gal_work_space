import { useCallback, useEffect, useState } from "react";
import "./App.css";
import { login, usuarioActivo } from "./api/auth.api";
import { crearEmpleado, empleados } from "./api/empleados.api";
import { borrarEvento, crearEvento, eventos } from "./api/eventos.api";
import { borrarGrupo, crearGrupo, grupos } from "./api/grupos.api";
import {
  borrarMensaje,
  crearMensaje,
  leerMensaje,
  mensajes as obtenerMensajes,
} from "./api/mensajes.api";
import {
  borrarTarea,
  completarTarea,
  crearTarea,
  tareas as obtenerTareas,
} from "./api/tareas.api";
import type {
  Empleado,
  Evento,
  Grupo,
  Mensaje,
  Tarea,
  UsuarioSesion,
} from "./types";
import { BarraNavegacion } from "./components/BarraNavegacion";
import { TarjetaContenido } from "./components/TarjetaContenido";
import { ContenidoLista } from "./components/ContenidoLista";
import { FormularioContenido } from "./components/FormularioContenido";
import { FormularioGrupo } from "./components/FormularioGrupo";
import { FormularioEmpleado } from "./components/FormularioEmpleado";
import { DetalleModal } from "./components/DetalleModal";
import { HomeGestion } from "./components/HomeGestion";
import { PaginaEmpleados } from "./components/PaginaEmpleados";
import { PaginaGrupos } from "./components/PaginaGrupos";

type Vista =
  | "inicio"
  | "gestion"
  | "empleados"
  | "grupos"
  | "mensajes"
  | "tareas"
  | "eventos";
type Formulario = "mensajes" | "tareas" | "eventos" | "grupo" | "empleado";
type Detalle =
  | { tipo: "empleado"; dato: Empleado }
  | { tipo: "grupo"; dato: Grupo }
  | { tipo: "mensaje"; dato: Mensaje }
  | { tipo: "tarea"; dato: Tarea }
  | { tipo: "evento"; dato: Evento };

function Login({
  entrar,
}: {
  entrar: (email: string, password: string) => Promise<void>;
}) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  return (
    <main className="login">
      <form
        className="login-card"
        onSubmit={async (e) => {
          e.preventDefault();
          try {
            await entrar(email, password);
          } catch (err) {
            setError(
              err instanceof Error ? err.message : "Credenciales inválidas",
            );
          }
        }}
      >
        <div className="logo-grande">GWS</div>
        <h1>Gal Work Space</h1>
        {error && <div className="alert alert-danger">{error}</div>}
        <input
          className="form-control"
          type="email"
          required
          placeholder="Email de acceso"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
        />
        <input
          className="form-control"
          type="password"
          required
          placeholder="Contraseña"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />
        <button className="btn btn-success btn-lg">Entrar</button>
      </form>
    </main>
  );
}

function App() {
  const [usuario, setUsuario] = useState<UsuarioSesion | null>(() => {
    const raw = localStorage.getItem("gws_usuario");
    return raw && localStorage.getItem("gws_token")
      ? (JSON.parse(raw) as UsuarioSesion)
      : null;
  });
  const [comprobandoSesion, setComprobandoSesion] = useState(() =>
    Boolean(localStorage.getItem("gws_token")),
  );
  const [vista, setVista] = useState<Vista>("inicio");
  const [mensajes, setMensajes] = useState<Mensaje[]>([]);
  const [tareas, setTareas] = useState<Tarea[]>([]);
  const [eventosLista, setEventosLista] = useState<Evento[]>([]);
  const [empleadosLista, setEmpleadosLista] = useState<Empleado[]>([]);
  const [gruposLista, setGruposLista] = useState<Grupo[]>([]);
  const [formulario, setFormulario] = useState<Formulario | null>(null);
  const [detalle, setDetalle] = useState<Detalle | null>(null);
  const [error, setError] = useState("");
  useEffect(() => {
    const token = localStorage.getItem("gws_token");
    if (!token) return;
    const id = window.setTimeout(() => {
      void usuarioActivo()
        .then((activo) =>
          setUsuario((sesion) => (sesion ? { ...sesion, ...activo } : null)),
        )
        .catch(() => {
          localStorage.removeItem("gws_token");
          localStorage.removeItem("gws_usuario");
          setUsuario(null);
        })
        .finally(() => setComprobandoSesion(false));
    }, 0);
    return () => window.clearTimeout(id);
  }, []);
  useEffect(() => {
    const cerrar = () => {
      setUsuario(null);
      setComprobandoSesion(false);
    };
    window.addEventListener("gws:sesion-expirada", cerrar);
    return () => window.removeEventListener("gws:sesion-expirada", cerrar);
  }, []);
  const cargar = useCallback(async () => {
    try {
      const [listaMensajes, listaTareas, listaEventos] = await Promise.all([
        obtenerMensajes(),
        obtenerTareas(),
        eventos(),
      ]);
      setMensajes(listaMensajes);
      setTareas(listaTareas);
      setEventosLista(listaEventos);
      if (usuario?.rol === "admin") {
        setEmpleadosLista(await empleados());
        setGruposLista(await grupos());
      }
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "No se han podido cargar los datos.",
      );
    }
  }, [usuario]);
  useEffect(() => {
    if (!usuario) return;
    const id = window.setTimeout(() => void cargar(), 0);
    return () => window.clearTimeout(id);
  }, [usuario, cargar]);
  const entrar = async (email: string, password: string) => {
    const sesion = await login(email, password);
    localStorage.setItem("gws_token", sesion.token);
    localStorage.setItem("gws_usuario", JSON.stringify(sesion));
    setUsuario(sesion);
    setComprobandoSesion(false);
  };
  const salir = () => {
    localStorage.removeItem("gws_token");
    localStorage.removeItem("gws_usuario");
    setUsuario(null);
    setVista("inicio");
  };
  if (comprobandoSesion)
    return (
      <main className="login">
        <p>Comprobando sesión...</p>
      </main>
    );
  if (!usuario) return <Login entrar={entrar} />;
  const datos =
    vista === "mensajes"
      ? mensajes
      : vista === "tareas"
        ? tareas
        : eventosLista;
  const borrar = async (id: number) => {
    try {
      if (vista === "mensajes") await borrarMensaje(id);
      if (vista === "tareas") await borrarTarea(id);
      if (vista === "eventos") await borrarEvento(id);
      await cargar();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se ha podido borrar.");
    }
  };
  const accion = async (id: number) => {
    try {
      if (vista === "mensajes") await leerMensaje(id);
      else await completarTarea(id);
      await cargar();
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "No se ha podido actualizar.",
      );
    }
  };
  const departamento = gruposLista.find((grupo) =>
    grupo.empleados.includes(usuario.empleadoId),
  )?.nombre;
  const guardar = async (datosFormulario: object) => {
    if (formulario === "mensajes") await crearMensaje(datosFormulario);
    if (formulario === "tareas") await crearTarea(datosFormulario);
    if (formulario === "eventos") await crearEvento(datosFormulario);
    if (formulario === "grupo") await crearGrupo(datosFormulario);
    if (formulario === "empleado") await crearEmpleado(datosFormulario);
    setFormulario(null);
    await cargar();
  };
  return (
    <div className="app-shell">
      <BarraNavegacion
        usuario={usuario}
        departamento={departamento}
        vista={vista}
        cambiarVista={(v) => {
          setFormulario(null);
          setVista(v as Vista);
        }}
        cerrarSesion={salir}
      />
      <main className="main">
        <div className="alert-area">
          {error && (
            <div className="alert alert-danger d-flex justify-content-between">
              {error}
              <button className="btn-close" onClick={() => setError("")} />
            </div>
          )}
        </div>
        {!formulario && vista === "inicio" && (
          <section className="inicio">
            <TarjetaContenido
              titulo="MENSAJES"
              icono="bi-envelope-fill"
              color="lila"
              onClick={() => setVista("mensajes")}
            />
            <TarjetaContenido
              titulo="EVENTOS"
              icono="bi-calendar-event-fill"
              color="lila"
              onClick={() => setVista("eventos")}
            />
            <TarjetaContenido
              titulo="TAREAS"
              icono="bi-check2-square"
              color="lila"
              onClick={() => setVista("tareas")}
            />
            <TarjetaContenido
              titulo="FICHAJE"
              icono="bi-clock-fill"
              color="gris"
              onClick={() =>
                setError("El fichaje está fuera del alcance de la versión v1.")
              }
            />
          </section>
        )}
        {!formulario && vista === "gestion" && usuario.rol === "admin" && (
          <HomeGestion cambiarVista={(s) => setVista(s)} avisar={setError} />
        )}
        {!formulario && vista === "empleados" && usuario.rol === "admin" && (
          <PaginaEmpleados
            empleados={empleadosLista}
            nuevo={() => setFormulario("empleado")}
            verDetalle={(dato) => setDetalle({ tipo: "empleado", dato })}
            avisar={setError}
          />
        )}
        {!formulario && vista === "grupos" && usuario.rol === "admin" && (
          <PaginaGrupos
            grupos={gruposLista}
            nuevo={() => setFormulario("grupo")}
            verDetalle={(dato) => setDetalle({ tipo: "grupo", dato })}
            borrar={async (id) => {
              await borrarGrupo(id);
              await cargar();
            }}
            avisar={setError}
          />
        )}
        {!formulario &&
          (vista === "mensajes" ||
            vista === "tareas" ||
            vista === "eventos") && (
            <ContenidoLista
              tipo={vista}
              usuario={usuario}
              datos={datos}
              onNuevo={() => setFormulario(vista)}
              borrar={borrar}
              accion={accion}
              verDetalle={(dato) =>
                setDetalle({
                  tipo:
                    vista === "mensajes"
                      ? "mensaje"
                      : vista === "tareas"
                        ? "tarea"
                        : "evento",
                  dato,
                } as Detalle)
              }
            />
          )}
        {formulario === "mensajes" ||
        formulario === "tareas" ||
        formulario === "eventos" ? (
          <FormularioContenido
            tipo={formulario}
            grupos={gruposLista}
            empleados={empleadosLista}
            guardar={guardar}
            cerrar={() => setFormulario(null)}
          />
        ) : null}
        {formulario === "grupo" && (
          <FormularioGrupo
            empleados={empleadosLista}
            guardar={guardar}
            cerrar={() => setFormulario(null)}
          />
        )}
        {formulario === "empleado" && (
          <FormularioEmpleado
            grupos={gruposLista}
            guardar={guardar}
            cerrar={() => setFormulario(null)}
          />
        )}
      </main>
      <footer>Copyright © Gal Work Space</footer>
      {detalle && (
        <DetalleModal
          detalle={detalle}
          grupos={gruposLista}
          empleados={empleadosLista}
          cerrar={() => setDetalle(null)}
        />
      )}
    </div>
  );
}
export default App;
