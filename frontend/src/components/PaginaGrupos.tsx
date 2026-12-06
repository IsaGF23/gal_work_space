import type { Grupo } from "../types";

interface Props {
  grupos: Grupo[];
  nuevo: () => void;
  editar: (grupo: Grupo) => void;
  borrar: (id: number) => Promise<void>;
  verDetalle: (grupo: Grupo) => void;
}


//Componente: contenido dentro de gestion de informacion de los grupos
export function PaginaGrupos({
  grupos,
  nuevo,
  editar,
  borrar,
  verDetalle,
}: Props) {
  return (
    <section className="contenido pagina-gestion">
      <div className="subbarra">
        <h1>Grupos</h1>
        <button className="btn btn-primary" onClick={nuevo}>
          Nuevo grupo
        </button>
      </div>
      <div className="panel listado-gestion">
        <h2>Lista grupos</h2>
        {grupos.length === 0 && (
          <p className="text-secondary text-center py-4">
            No hay grupos de departamento.
          </p>
        )}
        {grupos.map((grupo) => (
          <article
            className="fila-grupo"
            key={grupo.id}
            onClick={() => verDetalle(grupo)}
          >
            <span>{grupo.nombre}</span>
            <div className="acciones-grupo">
              <button
                className="btn btn-primary"
                onClick={(event) => {
                  event.stopPropagation();
                  editar(grupo);
                }}
              >
                <span className="texto-accion">Editar</span>
                <i className="bi bi-pencil icono-accion" aria-hidden="true" />
              </button>
              <button
                className="btn btn-danger"
                onClick={(event) => {
                  event.stopPropagation();
                  void borrar(grupo.id);
                }}
              >
                <span className="texto-accion">Borrar</span>
                <i className="bi bi-trash icono-accion" aria-hidden="true" />
              </button>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
