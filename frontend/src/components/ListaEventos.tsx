import type { Evento } from "../types";
import { ContenidoLista } from "./ContenidoLista";
interface Props {
  eventos: Evento[];
  usuarioId: number;
  nuevo: () => void;
  verDetalle: (evento: Evento) => void;
  borrar: (id: number) => Promise<void>;
  editar: (evento: Evento) => void;
}


//Componente: contenido en formato de lista de eventos
export function ListaEventos({
  eventos,
  usuarioId,
  nuevo,
  verDetalle,
  borrar,
  editar,
}: Props) {
  return (
    <ContenidoLista titulo="Eventos" nuevo={nuevo}>
      {eventos.length === 0 && (
        <p className="text-center text-secondary py-5">
          No hay eventos para este usuario.
        </p>
      )}
      {eventos.map((evento) => {
        const propio = evento.creadorId === usuarioId;
        return (
          <article
            className="fila evento-fila"
            key={evento.id}
            onClick={() => verDetalle(evento)}
          >
            <div>
              <small>
                {new Date(evento.fechaCreacion).toLocaleDateString("es-ES")}
              </small>
              <strong>{evento.titulo}</strong>
              <span>
                Hasta {new Date(evento.fechaLimite).toLocaleDateString("es-ES")}
              </span>
            </div>
            <div className="fila-acciones">
              {propio && (
                <>
                  <button
                    className="btn btn-primary"
                    onClick={(e) => {
                      e.stopPropagation();
                      editar(evento);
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
                      void borrar(evento.id);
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
