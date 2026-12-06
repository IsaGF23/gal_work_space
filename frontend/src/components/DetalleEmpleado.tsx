import type { Empleado, Grupo } from "../types";
import { DetalleModal } from "./DetalleModal";
import { AvatarEmpleado } from "./AvatarEmpleado";


//Componente: forma emergente detalles del empleado
export function DetalleEmpleado({
  dato,
  grupos,
  cerrar,
}: {
  dato: Empleado;
  grupos: Grupo[];
  cerrar: () => void;
}) {
  const nombre = `${dato.nombre} ${dato.apellido1} ${dato.apellido2 ?? ""}`;
  return (
    <DetalleModal titulo={nombre} cerrar={cerrar}>
      <AvatarEmpleado
        foto={dato.foto}
        nombre={nombre}
        className="avatar-empleado-detalle"
      />
      <p>
        Grupos:{" "}
        {dato.grupos
          .map((id) => grupos.find((grupo) => grupo.id === id)?.nombre ?? id)
          .join(", ")}
      </p>
      <p>Documento: {dato.docIdentificacion}</p>
      <p>Email: {dato.emails.join(", ")}</p>
      <p>Teléfono: {dato.telefonos.join(", ")}</p>
      <p>Dirección: {dato.direccion}</p>
      <p>Fecha alta: {dato.fechaAlta}</p>
      <p>Estado: {dato.estado}</p>
      <p>Sueldo: {dato.sueldo}</p>
    </DetalleModal>
  );
}
