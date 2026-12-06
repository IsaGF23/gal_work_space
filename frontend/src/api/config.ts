// Centraliza la URL base utilizada por todas las peticiones a la API.
// Usado por http.ts y AvatarEmpleado.tsx
export const API_BASE_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080/api";
