
package br.com.sicapet.api.controller;
import org.springframework.security.core.Authentication;
import br.com.sicapet.api.dto.UsuarioRequest;
import br.com.sicapet.api.dto.UsuarioResponse;
import br.com.sicapet.api.service.UsuarioService;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.validation.Valid;
import br.com.sicapet.api.dto.UsuarioAtualizacaoRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(
            @Valid @RequestBody UsuarioRequest request) {

        UsuarioResponse usuario = service.criar(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(usuario);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }
    @PatchMapping("/{id}/bloquear")
    public ResponseEntity<UsuarioResponse> bloquear(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
            service.alterarStatus(id, false, authentication.getName())
        );
    }

    @PatchMapping("/{id}/desbloquear")
    public ResponseEntity<UsuarioResponse> desbloquear(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
            service.alterarStatus(id, true, authentication.getName())
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioAtualizacaoRequest request) {

        UsuarioResponse usuario = service.atualizar(id, request);

        return ResponseEntity.ok(usuario);
    }
}
