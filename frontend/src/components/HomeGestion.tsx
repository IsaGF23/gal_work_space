import { TarjetaContenido } from "./TarjetaContenido";

interface Props {
  cambiarVista: (vista: "empleados" | "grupos") => void;
  avisar: (mensaje: string) => void;
}


//Componente: seccion gestion
export function HomeGestion({ cambiarVista, avisar }: Props) {
  return (
    <section className="inicio gestion-inicio">
      <TarjetaContenido
        titulo="EMPLEADOS"
        icono="bi-people-fill"
        color="lila"
        onClick={() => cambiarVista("empleados")}
      />
      <TarjetaContenido
        titulo="GRUPOS"
        icono="bi-diagram-3-fill"
        color="lila"
        onClick={() => cambiarVista("grupos")}
      />
      <TarjetaContenido
        titulo="CUADRANTE"
        icono="bi-calendar3"
        color="gris"
        onClick={() =>
          avisar("El Cuadrante se desarrollerá en la futura versión de GWS.")
        }
      />
      <TarjetaContenido
        titulo="CLIENTES"
        icono="bi-building"
        color="gris"
        onClick={() =>
          avisar(
            "La sección clientes se desarrollerá en la futura versión de GWS.",
          )
        }
      />
    </section>
  );
}
