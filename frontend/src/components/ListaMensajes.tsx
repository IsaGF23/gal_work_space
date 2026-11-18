import type { Mensaje } from "../types";
import { ContenidoLista } from "./ContenidoLista";
interface Props {
  mensajes: Mensaje[];
  usuarioId: number;
  nuevo: () => void;
  verDetalle: (mensaje: Mensaje) => void;
  leer: (id: number) => void;
  borrar: (id: number) => Promise<void>;
}
const colores: Record<string, string> = {
  urgente: "importancia-urgente",
  importante: "importancia-importante",
  medio: "importancia-medio",
  bajo: "importancia-bajo",
};
export function ListaMensajes({
  mensajes,
  usuarioId,
  nuevo,
  verDetalle,
  leer,
  borrar,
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
            className={`fila ${colores[mensaje.importancia]}`}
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
                  <button className="btn btn-secondary" disabled>
                    Editar
                  </button>
                  <button
                    className="btn btn-danger"
                    onClick={(e) => {
                      e.stopPropagation();
                      void borrar(mensaje.id);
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
