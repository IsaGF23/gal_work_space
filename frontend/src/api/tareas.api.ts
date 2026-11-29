import type { Tarea, TareaDatos } from "../types";
import { peticionHttp } from "./http";

export function tareas() {
  return peticionHttp<Tarea[]>("/tareas");
}
export function crearTarea(datos: TareaDatos) {
  return peticionHttp<Tarea>("/tareas", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}
export function editarTarea(id: number, datos: TareaDatos) {
  return peticionHttp<Tarea>(`/tareas/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}
export function borrarTarea(id: number) {
  return peticionHttp<void>(`/tareas/${id}`, { method: "DELETE" });
}
export function completarTarea(id: number) {
  return peticionHttp<Tarea>(`/tareas/${id}/completar`, { method: "PATCH" });
}
