
package br.com.sicapet.api.repository;

import br.com.sicapet.api.entity.PerfilUsuario;

import br.com.sicapet.api.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
    
    long countByPerfilAndAtivoTrue(PerfilUsuario perfil);
}
