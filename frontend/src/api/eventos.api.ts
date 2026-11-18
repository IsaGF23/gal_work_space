import type { Evento } from "../types";
import { peticionHttp } from "./http";

export function eventos() {
  return peticionHttp<Evento[]>("/eventos");
}
export function crearEvento(datos: object) {
  return peticionHttp<Evento>("/eventos", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}
export function borrarEvento(id: number) {
  return peticionHttp<void>(`/eventos/${id}`, { method: "DELETE" });
}
