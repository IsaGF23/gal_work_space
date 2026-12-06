import type { ReactNode } from "react";

interface Props {
  titulo: string;
  icono: string;
  color: string;
  onClick: () => void;
  children?: ReactNode;
}


//Componente: botones del menu principal
export function TarjetaContenido({
  titulo,
  icono,
  color,
  onClick,
  children,
}: Props) {
  return (
    <button className={`tarjeta-inicio ${color}`} onClick={onClick}>
      <i className={`bi ${icono}`} />
      <strong>{titulo}</strong>
      {children}
    </button>
  );
}
