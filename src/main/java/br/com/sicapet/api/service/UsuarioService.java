
package br.com.sicapet.api.service;

import br.com.sicapet.api.dto.UsuarioRequest;
import br.com.sicapet.api.entity.PerfilUsuario;
import br.com.sicapet.api.dto.UsuarioResponse;
import br.com.sicapet.api.entity.Usuario;
import br.com.sicapet.api.repository.UsuarioRepository;
import br.com.sicapet.api.exception.ResourceNotFoundException;
import br.com.sicapet.api.dto.UsuarioAtualizacaoRequest;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse criar(UsuarioRequest request) {

        if (repository.existsByEmail(request.email())) {
            throw new IllegalArgumentException(
                "Já existe um usuário cadastrado com este e-mail."
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setSenha(
            passwordEncoder.encode(request.senha())
        );
        usuario.setPerfil(request.perfil());
        usuario.setAtivo(true);

        return toResponse(repository.save(usuario));
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getPerfil(),
            usuario.isAtivo()
        );
    }
    public UsuarioResponse alterarStatus(
            Long id,
            boolean ativo,
            String emailLogado) {

        Usuario usuario = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Usuário não encontrado."
            ));

        // Impedir que o usuário bloqueie a própria conta
        if (!ativo && usuario.getEmail().equalsIgnoreCase(emailLogado)) {
            throw new IllegalArgumentException(
                "Você não pode bloquear sua própria conta."
            );
        }

        // Impedir o bloqueio do último administrador ativo
        if (!ativo
                && usuario.getPerfil() == PerfilUsuario.ADMIN
                && usuario.isAtivo()) {

            long administradoresAtivos =
                repository.countByPerfilAndAtivoTrue(PerfilUsuario.ADMIN);

            if (administradoresAtivos <= 1) {
                throw new IllegalArgumentException(
                    "Não é possível bloquear o último administrador ativo do sistema."
                );
            }
        }

        usuario.setAtivo(ativo);

        Usuario usuarioAtualizado = repository.save(usuario);

        return toResponse(usuarioAtualizado);
    }
    public UsuarioResponse atualizar(
        Long id,
        UsuarioAtualizacaoRequest request) {

    Usuario usuario = repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Usuário não encontrado."
        ));

    // Verifica se o e-mail já pertence a outro usuário
    if (!usuario.getEmail().equalsIgnoreCase(request.email())
            && repository.existsByEmail(request.email())) {
        throw new IllegalArgumentException(
            "Já existe outro usuário cadastrado com este e-mail."
        );
    }
 // Impedir que o último administrador ativo perca o perfil ADMIN
    if (usuario.isAtivo()
            && usuario.getPerfil() == PerfilUsuario.ADMIN
            && request.perfil() == PerfilUsuario.OPERADOR) {

        long administradoresAtivos =
            repository.countByPerfilAndAtivoTrue(PerfilUsuario.ADMIN);

        if (administradoresAtivos <= 1) {
            throw new IllegalArgumentException(
                "Não é possível retirar o perfil de administrador do último administrador ativo."
            );
        }
    }

    usuario.setNome(request.nome());
    usuario.setEmail(request.email());
    usuario.setPerfil(request.perfil());

    // Só altera a senha se uma nova senha for informada
    if (request.senha() != null && !request.senha().isBlank()) {
        usuario.setSenha(passwordEncoder.encode(request.senha()));
    }

    Usuario atualizado = repository.save(usuario);

    return toResponse(atualizado);
}

}
