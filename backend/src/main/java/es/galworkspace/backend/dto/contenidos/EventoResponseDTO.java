package es.galworkspace.backend.dto.contenidos;

import java.time.OffsetDateTime;

public record EventoResponseDTO(
    Integer id, 
    String descripcionFechaEvento, 
    OffsetDateTime fechaLimite,
    String titulo, 
    String descripcion, 
    Integer creadorId, 
    String creador, 
    String fechaCreacion) {
}