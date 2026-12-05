-- ============================================================
-- Trigger para actualizar update_date en cada UPDATE
-- PostgreSQL 17
-- ============================================================

BEGIN;

-- 1. Función genérica que actualiza el campo update_date
CREATE OR REPLACE FUNCTION set_update_date()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.update_date := CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$;

-- 2. Triggers para cada tabla que tiene columna update_date

-- 2.1 PERSONAS
DROP TRIGGER IF EXISTS trg_set_update_date_personas ON personas;
CREATE TRIGGER trg_set_update_date_personas
BEFORE UPDATE ON personas
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.2 EMPLEADOS
DROP TRIGGER IF EXISTS trg_set_update_date_empleados ON empleados;
CREATE TRIGGER trg_set_update_date_empleados
BEFORE UPDATE ON empleados
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.3 USUARIOS
DROP TRIGGER IF EXISTS trg_set_update_date_usuarios ON usuarios;
CREATE TRIGGER trg_set_update_date_usuarios
BEFORE UPDATE ON usuarios
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.4 TELEFONOS
DROP TRIGGER IF EXISTS trg_set_update_date_telefonos ON telefonos;
CREATE TRIGGER trg_set_update_date_telefonos
BEFORE UPDATE ON telefonos
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.5 EMAIL
DROP TRIGGER IF EXISTS trg_set_update_date_email ON email;
CREATE TRIGGER trg_set_update_date_email
BEFORE UPDATE ON email
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.6 GRUPOS
DROP TRIGGER IF EXISTS trg_set_update_date_grupos ON grupos;
CREATE TRIGGER trg_set_update_date_grupos
BEFORE UPDATE ON grupos
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.7 EMPLEADO_GRUPO
DROP TRIGGER IF EXISTS trg_set_update_date_empleado_grupo ON empleado_grupo;
CREATE TRIGGER trg_set_update_date_empleado_grupo
BEFORE UPDATE ON empleado_grupo
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.8 TAREAS
DROP TRIGGER IF EXISTS trg_set_update_date_tareas ON tareas;
CREATE TRIGGER trg_set_update_date_tareas
BEFORE UPDATE ON tareas
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.9 GRUPO_TAREA
DROP TRIGGER IF EXISTS trg_set_update_date_grupo_tarea ON grupo_tarea;
CREATE TRIGGER trg_set_update_date_grupo_tarea
BEFORE UPDATE ON grupo_tarea
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.10 TAREA_RECEPTOR
DROP TRIGGER IF EXISTS trg_set_update_date_tarea_receptor ON tarea_receptor;
CREATE TRIGGER trg_set_update_date_tarea_receptor
BEFORE UPDATE ON tarea_receptor
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.11 MENSAJES
DROP TRIGGER IF EXISTS trg_set_update_date_mensajes ON mensajes;
CREATE TRIGGER trg_set_update_date_mensajes
BEFORE UPDATE ON mensajes
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.12 GRUPO_MENSAJE
DROP TRIGGER IF EXISTS trg_set_update_date_grupo_mensaje ON grupo_mensaje;
CREATE TRIGGER trg_set_update_date_grupo_mensaje
BEFORE UPDATE ON grupo_mensaje
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.13 MENSAJE_RECEPTOR
DROP TRIGGER IF EXISTS trg_set_update_date_mensaje_receptor ON mensaje_receptor;
CREATE TRIGGER trg_set_update_date_mensaje_receptor
BEFORE UPDATE ON mensaje_receptor
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.14 EVENTOS
DROP TRIGGER IF EXISTS trg_set_update_date_eventos ON eventos;
CREATE TRIGGER trg_set_update_date_eventos
BEFORE UPDATE ON eventos
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.15 GRUPO_EVENTO
DROP TRIGGER IF EXISTS trg_set_update_date_grupo_evento ON grupo_evento;
CREATE TRIGGER trg_set_update_date_grupo_evento
BEFORE UPDATE ON grupo_evento
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.16 FICHAJES
DROP TRIGGER IF EXISTS trg_set_update_date_fichajes ON fichajes;
CREATE TRIGGER trg_set_update_date_fichajes
BEFORE UPDATE ON fichajes
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.17 CUADRANTES
DROP TRIGGER IF EXISTS trg_set_update_date_cuadrantes ON cuadrantes;
CREATE TRIGGER trg_set_update_date_cuadrantes
BEFORE UPDATE ON cuadrantes
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.18 TURNOS
DROP TRIGGER IF EXISTS trg_set_update_date_turnos ON turnos;
CREATE TRIGGER trg_set_update_date_turnos
BEFORE UPDATE ON turnos
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

-- 2.19 HISTORIAL_TURNOS
DROP TRIGGER IF EXISTS trg_set_update_date_historial_turnos ON historial_turnos;
CREATE TRIGGER trg_set_update_date_historial_turnos
BEFORE UPDATE ON historial_turnos
FOR EACH ROW
EXECUTE FUNCTION set_update_date();

COMMIT;