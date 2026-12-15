package br.com.sicapet.api.dto;

import br.com.sicapet.api.entity.PerfilUsuario;

public record LoginResponse(

    String token,

    String tipo,

    long expiraEm,

    String email,

    PerfilUsuario perfil

) {

}