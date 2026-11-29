import type { Empleado } from "../types";
import { peticionHttp } from "./http";

export function empleados() {
  return peticionHttp<Empleado[]>("/empleados");
}
export function crearEmpleado(datos: object) {
  return peticionHttp<Empleado>("/empleados", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}
export function actualizarEmpleado(id: number, datos: object) {
  return peticionHttp<Empleado>(`/empleados/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}
export function cambiarEstadoEmpleado(id: number, estado: string) {
  return peticionHttp<void>(`/empleados/${id}/estado`, {
    method: "PATCH",
    body: JSON.stringify({ estado }),
  });
}
