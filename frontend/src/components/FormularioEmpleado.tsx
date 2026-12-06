import { useState } from "react";
import type { Empleado, Grupo } from "../types";

interface Props {
  grupos: Grupo[];
  empleado?: Empleado;
  guardar: (datos: object) => Promise<void>;
  cerrar: () => void;
}
interface DatosFormulario {
  nombre: string;
  apellido1: string;
  apellido2: string;
  docIdentificacion: string;
  direccion: string;
  fechaAlta: string;
  estado: string;
  sueldo: string;
  turno: string;
  grupoDepartamento: string;
  rol: string;
  telefono: string;
  emailContacto: string;
  foto: File | null;
}


//Contenido: interior plantilla formulario especifico empleado
export function FormularioEmpleado({
  grupos,
  empleado,
  guardar,
  cerrar,
}: Props) {
  const departamento = empleado
    ? grupos.find(
        (grupo) =>
          grupo.tipo === "departamento" && empleado.grupos.includes(grupo.id),
      )?.id
    : undefined;
  const [datos, setDatos] = useState<DatosFormulario>(() =>
    empleado
      ? {
          nombre: empleado.nombre,
          apellido1: empleado.apellido1,
          apellido2: empleado.apellido2 ?? "",
          docIdentificacion: empleado.docIdentificacion,
          direccion: empleado.direccion,
          fechaAlta: empleado.fechaAlta,
          estado: empleado.estado,
          sueldo: String(empleado.sueldo),
          turno: "1",
          grupoDepartamento: departamento ? String(departamento) : "",
          rol: empleado.rol,
          telefono: empleado.telefonos[0] ?? "",
          emailContacto: empleado.emails[0] ?? "",
          foto: null,
        }
      : {
          nombre: "",
          apellido1: "",
          apellido2: "",
          docIdentificacion: "",
          direccion: "",
          fechaAlta: "",
          estado: "activo",
          sueldo: "",
          turno: "1",
          grupoDepartamento: "",
          rol: "user",
          telefono: "",
          emailContacto: "",
          foto: null,
        },
  );
  const cambiar = (campo: keyof DatosFormulario, valor: string) =>
    setDatos((anterior) => ({ ...anterior, [campo]: valor }));
  const editando = Boolean(empleado);
  const camposInmutables = new Set<keyof DatosFormulario>([
    "nombre",
    "apellido1",
    "apellido2",
    "docIdentificacion",
    "fechaAlta",
    "turno",
  ]);
  const enviar = async (event: React.FormEvent) => {
    event.preventDefault();
    const payload = editando
      ? {
          direccion: datos.direccion,
          estado: datos.estado,
          sueldo: Number(datos.sueldo),
          grupoDepartamento: Number(datos.grupoDepartamento),
          rol: datos.rol,
          telefono: datos.telefono,
          emailContacto: datos.emailContacto,
          foto: datos.foto,
        }
      : {
          nombre: datos.nombre,
          apellido1: datos.apellido1,
          apellido2: datos.apellido2,
          docIdentificacion: datos.docIdentificacion,
          direccion: datos.direccion,
          fechaAlta: datos.fechaAlta,
          estado: datos.estado,
          sueldo: Number(datos.sueldo),
          turno: Number(datos.turno),
          grupoDepartamento: Number(datos.grupoDepartamento),
          rol: datos.rol,
          telefono: datos.telefono,
          emailContacto: datos.emailContacto,
          foto: datos.foto,
        };
    await guardar(payload);
  };
  const campos: (keyof DatosFormulario)[] = [
    "nombre",
    "apellido1",
    "apellido2",
    "docIdentificacion",
    "telefono",
    "emailContacto",
    "fechaAlta",
    "sueldo",
    "direccion",
  ];
  return (
    <section className="contenido formulario-pagina">
      <div className="subbarra">
        <h1>Empleados</h1>
      </div>
      <form className="panel formulario-panel" onSubmit={enviar}>
        <h2>{editando ? "Editar empleado" : "Nuevo empleado"}</h2>
        <div className="empleado-form-grid">
          {campos.map((campo) => (
            <label className="form-label" key={campo}>
              {campo}
              <input
                className="form-control"
                required={!["apellido2"].includes(campo)}
                disabled={editando && camposInmutables.has(campo)}
                type={
                  campo === "emailContacto"
                    ? "email"
                    : campo === "fechaAlta"
                      ? "date"
                      : "text"
                }
                value={datos[campo] as string}
                onChange={(event) => cambiar(campo, event.target.value)}
              />
            </label>
          ))}
          <label className="form-label">
            Fotografía
            <input
              className="form-control"
              type="file"
              accept="image/jpeg,.jpg,.jpeg"
              onChange={(event) =>
                setDatos((anterior) => ({
                  ...anterior,
                  foto: event.target.files?.[0] ?? null,
                }))
              }
            />
            <small className="text-secondary">Formato JPG, máximo 5 MB.</small>
          </label>
          <label className="form-label">
            Grupo pertenencia
            <select
              className="form-select"
              required
              value={datos.grupoDepartamento}
              onChange={(event) =>
                cambiar("grupoDepartamento", event.target.value)
              }
            >
              <option value="">Selecciona...</option>
              {grupos
                .filter((grupo) => grupo.tipo === "departamento")
                .map((grupo) => (
                  <option key={grupo.id} value={grupo.id}>
                    {grupo.nombre}
                  </option>
                ))}
            </select>
          </label>
          <label className="form-label">
            Estado
            <select
              className="form-select"
              value={datos.estado}
              onChange={(event) => cambiar("estado", event.target.value)}
            >
              <option value="activo">Activo</option>
              <option value="baja">Baja</option>
              <option value="vacaciones">Vacaciones</option>
            </select>
          </label>
          <label className="form-label">
            Rol
            <select
              className="form-select"
              value={datos.rol}
              onChange={(event) => cambiar("rol", event.target.value)}
            >
              <option value="admin">Admin</option>
              <option value="user">Usuario</option>
            </select>
          </label>
          <label className="form-label">
            Turno
            <input
              className="form-control"
              type="number"
              min="1"
              max="8"
              disabled={editando}
              value={datos.turno}
              onChange={(event) => cambiar("turno", event.target.value)}
            />
          </label>
        </div>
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
