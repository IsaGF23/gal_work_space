import type { ReactNode } from "react";

interface Props {
  titulo: string;
  children: ReactNode;
  onSubmit: (e: React.FormEvent) => void;
  cerrar: () => void;
  error?: string;
}


//Componente: plantilla formulario comun de las tarjetas
export function FormularioContenido({
  titulo,
  children,
  onSubmit,
  cerrar,
  error,
}: Props) {
  return (
    <section className="contenido formulario-pagina">
      <div className="subbarra">
        <h1>{titulo}</h1>
      </div>
      <form className="panel formulario-panel" onSubmit={onSubmit}>
        <h2>{titulo}</h2>
        {error && <div className="alert alert-danger">{error}</div>}
        {children}
        <div className="formulario-acciones">
          <button
            type="button"
            className="btn btn-outline-secondary"
            onClick={cerrar}
          >
            Cancelar
          </button>
          <button className="btn btn-primary">Guardar</button>
        </div>
      </form>
    </section>
  );
}
