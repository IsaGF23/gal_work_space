package es.galworkspace.backend.config;

import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.GrupoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StartupConfig {
    @Bean
    CommandLineRunner ensureGeneral(GrupoRepository r) {
        return args -> {
            if (r.findByTipo(TipoGrupo.general).isEmpty()) {
                Grupo g = new Grupo();
                g.setNombreGrupo("gr_general");
                g.setDescripcionGrupo("Grupo general de toda la plantilla.");
                g.setTipo(TipoGrupo.general);
                r.save(g);
            }
        };
    }
}
