import type { Destinatarios, Mensaje, MensajeDatos } from "../types";
import { peticionHttp } from "./http";

// GET: obtener los mensajes
export function mensajes() {
  return peticionHttp<Mensaje[]>("/mensajes");
}

// POST: crear un mensaje
export function crearMensaje(datos: MensajeDatos) {
  return peticionHttp<Mensaje>("/mensajes", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}

export function editarMensaje(id: number, datos: MensajeDatos) {
  return peticionHttp<Mensaje>(`/mensajes/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}

// DELETE: borrar un menasje
export function borrarMensaje(id: number) {
  return peticionHttp<void>(`/mensajes/${id}`, { method: "DELETE" });
}

// PATCH: Modificar leido / no leido
export function leerMensaje(id: number) {
  return peticionHttp<boolean>(`/mensajes/${id}/leido`, { method: "PATCH" });
}

export const destinatariosVacios = (): Destinatarios => ({
  paraGeneral: false,
  gruposDepartamento: [],
  empleados: [],
});
