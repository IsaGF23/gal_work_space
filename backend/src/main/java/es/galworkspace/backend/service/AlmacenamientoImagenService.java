package es.galworkspace.backend.service;

import es.galworkspace.backend.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AlmacenamientoImagenService {

    private static final long TAMANO_MAXIMO = 5 * 1024 * 1024;
    private static final Pattern NOMBRE_EMPLEADO = Pattern.compile("empleado_(\\d+)\\.jpg");

    private final Path directorioEmpleados;

    public AlmacenamientoImagenService(@Value("${app.uploads.dir:uploads}") String directorioSubidas) {
        this.directorioEmpleados = Paths.get(directorioSubidas, "images", "empleados");
    }

    public String guardarFotografia(MultipartFile fotografia) {
        validar(fotografia);

        try {
            Files.createDirectories(directorioEmpleados);
            int numero = siguienteNumeroDisponible();
            String nombre = "empleado_%02d.jpg".formatted(numero);
            Path destino = directorioEmpleados.resolve(nombre).normalize();
            try (var entrada = fotografia.getInputStream();
                 var salida = Files.newOutputStream(destino, StandardOpenOption.CREATE_NEW)) {
                entrada.transferTo(salida);
            }
            return "/images/empleados/" + nombre;
        } catch (IOException e) {
            throw ApiException.bad("No se ha podido guardar la fotografía.");
        }
    }

    public void borrarFotografia(String ruta) {
        if (ruta == null || !ruta.startsWith("/images/empleados/")) return;

        try {
            Path archivo = directorioEmpleados.resolve(Paths.get(ruta).getFileName()).normalize();
            if (archivo.startsWith(directorioEmpleados)) Files.deleteIfExists(archivo);
        } catch (IOException e) {
            throw ApiException.bad("No se ha podido eliminar la fotografía anterior.");
        }
    }

    private void validar(MultipartFile fotografia) {
        if (fotografia == null || fotografia.isEmpty()) {
            throw ApiException.bad("La fotografía no puede estar vacía.");
        }
        if (fotografia.getSize() > TAMANO_MAXIMO) {
            throw ApiException.bad("La fotografía no puede superar los 5 MB.");
        }
        if (!"image/jpeg".equalsIgnoreCase(fotografia.getContentType())) {
            throw ApiException.bad("La fotografía debe estar en formato JPG.");
        }
    }

    private int siguienteNumeroDisponible() throws IOException {
        int numero = 1;
        try (var archivos = Files.list(directorioEmpleados)) {
            Set<Integer> usados = archivos
                    .map(path -> path.getFileName().toString())
                    .map(NOMBRE_EMPLEADO::matcher)
                    .filter(Matcher::matches)
                    .mapToInt(matcher -> Integer.parseInt(matcher.group(1)))
                    .boxed()
                    .collect(Collectors.toSet());
            while (usados.contains(numero)) numero++;
        }
        return numero;
    }
}
