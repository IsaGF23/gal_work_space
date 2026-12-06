import type { Mensaje } from "../types";
import { ContenidoLista } from "./ContenidoLista";

interface Props {
  mensajes: Mensaje[];
  usuarioId: number;
  nuevo: () => void;
  verDetalle: (mensaje: Mensaje) => void;
  leer: (id: number) => void;
  borrar: (id: number) => Promise<void>;
  editar: (mensaje: Mensaje) => void;
  avisar: (mensaje: string) => void;
}


//Componente: contenido en formato de lista de mensajes
export function ListaMensajes({
  mensajes,
  usuarioId,
  nuevo,
  verDetalle,
  leer,
  borrar,
  editar,
  avisar,
}: Props) {
  return (
    <ContenidoLista titulo="Mensajes" nuevo={nuevo}>
      {mensajes.length === 0 && (
        <p className="text-center text-secondary py-5">
          No hay mensajes para este usuario.
        </p>
      )}
      {mensajes.map((mensaje) => {
        const propio = mensaje.creadorId === usuarioId;
        const leido = mensaje.leido === true;
        return (
          <article
            className={`fila ${(propio ? mensaje.todosLeidos : leido) ? "estado-completado" : "estado-pendiente"}`}
            key={mensaje.id}
            onClick={() => verDetalle(mensaje)}
          >
            <div>
              <small>
                {new Date(mensaje.fechaCreacion).toLocaleDateString("es-ES")}
              </small>
              <strong>{mensaje.titulo}</strong>
              <span>{mensaje.importancia}</span>
            </div>
            <div className="fila-acciones">
              {!propio && (
                <button
                  className={`btn ${leido ? "btn-success" : "btn-warning"}`}
                  onClick={(e) => {
                    e.stopPropagation();
                    leer(mensaje.id);
                  }}
                >
                  <span className="texto-accion">
                    {leido ? "Leído" : "No leído"}
                  </span>
                  <i
                    className={`bi ${leido ? "bi-check-lg" : "bi-square"} icono-accion`}
                    aria-hidden="true"
                  />
                </button>
              )}
              {propio && (
                <>
                  <button
                    className={`btn ${mensaje.leido === null ? "btn-primary" : "btn-secondary"}`}
                    onClick={(e) => {
                      e.stopPropagation();
                      if (mensaje.leido !== null)
                        avisar("El mensaje ya ha sido leído, no modificable.");
                      else editar(mensaje);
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
                      void borrar(mensaje.id);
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
