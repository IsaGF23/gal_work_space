package es.galworkspace.backend.config;

import es.galworkspace.backend.model.Grupo;
import es.galworkspace.backend.model.TipoGrupo;
import es.galworkspace.backend.repository.GrupoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final GrupoRepository grupoRepository;

    // Crea el grupo "General".
    @Bean
    public CommandLineRunner initGrupoGeneral() {
        return args -> {
            if (grupoRepository.findByTipo(TipoGrupo.general).isEmpty()) {
                Grupo grupo = Grupo.builder()
                        .nombreGrupo("Grupo general")
                        .refGrupo("gr_general")
                        .tipo(TipoGrupo.general)
                        .build();

                grupoRepository.save(grupo);
            }
        };
    }
}
