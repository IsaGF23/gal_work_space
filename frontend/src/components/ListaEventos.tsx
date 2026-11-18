import type { Evento } from "../types";
import { ContenidoLista } from "./ContenidoLista";
interface Props {
  eventos: Evento[];
  usuarioId: number;
  nuevo: () => void;
  verDetalle: (evento: Evento) => void;
  borrar: (id: number) => Promise<void>;
}
export function ListaEventos({
  eventos,
  usuarioId,
  nuevo,
  verDetalle,
  borrar,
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
                  <button className="btn btn-secondary" disabled>
                    Editar
                  </button>
                  <button
                    className="btn btn-danger"
                    onClick={(e) => {
                      e.stopPropagation();
                      void borrar(evento.id);
                    }}
                  >
                    Borrar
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
