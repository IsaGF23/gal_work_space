package es.galworkspace.backend.dto.contenidos;

public record TareaResponseDTO(
    Integer id, 
    String titulo, 
    String descripcion, 
    String importancia, 
    boolean estado,
    Integer creadorId, 
    String creador, 
    String fechaCreacion, 
    Integer completadorId, 
    String fechaCompletada) {
}