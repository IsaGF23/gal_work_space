export type Rol = "admin" | "user";
export type Importancia = "urgente" | "importante" | "medio" | "bajo";
export type EstadoEmpleado = "activo" | "baja" | "vacaciones";

//Interface que se relacionan con los DTOs de respuestas que llegan desde el backend
export interface UsuarioSesion {
  token: string;
  usuarioId: number;
  username: string;
  rol: Rol;
  empleadoId: number;
  nombreCompleto: string;
  departamento?: string;
}
export interface UsuarioActivo {
  usuarioId: number;
  username: string;
  rol: Rol;
  empleadoId: number;
  nombreCompleto: string;
}
export interface Destinatarios {
  paraGeneral: boolean;
  gruposDepartamento: number[];
  empleados: number[];
}
export interface MensajeDatos {
  titulo: string;
  descripcion: string;
  importancia: Importancia;
  destinatarios: Destinatarios;
}
export interface TareaDatos {
  titulo: string;
  descripcion: string;
  importancia: Importancia;
  destinatarios: Destinatarios;
}
export interface EventoDatos {
  descripcion_fecha_evento: string;
  fecha_limite: string;
  titulo: string;
  descripcion: string;
  destinatarios: Destinatarios;
}
export interface Mensaje {
  id: number;
  titulo: string;
  descripcion: string;
  importancia: Importancia;
  creadorId: number;
  creador: string;
  fechaCreacion: string;
  leido: boolean | null;
  todosLeidos: boolean;
}
export interface Tarea {
  id: number;
  titulo: string;
  descripcion: string;
  importancia: Importancia;
  estado: boolean;
  creadorId: number;
  creador: string;
  fechaCreacion: string;
  completadorId: number | null;
  fechaCompletada: string | null;
}
export interface Evento {
  id: number;
  descripcionFechaEvento: string | null;
  fechaLimite: string;
  titulo: string;
  descripcion: string;
  creadorId: number;
  creador: string;
  fechaCreacion: string;
}
export interface Grupo {
  id: number;
  refGrupo: string;
  nombre: string;
  tipo: string;
  empleados: number[];
}
export interface Empleado {
  id: number;
  personaId: number;
  nombre: string;
  apellido1: string;
  apellido2: string | null;
  docIdentificacion: string;
  direccion: string;
  fechaAlta: string;
  estado: EstadoEmpleado;
  sueldo: number;
  foto: string | null;
  usuarioId: number;
  username: string;
  emailAcceso: string;
  rol: Rol;
  telefonos: string[];
  emails: string[];
  grupos: number[];
}
export interface ErrorApi {
  status?: number;
  message?: string;
  error?: string;
}
