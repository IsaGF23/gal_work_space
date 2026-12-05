import type { Empleado } from "../types";
import { peticionHttp } from "./http";

function prepararFormulario(datos: object): FormData {
  const valores = datos as Record<string, unknown>;
  const datosJson: Record<string, string | number | boolean> = {};
  const formulario = new FormData();

  Object.entries(valores).forEach(([clave, valor]) => {
    if (valor instanceof File) {
      formulario.append("foto", valor);
    } else if (
      typeof valor === "string" ||
      typeof valor === "number" ||
      typeof valor === "boolean"
    ) {
      datosJson[clave] = valor;
    }
  });

  formulario.append(
    "datos",
    new Blob([JSON.stringify(datosJson)], { type: "application/json" }),
  );
  return formulario;
}

export function empleados() {
  return peticionHttp<Empleado[]>("/empleados");
}
export function crearEmpleado(datos: object) {
  return peticionHttp<Empleado>("/empleados", {
    method: "POST",
    body: prepararFormulario(datos),
  });
}
export function actualizarEmpleado(id: number, datos: object) {
  return peticionHttp<Empleado>(`/empleados/${id}`, {
    method: "PUT",
    body: prepararFormulario(datos),
  });
}
export function cambiarEstadoEmpleado(id: number, estado: string) {
  return peticionHttp<void>(`/empleados/${id}/estado`, {
    method: "PATCH",
    body: JSON.stringify({ estado }),
  });
}
