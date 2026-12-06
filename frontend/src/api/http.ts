import { API_BASE_URL } from "./config";

const obtenerToken = () => localStorage.getItem("gws_token");

//Plantilla comun para todas las peticiones
//Esta plantilla es usada por todas las Apis que intervienen en el CRUD
//Manejo de errores
export async function peticionHttp<T>(
  ruta: string,
  opciones: RequestInit = {},
): Promise<T> {
  const esFormulario = opciones.body instanceof FormData;
  const respuesta = await fetch(`${API_BASE_URL}${ruta}`, {
    ...opciones,
    headers: {
      ...(esFormulario ? {} : { "Content-Type": "application/json" }),
      ...(obtenerToken() ? { Authorization: `Bearer ${obtenerToken()}` } : {}),
      ...(opciones.headers ?? {}),
    },
  });

  if (respuesta.status === 401) {
    localStorage.removeItem("gws_token");
    localStorage.removeItem("gws_usuario");
    window.dispatchEvent(new Event("gws:sesion-expirada"));
  }

  if (!respuesta.ok) {
    let error: { message?: string } = {};
    try {
      const cuerpo = await respuesta.text();
      if (cuerpo.trim()) error = JSON.parse(cuerpo) as { message?: string };
    } catch {
      /* respuesta sin JSON */
    }
    throw new Error(error.message ?? `Error ${respuesta.status}`);
  }

  if (respuesta.status === 204) return undefined as T;
  const cuerpo = await respuesta.text();
  if (!cuerpo.trim()) return undefined as T;
  return JSON.parse(cuerpo) as T;
}
