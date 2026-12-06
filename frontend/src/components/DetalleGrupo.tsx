import type { Empleado, Grupo } from "../types";
import { DetalleModal } from "./DetalleModal";


//Componente: forma emergente detalles del grupo
export function DetalleGrupo({
  dato,
  empleados,
  cerrar,
}: {
  dato: Grupo;
  empleados: Empleado[];
  cerrar: () => void;
}) {
  return (
    <DetalleModal titulo={dato.nombre} cerrar={cerrar}>
      <strong>Lista personas</strong>
      {dato.empleados.map((id, indice) => {
        const empleado = empleados.find((item) => item.id === id);
        return (
          <p key={id}>
            {indice + 1} -{" "}
            {empleado
              ? `${empleado.nombre} ${empleado.apellido1}`
              : `Empleado ${id}`}
          </p>
        );
      })}
    </DetalleModal>
  );
}
