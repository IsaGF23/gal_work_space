import { useState } from "react";
import type { Empleado, Grupo, Tarea, TareaDatos } from "../types";
import { crearTarea, editarTarea } from "../api/tareas.api";
import {
  DestinatariosForm,
  type DestinatariosFormData,
} from "./DestinatariosForm";
import { FormularioContenido } from "./FormularioContenido";

interface Props {
  grupos: Grupo[];
  empleados: Empleado[];
  cerrar: () => void;
  onGuardado: (mensaje: string) => Promise<void>;
  editando?: Tarea;
}


//Contenido: interior plantilla formulario especifico tarea
export function FormularioTarea({
  grupos,
  empleados,
  cerrar,
  onGuardado,
  editando,
}: Props) {
  const [titulo, setTitulo] = useState(editando?.titulo ?? "");
  const [descripcion, setDescripcion] = useState(editando?.descripcion ?? "");
  const [importancia, setImportancia] = useState<TareaDatos["importancia"]>(
    editando?.importancia ?? "medio",
  );
  const [destinatarios, setDestinatarios] = useState<DestinatariosFormData>({
    paraGeneral: false,
    gruposDepartamento: [],
    empleados: [],
  });
  const [error, setError] = useState("");
  const enviar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (
      !destinatarios.paraGeneral &&
      !destinatarios.gruposDepartamento.length &&
      !destinatarios.empleados.length
    ) {
      setError("Selecciona al menos un destinatario.");
      return;
    }
    try {
      const datos: TareaDatos = {
        titulo,
        descripcion,
        importancia,
        destinatarios,
      };
      if (editando) await editarTarea(editando.id, datos);
      else await crearTarea(datos);
      await onGuardado(
        editando
          ? "Tarea actualizada correctamente"
          : "Tarea creada correctamente",
      );
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se ha podido guardar.");
    }
  };
  return (
    <FormularioContenido
      titulo={editando ? "Editar tarea" : "Nueva tarea"}
      onSubmit={enviar}
      cerrar={cerrar}
      error={error}
    >
      <div className="formulario-grid">
        <div className="formulario-campos">
          <label className="form-label">
            Título
            <input
              className="form-control"
              required
              maxLength={40}
              value={titulo}
              onChange={(e) => setTitulo(e.target.value)}
            />
          </label>
          <label className="form-label">
            Descripción
            <textarea
              className="form-control"
              required
              maxLength={250}
              value={descripcion}
              onChange={(e) => setDescripcion(e.target.value)}
            />
          </label>
          <label className="form-label">
            Importancia
            <select
              className="form-select"
              value={importancia}
              onChange={(e) =>
                setImportancia(e.target.value as TareaDatos["importancia"])
              }
            >
              {["urgente", "importante", "medio", "bajo"].map((opcion) => (
                <option key={opcion}>{opcion}</option>
              ))}
            </select>
          </label>
        </div>
        <DestinatariosForm
          grupos={grupos}
          empleados={empleados}
          value={destinatarios}
          permitirPersonales
          onChange={setDestinatarios}
        />
      </div>
    </FormularioContenido>
  );
}
