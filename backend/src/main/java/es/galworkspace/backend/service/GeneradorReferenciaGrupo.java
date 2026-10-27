package es.galworkspace.backend.service;

import java.text.Normalizer;
import java.util.Locale;

final class GeneradorReferenciaGrupo {
    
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