import type { Evento, EventoDatos } from "../types";
import { peticionHttp } from "./http";

export function eventos() {
  return peticionHttp<Evento[]>("/eventos");
}
export function crearEvento(datos: EventoDatos) {
  return peticionHttp<Evento>("/eventos", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}
export function editarEvento(id: number, datos: EventoDatos) {
  return peticionHttp<Evento>(`/eventos/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}
export function borrarEvento(id: number) {
  return peticionHttp<void>(`/eventos/${id}`, { method: "DELETE" });
}
