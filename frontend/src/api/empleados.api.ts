import type { Empleado } from "../types";
import { peticionHttp } from "./http";


// Prepara los datos del formulario par enviarlos al backend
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


//GET: petición HTTP obtener todos empleados
export function empleados() {
  return peticionHttp<Empleado[]>("/empleados");
}


//POST: petición HTTP para dar de alta un empleado
export function crearEmpleado(datos: object) {
  return peticionHttp<Empleado>("/empleados", {
    method: "POST",
    body: prepararFormulario(datos),
  });
}


//PUT: petición HTTP para actualizar un empleado
export function actualizarEmpleado(id: number, datos: object) {
  return peticionHttp<Empleado>(`/empleados/${id}`, {
    method: "PUT",
    body: prepararFormulario(datos),
  });
}


//PATCH: petición HTTP para cambiar el estado del empleado
export function cambiarEstadoEmpleado(id: number, estado: string) {
  return peticionHttp<void>(`/empleados/${id}/estado`, {
    method: "PATCH",
    body: JSON.stringify({ estado }),
  });
}
