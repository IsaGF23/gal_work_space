import type { Tarea } from "../types";
import { DetalleModal } from "./DetalleModal";


//Componente: forma emergente detalles de la tarea
export function DetalleTarea({
  dato,
  cerrar,
}: {
  dato: Tarea;
  cerrar: () => void;
}) {
  return (
    <DetalleModal titulo={dato.titulo} cerrar={cerrar}>
      <p>Usuario creador: {dato.creador}</p>
      <p>Importancia: {dato.importancia}</p>
      <p>Estado: {dato.estado ? "Hecho" : "No hecho"}</p>
      <p>Descripción: {dato.descripcion}</p>
    </DetalleModal>
  );
}
