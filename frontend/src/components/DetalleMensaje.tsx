import type { Mensaje } from "../types";
import { DetalleModal } from "./DetalleModal";


//Componente: forma emergente detalles del mensaje
export function DetalleMensaje({
  dato,
  cerrar,
}: {
  dato: Mensaje;
  cerrar: () => void;
}) {
  return (
    <DetalleModal titulo={dato.titulo} cerrar={cerrar}>
      <p>Usuario creador: {dato.creador}</p>
      <p>Importancia: {dato.importancia}</p>
      <p>Descripción: {dato.descripcion}</p>
    </DetalleModal>
  );
}
