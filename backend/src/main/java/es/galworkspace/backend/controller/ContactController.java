package es.galworkspace.backend.controller;

import es.galworkspace.backend.dto.empleados.*;
import es.galworkspace.backend.exception.ApiException;
import es.galworkspace.backend.model.*;
import es.galworkspace.backend.repository.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
class ContactController {
    final PersonaRepository p;
    final TelefonoRepository t;
    final EmailRepository e;

    ContactController(PersonaRepository p, TelefonoRepository t, EmailRepository e) {
        this.p = p;
        this.t = t;
        this.e = e;
    }

    @GetMapping("/api/personas/{id}/telefonos")
    List<TelefonoResponseDTO> phones(@PathVariable Integer id) {
        persona(id);
        return t.findByPersonaId(id).stream().map(x -> new TelefonoResponseDTO(x.getId(), id, x.getNumero())).toList();
    }

    @PostMapping("/api/personas/{id}/telefonos")
    TelefonoResponseDTO addPhone(@PathVariable Integer id, @Valid @RequestBody ContactoDTO d) {
        Telefono x = new Telefono();
        x.setPersona(persona(id));
        x.setNumero(d.valor());
        t.save(x);
        return new TelefonoResponseDTO(x.getId(), id, x.getNumero());
    }

    @PutMapping("/api/telefonos/{id}")
    TelefonoResponseDTO putPhone(@PathVariable Integer id, @Valid @RequestBody ContactoDTO d) {
        Telefono x = t.findById(id).orElseThrow(() -> ApiException.notFound("Teléfono no encontrado."));
        x.setNumero(d.valor());
        return new TelefonoResponseDTO(x.getId(), x.getPersona().getId(), x.getNumero());
    }

    @DeleteMapping("/api/telefonos/{id}")
    void deletePhone(@PathVariable Integer id) {
        if (!t.existsById(id))
            throw ApiException.notFound("Teléfono no encontrado.");
        t.deleteById(id);
    }

    @GetMapping("/api/personas/{id}/emails")
    List<EmailResponseDTO> emails(@PathVariable Integer id) {
        persona(id);
        return e.findByPersonaId(id).stream().map(x -> new EmailResponseDTO(x.getId(), id, x.getEmail())).toList();
    }

    @PostMapping("/api/personas/{id}/emails")
    EmailResponseDTO addEmail(@PathVariable Integer id, @Valid @RequestBody ContactoDTO d) {
        Email x = new Email();
        x.setPersona(persona(id));
        x.setEmail(d.valor());
        e.save(x);
        return new EmailResponseDTO(x.getId(), id, x.getEmail());
    }

    @PutMapping("/api/emails/{id}")
    EmailResponseDTO putEmail(@PathVariable Integer id, @Valid @RequestBody ContactoDTO d) {
        Email x = e.findById(id).orElseThrow(() -> ApiException.notFound("Email no encontrado."));
        x.setEmail(d.valor());
        return new EmailResponseDTO(x.getId(), x.getPersona().getId(), x.getEmail());
    }

    @DeleteMapping("/api/emails/{id}")
    void deleteEmail(@PathVariable Integer id) {
        if (!e.existsById(id))
            throw ApiException.notFound("Email no encontrado.");
        e.deleteById(id);
    }

    Persona persona(Integer id) {
        return p.findById(id).orElseThrow(() -> ApiException.notFound("Persona no encontrada."));
    }
}
