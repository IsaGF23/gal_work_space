import type { Empleado } from "../types";
import { AvatarEmpleado } from "./AvatarEmpleado";

interface Props {
  empleados: Empleado[];
  nuevo: () => void;
  editar: (empleado: Empleado) => void;
  verDetalle: (empleado: Empleado) => void;
}


//Componente: contenido dentro de gestion de informacion de los empleados
export function PaginaEmpleados({
  empleados,
  nuevo,
  editar,
  verDetalle,
}: Props) {
  const colorEstado: Record<string, string> = {
    activo: "estado-activo",
    baja: "estado-baja",
    vacaciones: "estado-vacaciones",
  };
  return (
    <section className="contenido pagina-gestion">
      <div className="subbarra">
        <h1>Empleados</h1>
        <button className="btn btn-primary" onClick={nuevo}>
          Nuevo empleado
        </button>
      </div>
      <div className="panel listado-gestion">
        <h2>Lista empleados</h2>
        {empleados.length === 0 && (
          <p className="text-secondary text-center py-4">
            No hay empleados disponibles.
          </p>
        )}
        {empleados.map((empleado) => (
          <article
            className="fila-empleado"
            key={empleado.id}
            onClick={() => verDetalle(empleado)}
          >
            <AvatarEmpleado
              foto={empleado.foto}
              nombre={`${empleado.nombre} ${empleado.apellido1}`}
            />
            <div className="empleado-nombre">
              <span>{empleado.nombre} </span>
              <span>{empleado.apellido1} </span>
              <span>{empleado.apellido2 ?? ""}</span>
            </div>
            <span
              className={`estado-punto ${colorEstado[empleado.estado] ?? ""}`}
              title={empleado.estado}
            />
            <button
              className="btn btn-primary"
              onClick={(event) => {
                event.stopPropagation();
                editar(empleado);
              }}
            >
              <span className="texto-accion">Editar</span>
              <i className="bi bi-pencil icono-accion" aria-hidden="true" />
            </button>
          </article>
        ))}
      </div>
    </section>
  );
}
