import type { Evento, EventoDatos } from "../types";
import { peticionHttp } from "./http";


//GET: petición HTTP obtener todos eventos
export function eventos() {
  return peticionHttp<Evento[]>("/eventos");
}


//POST: petición HTTP para registrar un nuevo evento
export function crearEvento(datos: EventoDatos) {
  return peticionHttp<Evento>("/eventos", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}


//PUT: petición HTTP para editar un evento
export function editarEvento(id: number, datos: EventoDatos) {
  return peticionHttp<Evento>(`/eventos/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}


//DELETE: petición HTTP para eliminar un evento
export function borrarEvento(id: number) {
  return peticionHttp<void>(`/eventos/${id}`, { method: "DELETE" });
}
