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
}
export function ListaMensajes({
  mensajes,
  usuarioId,
  nuevo,
  verDetalle,
  leer,
  borrar,
  editar,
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
        return (
          <article
            className={`fila ${(propio ? mensaje.todosLeidos : mensaje.leido === true) ? "estado-completado" : "estado-pendiente"}`}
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
              {!propio && !mensaje.leido && (
                <button
                  className="btn btn-success"
                  onClick={(e) => {
                    e.stopPropagation();
                    leer(mensaje.id);
                  }}
                >
                  No leído
                </button>
              )}
              {propio && (
                <>
                  <button className={`btn ${mensaje.leido === null ? "btn-primary" : "btn-secondary"}`} disabled={mensaje.leido !== null} onClick={(e) => { e.stopPropagation(); editar(mensaje); }}>
                    <span className="texto-accion">Editar</span><i className="bi bi-pencil icono-accion" aria-hidden="true" />
                  </button>
                  <button
                    className="btn btn-danger"
                    onClick={(e) => {
                      e.stopPropagation();
                      void borrar(mensaje.id);
                    }}
                  >
                    <span className="texto-accion">Borrar</span><i className="bi bi-trash icono-accion" aria-hidden="true" />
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
