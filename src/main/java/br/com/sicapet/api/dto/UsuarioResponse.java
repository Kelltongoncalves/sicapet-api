
package br.com.sicapet.api.dto;

import br.com.sicapet.api.entity.PerfilUsuario;

public record UsuarioResponse(
    Long id,
    String nome,
    String email,
    PerfilUsuario perfil,
    boolean ativo
) {}
