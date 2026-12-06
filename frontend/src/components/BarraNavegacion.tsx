import type { UsuarioSesion } from "../types";

interface Props {
  usuario: UsuarioSesion;
  departamento?: string;
  vista: string;
  cambiarVista: (vista: string) => void;
  cerrarSesion: () => void;
}


//Componente: barra navegación visible siempre
export function BarraNavegacion({
  usuario,
  departamento,
  vista,
  cambiarVista,
  cerrarSesion,
}: Props) {
  return (
    <header className="barra px-3 py-2">
      <div className="barra-izquierda">
        <button
          className="marca"
          onClick={() => cambiarVista("inicio")}
          aria-label="Ir al inicio"
        >
          GWS
        </button>
        <nav className="d-flex gap-2 align-items-center flex-wrap">
          {vista !== "inicio" && (
            <button
              className="btn btn-link nav-inicio"
              onClick={() => cambiarVista("inicio")}
              aria-label="Volver al inicio"
              title="Volver al inicio"
            >
              <i className="bi bi-house-fill" />
            </button>
          )}
        </nav>
      </div>
      <div className="barra-derecha">
        <span className="usuario-cabecera">
          <span>{usuario.nombreCompleto}</span>
          <small>{departamento ?? "Departamento no disponible"}</small>
        </span>
        {usuario.rol === "admin" && (
          <button
            className="btn btn-primary boton-gestion"
            onClick={() => cambiarVista("gestion")}
          >
            <i className="bi bi-bookmark-check icono-movil" />
            <span>Gestión</span>
          </button>
        )}
        <button className="btn btn-primary boton-logout" onClick={cerrarSesion}>
          <i className="bi bi-box-arrow-right icono-movil" />
          <span>Logout</span>
        </button>
      </div>
    </header>
  );
}
