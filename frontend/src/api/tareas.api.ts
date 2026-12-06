import type { Tarea, TareaDatos } from "../types";
import { peticionHttp } from "./http";


//GET: petición HTTP obtener todas tareas
export function tareas() {
  return peticionHttp<Tarea[]>("/tareas");
}


//POST: petición HTTP para registrar una nueva tarea
export function crearTarea(datos: TareaDatos) {
  return peticionHttp<Tarea>("/tareas", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}


//PUT: petición HTTP para editar uan tarea
export function editarTarea(id: number, datos: TareaDatos) {
  return peticionHttp<Tarea>(`/tareas/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}


//DELETE: petición HTTP para eliminar una tarea
export function borrarTarea(id: number) {
  return peticionHttp<void>(`/tareas/${id}`, { method: "DELETE" });
}


//PATCH: petición HTTP para modificar hecha / no hecha y su información correspondiente.
export function completarTarea(id: number) {
  return peticionHttp<Tarea>(`/tareas/${id}/completar`, { method: "PATCH" });
}
