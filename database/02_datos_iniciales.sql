-- =====================================================================
-- Gal Work Space - 02_datos_iniciales.sql
-- Datos ficticios de prueba para tareas, eventos y mensajes.
--
-- Requisitos:
--   * Ejecutar despues de crear el esquema y de ejecutar 01_datos_iniciales.sql.
--   * Los IDs referenciados corresponden a los 30 usuarios/empleados y
--     34 grupos definidos en 01_datos_iniciales.sql.
--   * Ejecutar una sola vez sobre estas tablas vacias.
--   * No se insertan datos en fichajes, cuadrantes, turnos ni historial_turnos.
-- =====================================================================

BEGIN;

-- ---------------------------------------------------------------------
-- 1. TAREAS
-- id_usuario_creador referencia usuarios(id).
-- Las tareas se dejan pendientes: estado=FALSE y campos de completacion NULL.
-- ---------------------------------------------------------------------
INSERT INTO tareas
    (id, titulo, descripcion, id_usuario_creador, importancia, estado,
     id_empleado_completador, fecha_completada)
VALUES
    (1, 'Revisar stock de frigorificos',
     'Comprobar las unidades disponibles, modelos y referencias de frigorificos antes del fin de semana.',
     1, 'importante', FALSE, NULL, NULL),
    (2, 'Preparar escaparate de lavadoras',
     'Actualizar el escaparate con los modelos de lavadoras en promocion y sus etiquetas de precio.',
     3, 'medio', FALSE, NULL, NULL),
    (3, 'Verificar entrega de lavavajillas',
     'Confirmar con el proveedor la fecha de llegada del pedido de lavavajillas y revisar el albaran al recibirlo.',
     2, 'importante', FALSE, NULL, NULL),
    (4, 'Actualizar precios de pequenos aparatos',
     'Revisar los precios de cafeteras, tostadoras y batidoras segun la lista vigente del proveedor.',
     1, 'medio', FALSE, NULL, NULL),
    (5, 'Ordenar zona de almacen',
     'Separar los productos recibidos por categoria y dejar libres los pasillos de acceso y salida.',
     2, 'importante', FALSE, NULL, NULL),
    (6, 'Comprobar productos de exposicion',
     'Revisar que los electrodomesticos de exposicion esten limpios, conectados de forma segura y con etiquetas visibles.',
     4, 'medio', FALSE, NULL, NULL),
    (7, 'Preparar listado de pedidos pendientes',
     'Crear un listado actualizado de pedidos de clientes que todavia no se han entregado.',
     1, 'importante', FALSE, NULL, NULL),
    (8, 'Revisar incidencias de garantia',
     'Reunir la documentacion de las incidencias de garantia abiertas y comprobar el estado de cada caso.',
     2, 'medio', FALSE, NULL, NULL),
    (9, 'Etiquetar pequenos electrodomesticos',
     'Colocar etiquetas de precio legibles en cafeteras, planchas y aspiradores de la zona de ventas.',
     5, 'bajo', FALSE, NULL, NULL),
    (10, 'Preparar recepcion de mercancia',
     'Reservar espacio en el almacen y preparar la zona de descarga para la entrega programada.',
     2, 'importante', FALSE, NULL, NULL),
    (11, 'Revisar caja y terminal de pago',
     'Comprobar el funcionamiento del terminal de pago y comunicar cualquier diferencia detectada al cierre.',
     1, 'urgente', FALSE, NULL, NULL),
    (12, 'Actualizar catalogo de ofertas',
     'Verificar que los productos anunciados en las ofertas tengan precio actualizado y disponibilidad confirmada.',
     3, 'medio', FALSE, NULL, NULL);

-- Receptores individuales de las tareas.
INSERT INTO tarea_receptor (id, id_tarea, id_empleado) VALUES
    (1, 1, 27),
    (2, 1, 28),
    (3, 2, 3),
    (4, 2, 4),
    (5, 3, 29),
    (6, 3, 30),
    (7, 4, 5),
    (8, 4, 6),
    (9, 5, 27),
    (10, 5, 28),
    (11, 6, 7),
    (12, 6, 8),
    (13, 7, 1),
    (14, 7, 2),
    (15, 8, 9),
    (16, 8, 10),
    (17, 9, 11),
    (18, 9, 12),
    (19, 10, 29),
    (20, 10, 30),
    (21, 11, 1),
    (22, 11, 2),
    (23, 12, 13),
    (24, 12, 14);

-- Asignacion por grupos: general o departamento, segun el ambito de la tarea.
INSERT INTO grupo_tarea (id, id_tarea, id_grupo) VALUES
    (1, 1, 34),
    (2, 2, 33),
    (3, 3, 34),
    (4, 4, 33),
    (5, 5, 34),
    (6, 6, 33),
    (7, 7, 32),
    (8, 8, 32),
    (9, 9, 33),
    (10, 10, 34),
    (11, 11, 32),
    (12, 12, 33);

-- ---------------------------------------------------------------------
-- 2. EVENTOS
-- Fechas futuras de ejemplo, en la zona horaria de la sesion PostgreSQL.
-- ---------------------------------------------------------------------
INSERT INTO eventos
    (id, descripcion_fecha_evento, fecha_limite, titulo, descripcion, id_usuario_creador)
VALUES
    (1, '25 y 26 proximo mes',
     TIMESTAMPTZ '2026-10-16 09:00:00+02',
     'Dia sin ive',
     'Recordatorio: Empieza el dia sin iva.',
     2),
    (2, '24 Diciembre',
     TIMESTAMPTZ '2026-10-19 08:30:00+02',
     'Visita Papa Noel',
     'Recordatorio: Quien quiera puede venir disfrazado.',
     1),
    (3, '1 y 2 de Diciembre',
     TIMESTAMPTZ '2026-10-21 10:00:00+02',
     'Inventario',
     'Horario especial para todos.',
     1),
    (4, '24 de Octubre',
     TIMESTAMPTZ '2026-10-23 09:30:00+02',
     'Fiesta para todos!',
     'No venid a trabajar.',
     2),
    (5, '13 y 14 de Noviembre',
     TIMESTAMPTZ '2026-10-26 08:45:00+01',
     'Black Friday',
     'Se recuerda que los horarios se modificarán.',
     1),
    (6, '23 De Enero',
     TIMESTAMPTZ '2026-10-28 09:00:00+01',
     'Fiesta para todos!',
     'No venid a trabajar.',
     2);

INSERT INTO grupo_evento (id, id_evento, id_grupo) VALUES
    (1, 1, 34),
    (2, 2, 33),
    (3, 3, 33),
    (4, 4, 34),
    (5, 5, 33),
    (6, 6, 32);

-- ---------------------------------------------------------------------
-- 3. MENSAJES / AVISOS
-- ---------------------------------------------------------------------
INSERT INTO mensajes (id, titulo, descripcion, id_usuario_creador, importancia) VALUES
    (1, 'Cambio temporal de zona de descarga',
     'Durante la recepcion del proximo pedido, mantener despejada la entrada lateral y utilizar la zona de descarga indicada por el responsable de almacen.',
     2, 'importante'),
    (2, 'Promocion de frigorificos',
     'La promocion de frigorificos comienza esta semana. Confirmad el precio en el sistema antes de informar al cliente y no prometais disponibilidad sin comprobar existencias.',
     1, 'importante'),
    (3, 'Etiquetas de precio visibles',
     'Todos los productos expuestos deben tener una etiqueta de precio visible y actualizada. Retirad las etiquetas antiguas al colocar las nuevas.',
     3, 'medio'),
    (4, 'Procedimiento para productos danados',
     'Si se detecta un electrodomestico o embalaje danado, separad la unidad, haced constar la incidencia en la recepcion y avisad al responsable antes de moverla a la zona de venta.',
     2, 'importante'),
    (5, 'Terminal de pago',
     'Se ha programado una comprobacion del terminal de pago. Si aparece un error o una operacion queda pendiente, no repitais el cobro sin verificar antes el estado de la transaccion.',
     1, 'urgente'),
    (6, 'Limpieza de productos de exposicion',
     'Antes de abrir la tienda, comprobad que los electrodomesticos de exposicion esten limpios, sin cables sueltos y con la informacion comercial colocada correctamente.',
     4, 'bajo'),
    (7, 'Pedidos pendientes de entrega',
     'Revisad el estado de los pedidos pendientes y avisad al equipo de ventas si falta mercancia o si la fecha de entrega comunicada al cliente necesita actualizarse.',
     2, 'medio'),
    (8, 'Documentacion de garantias',
     'Conservad juntos el justificante de compra, la referencia del producto y la descripcion de la incidencia para agilizar la tramitacion de las garantias.',
     1, 'medio'),
    (9, 'Pasillos del almacen despejados',
     'No dejeis cajas ni electrodomesticos en los pasillos. Mantened libres las rutas de paso y las salidas de emergencia durante toda la jornada.',
     2, 'urgente'),
    (10, 'Actualizacion de ofertas',
     'Antes de anunciar una oferta, verificad que el precio y las fechas de vigencia coincidan con la informacion autorizada y que las condiciones se expliquen con claridad.',
     3, 'medio');

-- Mensajes dirigidos a grupos.
INSERT INTO grupo_mensaje (id, id_mensaje, id_grupo) VALUES
    (1, 1, 34),
    (2, 2, 33),
    (3, 3, 33),
    (4, 4, 34),
    (5, 5, 32),
    (6, 6, 33),
    (7, 7, 33),
    (8, 8, 32),
    (9, 9, 34),
    (10, 10, 33);

-- Mensajes dirigidos a empleados concretos.
-- Se dejan fecha_lectura a NULL porque son avisos todavia no leidos.
INSERT INTO mensaje_receptor (id, id_mensaje, id_empleado, fecha_lectura) VALUES
    (1, 1, 27, NULL),
    (2, 1, 28, NULL),
    (3, 2, 3, NULL),
    (4, 2, 4, NULL),
    (5, 4, 29, NULL),
    (6, 4, 30, NULL),
    (7, 5, 1, NULL),
    (8, 5, 2, NULL),
    (9, 6, 7, NULL),
    (10, 6, 8, NULL),
    (11, 7, 9, NULL),
    (12, 7, 10, NULL),
    (13, 8, 1, NULL),
    (14, 8, 2, NULL),
    (15, 9, 27, NULL),
    (16, 9, 28, NULL),
    (17, 10, 13, NULL),
    (18, 10, 14, NULL);

-- ---------------------------------------------------------------------
-- 4. AJUSTAR SECUENCIAS DE LAS TABLAS EN LAS QUE SE INSERTARON IDs
-- ---------------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('tareas', 'id'), (SELECT MAX(id) FROM tareas));
SELECT setval(pg_get_serial_sequence('tarea_receptor', 'id'), (SELECT MAX(id) FROM tarea_receptor));
SELECT setval(pg_get_serial_sequence('grupo_tarea', 'id'), (SELECT MAX(id) FROM grupo_tarea));
SELECT setval(pg_get_serial_sequence('eventos', 'id'), (SELECT MAX(id) FROM eventos));
SELECT setval(pg_get_serial_sequence('grupo_evento', 'id'), (SELECT MAX(id) FROM grupo_evento));
SELECT setval(pg_get_serial_sequence('mensajes', 'id'), (SELECT MAX(id) FROM mensajes));
SELECT setval(pg_get_serial_sequence('grupo_mensaje', 'id'), (SELECT MAX(id) FROM grupo_mensaje));
SELECT setval(pg_get_serial_sequence('mensaje_receptor', 'id'), (SELECT MAX(id) FROM mensaje_receptor));

COMMIT;

-- FIN: 02_datos_iniciales.sql
