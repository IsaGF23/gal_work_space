import { useState } from "react";
import type { Empleado, Evento, EventoDatos, Grupo } from "../types";
import { crearEvento, editarEvento } from "../api/eventos.api";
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
  editando?: Evento;
}
const fechaParaInput = (fecha?: string) =>
  fecha ? new Date(fecha).toISOString().slice(0, 16) : "";



//Contenido: interior plantilla formulario especifico evento
export function FormularioEvento({
  grupos,
  empleados,
  cerrar,
  onGuardado,
  editando,
}: Props) {
  const [titulo, setTitulo] = useState(editando?.titulo ?? "");
  const [descripcionFecha, setDescripcionFecha] = useState(
    editando?.descripcionFechaEvento ?? "",
  );
  const [descripcion, setDescripcion] = useState(editando?.descripcion ?? "");
  const [fechaLimite, setFechaLimite] = useState(
    fechaParaInput(editando?.fechaLimite),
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
      !destinatarios.gruposDepartamento.length
    ) {
      setError("Selecciona al menos un destinatario.");
      return;
    }
    try {
      const datos: EventoDatos = {
        titulo,
        descripcion,
        descripcion_fecha_evento: descripcionFecha,
        fecha_limite: new Date(fechaLimite).toISOString(),
        destinatarios: { ...destinatarios, empleados: [] },
      };
      if (editando) await editarEvento(editando.id, datos);
      else await crearEvento(datos);
      await onGuardado(
        editando
          ? "Evento actualizado correctamente"
          : "Evento creado correctamente",
      );
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se ha podido guardar.");
    }
  };
  return (
    <FormularioContenido
      titulo={editando ? "Editar evento" : "Nuevo evento"}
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
              maxLength={250}
              value={titulo}
              onChange={(e) => setTitulo(e.target.value)}
            />
          </label>
          <label className="form-label">
            Descripción fecha evento
            <input
              className="form-control"
              maxLength={40}
              value={descripcionFecha}
              onChange={(e) => setDescripcionFecha(e.target.value)}
            />
          </label>
          <label className="form-label">
            Descripción
            <textarea
              className="form-control"
              required
              value={descripcion}
              onChange={(e) => setDescripcion(e.target.value)}
            />
          </label>
          <label className="form-label">
            Caducidad
            <input
              type="datetime-local"
              className="form-control"
              required
              value={fechaLimite}
              onChange={(e) => setFechaLimite(e.target.value)}
            />
          </label>
        </div>
        <DestinatariosForm
          grupos={grupos}
          empleados={empleados}
          value={destinatarios}
          permitirPersonales={false}
          onChange={setDestinatarios}
        />
      </div>
    </FormularioContenido>
  );
}
