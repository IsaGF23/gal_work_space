import type { Destinatarios, Mensaje } from "../types";
import { peticionHttp } from "./http";

// GET: obtener los mensajes
export function mensajes() {
  return peticionHttp<Mensaje[]>("/mensajes");
}

// POST: crear un mensaje
export function crearMensaje(datos: object) {
  return peticionHttp<Mensaje>("/mensajes", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}

// DELETE: borrar un menasje
export function borrarMensaje(id: number) {
  return peticionHttp<void>(`/mensajes/${id}`, { method: "DELETE" });
}

// PATCH: Modificar leido / no leido
export function leerMensaje(id: number) {
  return peticionHttp<void>(`/mensajes/${id}/leido`, { method: "PATCH" });
}

export const destinatariosVacios = (): Destinatarios => ({
  paraGeneral: false,
  gruposDepartamento: [],
  empleados: [],
});
