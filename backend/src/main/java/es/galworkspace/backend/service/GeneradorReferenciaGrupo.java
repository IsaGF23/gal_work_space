package es.galworkspace.backend.service;

import java.text.Normalizer;
import java.util.Locale;

// Genera referencias para los grupos a partir de su nombre.
final class GeneradorReferenciaGrupo {
    
    // Impide crear instancias de esta clase de utilidad.
    private GeneradorReferenciaGrupo() {
    }

    static String fromName(String name) {
        String base = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return "gr_" + base;
    }
}