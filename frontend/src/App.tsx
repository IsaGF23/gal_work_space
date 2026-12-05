import { useCallback, useEffect, useState } from "react";
import "./App.css";
import { login, usuarioActivo } from "./api/auth.api";
import {
  actualizarEmpleado,
  crearEmpleado,
  empleados,
} from "./api/empleados.api";
import { borrarEvento, eventos } from "./api/eventos.api";
import {
  actualizarGrupo,
  borrarGrupo,
  crearGrupo,
  grupos,
} from "./api/grupos.api";
import {
  borrarMensaje,
  leerMensaje,
  mensajes as obtenerMensajes,
} from "./api/mensajes.api";
import {
  borrarTarea,
  completarTarea,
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
import { FormularioGrupo } from "./components/FormularioGrupo";
import { FormularioEmpleado } from "./components/FormularioEmpleado";
import { ListaMensajes } from "./components/ListaMensajes";
import { ListaTareas } from "./components/ListaTareas";
import { ListaEventos } from "./components/ListaEventos";
import { FormularioMensaje } from "./components/FormularioMensaje";
import { FormularioTarea } from "./components/FormularioTarea";
import { FormularioEvento } from "./components/FormularioEvento";
import { DetalleEmpleado } from "./components/DetalleEmpleado";
import { DetalleGrupo } from "./components/DetalleGrupo";
import { DetalleMensaje } from "./components/DetalleMensaje";
import { DetalleTarea } from "./components/DetalleTarea";
import { DetalleEvento } from "./components/DetalleEvento";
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


// Función para crear el formulario de login y hacer el acceso.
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


// Función que formatea la fecha para la cookie.
function formatearFechaVisita(fecha: Date): string {
  const dosDigitos = (valor: number) => String(valor).padStart(2, "0");
  return `${dosDigitos(fecha.getDate())}/${dosDigitos(fecha.getMonth() + 1)}/${fecha.getFullYear()} a las ${dosDigitos(fecha.getHours())}:${dosDigitos(fecha.getMinutes())}`;
}


// Función que gestiona la cookie de bienvenida y última visita.
function registrarVisita(usuarioId: number): string {
  const nombreCookie = `gws_ultima_visita_${usuarioId}`;
  const cookie = document.cookie
    .split("; ")
    .find((parte) => parte.startsWith(`${nombreCookie}=`));
  const valor = cookie?.substring(`${nombreCookie}=`.length);
  let fechaAnterior: Date | null = null;
  if (valor) {
    try {
      fechaAnterior = new Date(decodeURIComponent(valor));
    } catch {
      fechaAnterior = null;
    }
  }
  const aviso =
    fechaAnterior && !Number.isNaN(fechaAnterior.getTime())
      ? `Tu última visita fue el ${formatearFechaVisita(fechaAnterior)}`
      : "¡Bienvenido a Gal Work Space!";

  document.cookie = `${nombreCookie}=${encodeURIComponent(new Date().toISOString())}; max-age=${30 * 24 * 60 * 60}; path=/; SameSite=Lax`;
  return aviso;
}


// Componente principal de la App.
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
  const [empleadoEdicion, setEmpleadoEdicion] = useState<Empleado | null>(null);
  const [grupoEdicion, setGrupoEdicion] = useState<Grupo | null>(null);
  const [mensajeEdicion, setMensajeEdicion] = useState<Mensaje | null>(null);
  const [tareaEdicion, setTareaEdicion] = useState<Tarea | null>(null);
  const [eventoEdicion, setEventoEdicion] = useState<Evento | null>(null);
  const [detalle, setDetalle] = useState<Detalle | null>(null);
  const [error, setError] = useState("");
  const [exito, setExito] = useState("");
  const [esAvisoVisita, setEsAvisoVisita] = useState(false);
  useEffect(() => {
    if (!error) return;
    const id = window.setTimeout(() => setError(""), 5000);
    return () => window.clearTimeout(id);
  }, [error]);
  useEffect(() => {
    if (!exito) return;
    const id = window.setTimeout(() => setExito(""), 5000);
    return () => window.clearTimeout(id);
  }, [exito]);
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
        const listaGrupos = await grupos();
        setGruposLista(listaGrupos);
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
    setExito(registrarVisita(sesion.usuarioId));
    setEsAvisoVisita(true);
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
  const borrarMensajePropio = async (id: number) => {
    try {
      await borrarMensaje(id);
      setMensajes((actuales) =>
        actuales.filter((mensaje) => String(mensaje.id) !== String(id)),
      );
      setEsAvisoVisita(false);
      setExito("Mensaje borrado correctamente");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se ha podido borrar.");
    }
  };
  const borrarTareaPropia = async (id: number) => {
    try {
      await borrarTarea(id);
      setTareas((actuales) =>
        actuales.filter((tarea) => String(tarea.id) !== String(id)),
      );
      setEsAvisoVisita(false);
      setExito("Tarea borrada correctamente");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se ha podido borrar.");
    }
  };
  const borrarEventoPropio = async (id: number) => {
    try {
      await borrarEvento(id);
      setEventosLista((actuales) =>
        actuales.filter((evento) => String(evento.id) !== String(id)),
      );
      setEsAvisoVisita(false);
      setExito("Evento borrado correctamente");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se ha podido borrar.");
    }
  };
  const borrarGrupoGestion = async (id: number) => {
    try {
      await borrarGrupo(id);
      setGruposLista((actuales) =>
        actuales.filter((grupo) => String(grupo.id) !== String(id)),
      );
      setEsAvisoVisita(false);
      setExito("Grupo borrado correctamente");
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "No se ha podido borrar el grupo.",
      );
    }
  };
  const marcarMensajeLeido = async (id: number) => {
    try {
      const leido = await leerMensaje(id);
      setMensajes((actuales) =>
        actuales.map((mensaje) =>
          mensaje.id === id ? { ...mensaje, leido } : mensaje,
        ),
      );
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "No se ha podido actualizar.",
      );
    }
  };
  const completarTareaPendiente = async (id: number) => {
    try {
      const tareaActualizada = await completarTarea(id);
      setTareas((actuales) =>
        actuales.map((tarea) => (tarea.id === id ? tareaActualizada : tarea)),
      );
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "No se ha podido actualizar.",
      );
    }
  };
  const departamento = gruposLista.find((grupo) =>
    grupo.empleados.includes(usuario.empleadoId),
  )?.nombre;
  const onGuardado = async (mensaje?: string) => {
    setFormulario(null);
    setEmpleadoEdicion(null);
    setGrupoEdicion(null);
    setMensajeEdicion(null);
    setTareaEdicion(null);
    setEventoEdicion(null);
    if (mensaje) {
      setEsAvisoVisita(false);
      setExito(mensaje);
    }
    await cargar();
  };
  const guardarGestion = async (datosFormulario: object) => {
    if (formulario === "grupo") {
      if (grupoEdicion) await actualizarGrupo(grupoEdicion.id, datosFormulario);
      else await crearGrupo(datosFormulario);
      setEsAvisoVisita(false);
      setExito(
        grupoEdicion
          ? "Grupo actualizado correctamente"
          : "Grupo creado correctamente",
      );
    }
    if (formulario === "empleado") {
      if (empleadoEdicion)
        await actualizarEmpleado(empleadoEdicion.id, datosFormulario);
      else await crearEmpleado(datosFormulario);
      setEsAvisoVisita(false);
      setExito(
        empleadoEdicion
          ? "Empleado actualizado correctamente"
          : "Empleado creado correctamente",
      );
    }
    await onGuardado();
  };
  const cerrarFormulario = () => {
    setFormulario(null);
    setEmpleadoEdicion(null);
    setGrupoEdicion(null);
    setMensajeEdicion(null);
    setTareaEdicion(null);
    setEventoEdicion(null);
  };
  const nuevoEmpleado = () => {
    setEmpleadoEdicion(null);
    setFormulario("empleado");
  };
  const nuevoGrupo = () => {
    setGrupoEdicion(null);
    setFormulario("grupo");
  };
  return (
    <div className="app-shell">
      <BarraNavegacion
        usuario={usuario}
        departamento={departamento}
        vista={vista}
        cambiarVista={(v) => {
          setFormulario(null);
          setEmpleadoEdicion(null);
          setGrupoEdicion(null);
          setMensajeEdicion(null);
          setTareaEdicion(null);
          setEventoEdicion(null);
          setVista(v as Vista);
        }}
        cerrarSesion={salir}
      />
      <main className="main">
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
                setError(
                  "El fichaje se desarrollerá en la futura versión de GWS.",
                )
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
            nuevo={nuevoEmpleado}
            editar={(empleado) => {
              setEmpleadoEdicion(empleado);
              setFormulario("empleado");
            }}
            verDetalle={(dato) => setDetalle({ tipo: "empleado", dato })}
          />
        )}
        {!formulario && vista === "grupos" && usuario.rol === "admin" && (
          <PaginaGrupos
            grupos={gruposLista}
            nuevo={nuevoGrupo}
            editar={(grupo) => {
              setGrupoEdicion(grupo);
              setFormulario("grupo");
            }}
            verDetalle={(dato) => setDetalle({ tipo: "grupo", dato })}
            borrar={borrarGrupoGestion}
          />
        )}
        {!formulario && vista === "mensajes" && (
          <ListaMensajes
            mensajes={mensajes}
            usuarioId={usuario.usuarioId}
            nuevo={() => {
              setMensajeEdicion(null);
              setFormulario("mensajes");
            }}
            editar={(mensaje) => {
              setMensajeEdicion(mensaje);
              setFormulario("mensajes");
            }}
            avisar={setError}
            verDetalle={(dato) => setDetalle({ tipo: "mensaje", dato })}
            leer={marcarMensajeLeido}
            borrar={borrarMensajePropio}
          />
        )}
        {!formulario && vista === "tareas" && (
          <ListaTareas
            tareas={tareas}
            usuarioId={usuario.usuarioId}
            nuevo={() => {
              setTareaEdicion(null);
              setFormulario("tareas");
            }}
            editar={(tarea) => {
              setTareaEdicion(tarea);
              setFormulario("tareas");
            }}
            avisar={setError}
            verDetalle={(dato) => setDetalle({ tipo: "tarea", dato })}
            completar={completarTareaPendiente}
            borrar={borrarTareaPropia}
          />
        )}
        {!formulario && vista === "eventos" && (
          <ListaEventos
            eventos={eventosLista}
            usuarioId={usuario.usuarioId}
            nuevo={() => {
              setEventoEdicion(null);
              setFormulario("eventos");
            }}
            editar={(evento) => {
              setEventoEdicion(evento);
              setFormulario("eventos");
            }}
            verDetalle={(dato) => setDetalle({ tipo: "evento", dato })}
            borrar={borrarEventoPropio}
          />
        )}
        {formulario === "mensajes" && (
          <FormularioMensaje
            grupos={gruposLista}
            empleados={empleadosLista}
            editando={mensajeEdicion ?? undefined}
            cerrar={cerrarFormulario}
            onGuardado={onGuardado}
          />
        )}
        {formulario === "tareas" && (
          <FormularioTarea
            grupos={gruposLista}
            empleados={empleadosLista}
            editando={tareaEdicion ?? undefined}
            cerrar={cerrarFormulario}
            onGuardado={onGuardado}
          />
        )}
        {formulario === "eventos" && (
          <FormularioEvento
            grupos={gruposLista}
            empleados={empleadosLista}
            editando={eventoEdicion ?? undefined}
            cerrar={cerrarFormulario}
            onGuardado={onGuardado}
          />
        )}
        {formulario === "grupo" && (
          <FormularioGrupo
            empleados={empleadosLista}
            grupo={grupoEdicion ?? undefined}
            guardar={guardarGestion}
            cerrar={cerrarFormulario}
          />
        )}
        {formulario === "empleado" && (
          <FormularioEmpleado
            grupos={gruposLista}
            empleado={empleadoEdicion ?? undefined}
            guardar={guardarGestion}
            cerrar={cerrarFormulario}
          />
        )}
      </main>
      <footer>Copyright © Gal Work Space</footer>
      {error && (
        <div className="notificacion-error alert alert-danger" role="alert">
          <span>{error}</span>
          <button
            className="btn-close"
            aria-label="Cerrar"
            onClick={() => setError("")}
          />
        </div>
      )}
      {exito && (!esAvisoVisita || vista === "inicio") && (
        <div className="notificacion-exito alert alert-success" role="status">
          <span>{exito}</span>
          <button
            className="btn-close"
            aria-label="Cerrar"
            onClick={() => setExito("")}
          />
        </div>
      )}
      {detalle?.tipo === "empleado" && (
        <DetalleEmpleado
          dato={detalle.dato}
          grupos={gruposLista}
          cerrar={() => setDetalle(null)}
        />
      )}
      {detalle?.tipo === "grupo" && (
        <DetalleGrupo
          dato={detalle.dato}
          empleados={empleadosLista}
          cerrar={() => setDetalle(null)}
        />
      )}
      {detalle?.tipo === "mensaje" && (
        <DetalleMensaje dato={detalle.dato} cerrar={() => setDetalle(null)} />
      )}
      {detalle?.tipo === "tarea" && (
        <DetalleTarea dato={detalle.dato} cerrar={() => setDetalle(null)} />
      )}
      {detalle?.tipo === "evento" && (
        <DetalleEvento dato={detalle.dato} cerrar={() => setDetalle(null)} />
      )}
    </div>
  );
}
export default App;
