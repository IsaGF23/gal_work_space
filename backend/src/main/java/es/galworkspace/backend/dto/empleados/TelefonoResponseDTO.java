package es.galworkspace.backend.dto.empleados;

    public record TelefonoResponseDTO(
        Integer id, 
        Integer personaId, 
        String numero) {
    }

