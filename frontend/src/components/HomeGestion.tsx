import { TarjetaContenido } from './TarjetaContenido'

interface Props { cambiarVista: (vista: 'empleados' | 'grupos') => void; avisar: (mensaje: string) => void }

export function HomeGestion({ cambiarVista, avisar }: Props) {
  return <section className="inicio gestion-inicio">
    <TarjetaContenido titulo="EMPLEADOS" icono="bi-people-fill" color="lila" onClick={() => cambiarVista('empleados')} />
    <TarjetaContenido titulo="GRUPOS" icono="bi-diagram-3-fill" color="lila" onClick={() => cambiarVista('grupos')} />
    <TarjetaContenido titulo="CUADRANTE" icono="bi-calendar3" color="gris" onClick={() => avisar('El cuadrante está fuera del alcance de la versión v1.')} />
    <TarjetaContenido titulo="CLIENTES" icono="bi-building" color="gris" onClick={() => avisar('La gestión de clientes está fuera del alcance de la versión v1.')} />
  </section>
}
