import type { Destinatarios, Empleado, Evento, Grupo, Mensaje, Tarea, UsuarioActivo, UsuarioSesion } from '../types'

const API = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'
const token = () => localStorage.getItem('gws_token')

async function petición<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
  const respuesta = await fetch(`${API}${ruta}`, { ...opciones, headers: { 'Content-Type': 'application/json', ...(token() ? { Authorization: `Bearer ${token()}` } : {}), ...(opciones.headers ?? {}) } })
  if (!respuesta.ok) { let error: { message?: string } = {}; try { error = await respuesta.json() } catch { /* respuesta sin JSON */ }; throw new Error(error.message ?? `Error ${respuesta.status}`) }
  if (respuesta.status === 204) return undefined as T
  return respuesta.json() as Promise<T>
}

export const api = {
  login: (email_acceso: string, password: string) => petición<UsuarioSesion>('/auth/login', { method: 'POST', body: JSON.stringify({ email_acceso, password }) }),
  usuarioActivo: () => petición<UsuarioActivo>('/auth/usuario-activo'),
  mensajes: () => petición<Mensaje[]>('/mensajes'),
  crearMensaje: (datos: object) => petición<Mensaje>('/mensajes', { method: 'POST', body: JSON.stringify(datos) }),
  borrarMensaje: (id: number) => petición<void>(`/mensajes/${id}`, { method: 'DELETE' }),
  leerMensaje: (id: number) => petición<void>(`/mensajes/${id}/leido`, { method: 'PATCH' }),
  tareas: () => petición<Tarea[]>('/tareas'),
  crearTarea: (datos: object) => petición<Tarea>('/tareas', { method: 'POST', body: JSON.stringify(datos) }),
  borrarTarea: (id: number) => petición<void>(`/tareas/${id}`, { method: 'DELETE' }),
  completarTarea: (id: number) => petición<Tarea>(`/tareas/${id}/completar`, { method: 'PATCH' }),
  eventos: () => petición<Evento[]>('/eventos'),
  crearEvento: (datos: object) => petición<Evento>('/eventos', { method: 'POST', body: JSON.stringify(datos) }),
  borrarEvento: (id: number) => petición<void>(`/eventos/${id}`, { method: 'DELETE' }),
  empleados: () => petición<Empleado[]>('/empleados'),
  crearEmpleado: (datos: object) => petición<Empleado>('/empleados', { method: 'POST', body: JSON.stringify(datos) }),
  cambiarEstadoEmpleado: (id: number, estado: string) => petición<void>(`/empleados/${id}/estado`, { method: 'PATCH', body: JSON.stringify({ estado }) }),
  grupos: () => petición<Grupo[]>('/grupos'),
  crearGrupo: (datos: object) => petición<Grupo>('/grupos', { method: 'POST', body: JSON.stringify(datos) }),
  borrarGrupo: (id: number) => petición<void>(`/grupos/${id}`, { method: 'DELETE' }),
}

export const destinatariosVacios = (): Destinatarios => ({ paraGeneral: false, gruposDepartamento: [], empleados: [] })
