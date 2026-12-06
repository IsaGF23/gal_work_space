package es.galworkspace.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;


/**
 * Configuracion de carpeta donde se guardan las imagenes
 */
@Configuration
public class RecursosWebConfig implements WebMvcConfigurer {

    private final String directorioSubidas;

    public RecursosWebConfig(@Value("${app.uploads.dir:uploads}") String directorioSubidas) {
        this.directorioSubidas = directorioSubidas;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String ubicacion = Paths.get(directorioSubidas, "images").toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/images/**")
                .addResourceLocations(ubicacion);
    }
}
