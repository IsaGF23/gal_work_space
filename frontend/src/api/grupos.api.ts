import type { Grupo } from "../types";
import { peticionHttp } from "./http";

export function grupos() {
  return peticionHttp<Grupo[]>("/grupos");
}
export function crearGrupo(datos: object) {
  return peticionHttp<Grupo>("/grupos", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}
export function actualizarGrupo(id: number, datos: object) {
  return peticionHttp<Grupo>(`/grupos/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}
export function borrarGrupo(id: number) {
  return peticionHttp<void>(`/grupos/${id}`, { method: "DELETE" });
}
