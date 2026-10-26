package es.galworkspace.backend.dto.contenidos;

public record MensajeResponseDTO(
    Integer id, 
    String titulo, 
    String descripcion, 
    String importancia,
    Integer creadorId, 
    String creador, 
    String fechaCreacion, 
    Boolean leido) {
}