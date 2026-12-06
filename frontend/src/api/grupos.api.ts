import type { Grupo } from "../types";
import { peticionHttp } from "./http";



//GET: petición HTTP obtener todos grupos
export function grupos() {
  return peticionHttp<Grupo[]>("/grupos");
}


//POST: petición HTTP para dal de alta un nueno grupo
export function crearGrupo(datos: object) {
  return peticionHttp<Grupo>("/grupos", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}


//PUT: petición HTTP para editar un grupo
export function actualizarGrupo(id: number, datos: object) {
  return peticionHttp<Grupo>(`/grupos/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}


//DELETE: petición HTTP para eliminar un grupo
export function borrarGrupo(id: number) {
  return peticionHttp<void>(`/grupos/${id}`, { method: "DELETE" });
}
