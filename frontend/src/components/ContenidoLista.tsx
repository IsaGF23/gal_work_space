import type { Evento, Mensaje, Tarea, UsuarioSesion } from "../types";
interface Props {
  tipo: "mensajes" | "tareas" | "eventos";
  usuario: UsuarioSesion;
  datos: Mensaje[] | Tarea[] | Evento[];
  onNuevo: () => void;
  borrar: (id: number) => void;
  accion: (id: number) => void;
  verDetalle: (dato: Mensaje | Tarea | Evento) => void;
}
const colores: Record<string, string> = {
  urgente: "importancia-urgente",
  importante: "importancia-importante",
  medio: "importancia-medio",
  bajo: "importancia-bajo",
};
const fecha = (valor: string) => new Date(valor).toLocaleDateString("es-ES");
export function ContenidoLista({
  tipo,
  usuario,
  datos,
  onNuevo,
  borrar,
  accion,
  verDetalle,
}: Props) {
  const titulo =
    tipo === "mensajes" ? "Mensajes" : tipo === "tareas" ? "Tareas" : "Eventos";
  return (
    <section className="contenido">
      <div className="subbarra">
        <h1>{titulo}</h1>
        <button className="btn btn-primary" onClick={onNuevo}>
          Nuevo {titulo.slice(0, -1)}
        </button>
      </div>
      <div className="lista">
        {datos.length === 0 && (
          <p className="text-center text-secondary py-5">
            No hay {tipo} para este usuario.
          </p>
        )}
        {datos.map((dato) => {
          const creador = dato.creadorId === usuario.usuarioId;
          const importancia = "importancia" in dato ? dato.importancia : "";
          return (
            <article
              className={`fila ${colores[importancia] ?? "evento-fila"}`}
              key={dato.id}
              onClick={() => verDetalle(dato)}
            >
              <div>
                <small>{fecha(dato.fechaCreacion)}</small>
                <strong>{dato.titulo}</strong>
                <span>
                  {"descripcionFechaEvento" in dato
                    ? dato.descripcionFechaEvento
                    : importancia}
                </span>
              </div>
              <div className="fila-acciones">
                {tipo === "eventos" && (
                  <small>Hasta {fecha((dato as Evento).fechaLimite)}</small>
                )}
                {!creador &&
                  tipo === "mensajes" &&
                  !(dato as Mensaje).leido && (
                    <button
                      className="btn btn-success"
                      onClick={(e) => {
                        e.stopPropagation();
                        accion(dato.id);
                      }}
                    >
                      No leído
                    </button>
                  )}
                {!creador && tipo === "tareas" && !(dato as Tarea).estado && (
                  <button
                    className="btn btn-warning"
                    onClick={(e) => {
                      e.stopPropagation();
                      accion(dato.id);
                    }}
                  >
                    No hecho
                  </button>
                )}
                {creador && (
                  <>
                    <button
                      className="btn btn-secondary"
                      disabled
                      title="El backend v1 no expone endpoint de edición"
                    >
                      Editar
                    </button>
                    <button
                      className="btn btn-danger"
                      onClick={(e) => {
                        e.stopPropagation();
                        borrar(dato.id);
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
      </div>
    </section>
  );
}
