import type { Destinatarios, Mensaje, MensajeDatos } from "../types";
import { peticionHttp } from "./http";

//GET: petición HTTP obtener todos mensajes
export function mensajes() {
  return peticionHttp<Mensaje[]>("/mensajes");
}


//POST: petición HTTP para registrar un nuevo mensaje
export function crearMensaje(datos: MensajeDatos) {
  return peticionHttp<Mensaje>("/mensajes", {
    method: "POST",
    body: JSON.stringify(datos),
  });
}


//PUT: petición HTTP para editar un mensaje
export function editarMensaje(id: number, datos: MensajeDatos) {
  return peticionHttp<Mensaje>(`/mensajes/${id}`, {
    method: "PUT",
    body: JSON.stringify(datos),
  });
}


//DELETE: petición HTTP para eliminar un mensaje
export function borrarMensaje(id: number) {
  return peticionHttp<void>(`/mensajes/${id}`, { method: "DELETE" });
}

//PATCH: petición HTTP para modificar leido / no leido
export function leerMensaje(id: number) {
  return peticionHttp<boolean>(`/mensajes/${id}/leido`, { method: "PATCH" });
}


//Constante que iniciaciliza la lista de los destinatarios
export const destinatariosVacios = (): Destinatarios => ({
  paraGeneral: false,
  gruposDepartamento: [],
  empleados: [],
});
