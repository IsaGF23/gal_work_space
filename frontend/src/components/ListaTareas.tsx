import type { Tarea } from "../types";
import { ContenidoLista } from "./ContenidoLista";

interface Props {
  tareas: Tarea[];
  usuarioId: number;
  nuevo: () => void;
  verDetalle: (tarea: Tarea) => void;
  completar: (id: number) => void;
  borrar: (id: number) => Promise<void>;
  editar: (tarea: Tarea) => void;
  avisar: (mensaje: string) => void;
}


//Componente: contenido en formato de lista de tareas
export function ListaTareas({
  tareas,
  usuarioId,
  nuevo,
  verDetalle,
  completar,
  borrar,
  editar,
  avisar,
}: Props) {
  return (
    <ContenidoLista titulo="Tareas" nuevo={nuevo}>
      {tareas.length === 0 && (
        <p className="text-center text-secondary py-5">
          No hay tareas para este usuario.
        </p>
      )}
      {tareas.map((tarea) => {
        const propio = tarea.creadorId === usuarioId;
        return (
          <article
            className={`fila ${tarea.estado ? "estado-completado" : "estado-pendiente"}`}
            key={tarea.id}
            onClick={() => verDetalle(tarea)}
          >
            <div>
              <small>
                {new Date(tarea.fechaCreacion).toLocaleDateString("es-ES")}
              </small>
              <strong>{tarea.titulo}</strong>
              <span>{tarea.importancia}</span>
            </div>
            <div className="fila-acciones">
              {!propio && (
                <button
                  className={`btn ${tarea.estado ? "btn-success" : "btn-warning"}`}
                  onClick={(e) => {
                    e.stopPropagation();
                    if (tarea.estado)
                      avisar("La tarea está hecha, no modificable.");
                    else completar(tarea.id);
                  }}
                >
                  <span className="texto-accion">
                    {tarea.estado ? "Hecha" : "No hecha"}
                  </span>
                  <i
                    className={`bi ${tarea.estado ? "bi-check-lg" : "bi-square"} icono-accion`}
                    aria-hidden="true"
                  />
                </button>
              )}
              {propio && (
                <>
                  <button
                    className={`btn ${tarea.estado ? "btn-secondary" : "btn-primary"}`}
                    onClick={(e) => {
                      e.stopPropagation();
                      if (tarea.estado)
                        avisar("La tarea está hecha, no modificable.");
                      else editar(tarea);
                    }}
                  >
                    <span className="texto-accion">Editar</span>
                    <i
                      className="bi bi-pencil icono-accion"
                      aria-hidden="true"
                    />
                  </button>
                  <button
                    className="btn btn-danger"
                    onClick={(e) => {
                      e.stopPropagation();
                      void borrar(tarea.id);
                    }}
                  >
                    <span className="texto-accion">Borrar</span>
                    <i
                      className="bi bi-trash icono-accion"
                      aria-hidden="true"
                    />
                  </button>
                </>
              )}
            </div>
          </article>
        );
      })}
    </ContenidoLista>
  );
}
