
package br.com.sicapet.api.controller;

import br.com.sicapet.api.dto.LoginRequest;
import br.com.sicapet.api.entity.Usuario;
import br.com.sicapet.api.repository.UsuarioRepository;
import br.com.sicapet.api.dto.LoginResponse;
import br.com.sicapet.api.security.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UsuarioRepository usuarioRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        Authentication autenticacao =
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.email(),
                    request.senha()
                )
            );

        String token = jwtService.gerarToken(
            autenticacao.getName()
        );
        Usuario usuario = usuarioRepository.findByEmail(autenticacao.getName())
        	    .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));
        LoginResponse resposta = new LoginResponse(
        	    token,
        	    "Bearer",
        	    jwtService.getExpiracao(),
        	    autenticacao.getName(),
        	    usuario.getPerfil()
        	);

        return ResponseEntity.ok(resposta);
    }
}
