package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.empleados.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
class ContactosController {

    private final PersonaRepository personaRepo;
    private final TelefonoRepository telefonoRepo;
    private final EmailRepository emailRepo;

    // TELÉFONOS

    @GetMapping("/personas/{id}/telefonos")
    public List<TelefonoResponseDTO> listarTelefonos(@PathVariable Integer id) {
        persona(id);

        return telefonoRepo.findByPersonaId(id)
                .stream()
                .map(telefono -> new TelefonoResponseDTO(telefono.getId(), id, telefono.getNumero()))
                .toList();
    }

    @PostMapping("/personas/{id}/telefonos")
    public TelefonoResponseDTO createTelefono(@PathVariable Integer id, @Valid @RequestBody ContactoDTO dto) {

        Telefono telefono = new Telefono();

        telefono.setPersona(persona(id));
        telefono.setNumero(dto.valor());

        telefonoRepo.save(telefono);

        return new TelefonoResponseDTO(telefono.getId(),  id, telefono.getNumero());
    }

    @PutMapping("/telefonos/{id}")
    public TelefonoResponseDTO updateTelefono(@PathVariable Integer id, @Valid @RequestBody ContactoDTO dto) {

        Telefono telefono = telefonoRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Teléfono no encontrado."));

        telefono.setNumero(dto.valor());
        telefonoRepo.save(telefono);

        return new TelefonoResponseDTO(telefono.getId(), telefono.getPersona().getId(), telefono.getNumero());
    }

    @DeleteMapping("/telefonos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTelefono(@PathVariable Integer id) {
        Telefono telefono = telefonoRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Teléfono no encontrado."));

        telefonoRepo.delete(telefono);
    }

    // EMAILS

    @GetMapping("/personas/{id}/emails")
    public List<EmailResponseDTO> listarEmails(@PathVariable Integer id) {
        persona(id);

        return emailRepo.findByPersonaId(id)
                .stream()
                .map(email -> new EmailResponseDTO(email.getId(), id,  email.getEmail()))
                .toList();
    }

    @PostMapping("/personas/{id}/emails")
    public EmailResponseDTO createEmail(@PathVariable Integer id, @Valid @RequestBody ContactoDTO dto) {

        Email email = new Email();
        email.setPersona(persona(id));
        email.setEmail(dto.valor());

        emailRepo.save(email);

        return new EmailResponseDTO(email.getId(), id, email.getEmail());
    }

    @PutMapping("/emails/{id}")
    public EmailResponseDTO updateEmail(@PathVariable Integer id, @Valid @RequestBody ContactoDTO dto) {

        Email email = emailRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Email no encontrado."));

        email.setEmail(dto.valor());
        emailRepo.save(email);

        return new EmailResponseDTO(email.getId(), email.getPersona().getId(), email.getEmail());
    }

    @DeleteMapping("/emails/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmail(@PathVariable Integer id) {
        Email email = emailRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Email no encontrado."));

        emailRepo.delete(email);
    }

    private Persona persona(Integer id) {
        return personaRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Persona no encontrada."));
    }
}
