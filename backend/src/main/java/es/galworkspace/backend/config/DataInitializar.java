package es.galworkspace.backend.config;

import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.GrupoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializar {
    @Bean
    CommandLineRunner ensureGeneral(GrupoRepository r) {
        return args -> {
            if (r.findByTipo(TipoGrupo.general).isEmpty()) {
                Grupo g = new Grupo();
                g.setNombreGrupo("Grupo general");
                g.setRefGrupo("gr_general");
                g.setTipo(TipoGrupo.general);
                r.save(g);
            }
        };
    }
}
