package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.empleados.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
class ContactosController {

    private final PersonaRepository personaRepository;
    private final TelefonoRepository telefonoRepository;
    private final EmailRepository emailRepository;

    // TELÉFONOS

    @GetMapping("/api/personas/{id}/telefonos")
    public List<TelefonoResponseDTO> listarTelefonos(@PathVariable Integer id) {
        persona(id);

        return telefonoRepository.findByPersonaId(id)
                .stream()
                .map(telefono -> new TelefonoResponseDTO(
                        telefono.getId(),
                        id,
                        telefono.getNumero()
                ))
                .toList();
    }

    @PostMapping("/api/personas/{id}/telefonos")
    public TelefonoResponseDTO createTelefono(
            @PathVariable Integer id,
            @Valid @RequestBody ContactoDTO dto) {

        Telefono telefono = new Telefono();
        telefono.setPersona(persona(id));
        telefono.setNumero(dto.valor());

        telefonoRepository.save(telefono);

        return new TelefonoResponseDTO(
                telefono.getId(),
                id,
                telefono.getNumero()
        );
    }

    @PutMapping("/api/telefonos/{id}")
    public TelefonoResponseDTO updateTelefono(
            @PathVariable Integer id,
            @Valid @RequestBody ContactoDTO dto) {

        Telefono telefono = telefonoRepository.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound("Teléfono no encontrado."));

        telefono.setNumero(dto.valor());
        telefonoRepository.save(telefono);

        return new TelefonoResponseDTO(
                telefono.getId(),
                telefono.getPersona().getId(),
                telefono.getNumero()
        );
    }

    @DeleteMapping("/api/telefonos/{id}")
    public void deleteTelefono(@PathVariable Integer id) {
        Telefono telefono = telefonoRepository.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound("Teléfono no encontrado."));

        telefonoRepository.delete(telefono);
    }

    // EMAILS

    @GetMapping("/api/personas/{id}/emails")
    public List<EmailResponseDTO> listarEmails(@PathVariable Integer id) {
        persona(id);

        return emailRepository.findByPersonaId(id)
                .stream()
                .map(email -> new EmailResponseDTO(
                        email.getId(),
                        id,
                        email.getEmail()
                ))
                .toList();
    }

    @PostMapping("/api/personas/{id}/emails")
    public EmailResponseDTO createEmail(
            @PathVariable Integer id,
            @Valid @RequestBody ContactoDTO dto) {

        Email email = new Email();
        email.setPersona(persona(id));
        email.setEmail(dto.valor());

        emailRepository.save(email);

        return new EmailResponseDTO(
                email.getId(),
                id,
                email.getEmail()
        );
    }

    @PutMapping("/api/emails/{id}")
    public EmailResponseDTO updateEmail(
            @PathVariable Integer id,
            @Valid @RequestBody ContactoDTO dto) {

        Email email = emailRepository.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound("Email no encontrado."));

        email.setEmail(dto.valor());
        emailRepository.save(email);

        return new EmailResponseDTO(
                email.getId(),
                email.getPersona().getId(),
                email.getEmail()
        );
    }

    @DeleteMapping("/api/emails/{id}")
    public void deleteEmail(@PathVariable Integer id) {
        Email email = emailRepository.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound("Email no encontrado."));

        emailRepository.delete(email);
    }

    private Persona persona(Integer id) {
        return personaRepository.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound("Persona no encontrada."));
    }
}