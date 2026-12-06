import type { ReactNode } from "react";

interface Props {
  titulo: string;
  nuevo: () => void;
  children: ReactNode;
}


//Componente: contenido de la tarjeta correspondiente con boton creación "Nuevo xxx"
export function ContenidoLista({ titulo, nuevo, children }: Props) {
  return (
    <section className="contenido">
      <div className="subbarra">
        <h1>{titulo}</h1>
        <button className="btn btn-primary" onClick={nuevo}>
          Nuevo {titulo.slice(0, -1)}
        </button>
      </div>
      <div className="lista">{children}</div>
    </section>
  );
}
