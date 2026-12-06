import type { Evento } from "../types";
import { DetalleModal } from "./DetalleModal";


//Componente: forma emergente detalles del evento
export function DetalleEvento({
  dato,
  cerrar,
}: {
  dato: Evento;
  cerrar: () => void;
}) {
  return (
    <DetalleModal titulo={dato.titulo} cerrar={cerrar}>
      <p>Descripción fecha evento: {dato.descripcionFechaEvento}</p>
      <p>Fecha límite: {new Date(dato.fechaLimite).toLocaleString("es-ES")}</p>
      <p>Descripción: {dato.descripcion}</p>
    </DetalleModal>
  );
}
