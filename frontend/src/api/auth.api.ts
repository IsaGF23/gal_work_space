import type { UsuarioActivo, UsuarioSesion } from "../types";
import { peticionHttp } from "./http";


//POST: petición login
export function login(email_acceso: string, password: string) {
  return peticionHttp<UsuarioSesion>("/auth/login", {
    method: "POST",
    body: JSON.stringify({ email_acceso, password }),
  });
}


//GET: petición para obtener la información sobre el usuario activo
export function usuarioActivo() {
  return peticionHttp<UsuarioActivo>("/auth/usuario-activo");
}
