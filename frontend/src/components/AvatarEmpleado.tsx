import { useState } from "react";
import { API_BASE_URL } from "../api/config";

interface Props {
  foto: string | null;
  nombre: string;
  className?: string;
}

const origenApi = API_BASE_URL.replace(/\/api\/?$/, "");


//Componente: foto del empleado
export function AvatarEmpleado({ foto, nombre, className = "" }: Props) {
  const [rutaFallida, setRutaFallida] = useState<string | null>(null);
  const rutaFoto =
    foto?.startsWith("http://") || foto?.startsWith("https://")
      ? foto
      : foto
        ? `${origenApi}${foto.startsWith("/") ? foto : `/${foto}`}`
        : "";
  const mostrarImagen = Boolean(rutaFoto) && rutaFoto !== rutaFallida;

  return mostrarImagen ? (
    <img
      className={`avatar-empleado ${className}`}
      src={rutaFoto}
      alt={nombre}
      onError={() => setRutaFallida(rutaFoto)}
    />
  ) : (
    <span
      className={`avatar-empleado avatar-empleado-fallback ${className}`}
      aria-label={`Sin fotografía de ${nombre}`}
    >
      <i className="bi bi-person-fill" aria-hidden="true" />
    </span>
  );
}
