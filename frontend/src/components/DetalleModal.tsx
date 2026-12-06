import type { ReactNode } from "react";

interface Props {
  titulo: string;
  cerrar: () => void;
  children: ReactNode;
}


//Componente: plantilla del elemento emergente
export function DetalleModal({ titulo, cerrar, children }: Props) {
  return (
    <div className="modal-fondo" onClick={cerrar}>
      <div className="detalle-modal" onClick={(e) => e.stopPropagation()}>
        <button className="detalle-cerrar" onClick={cerrar}>
          ×
        </button>
        <h2>{titulo}</h2>
        <div className="detalle-datos">{children}</div>
      </div>
    </div>
  );
}
