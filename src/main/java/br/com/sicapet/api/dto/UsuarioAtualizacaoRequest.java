
package br.com.sicapet.api.dto;

import br.com.sicapet.api.entity.PerfilUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
public record UsuarioAtualizacaoRequest(

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    String nome,

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Informe um e-mail válido")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
    String email,

    @NotNull(message = "Selecione o perfil do usuário")
    PerfilUsuario perfil,

    @Pattern(
    	    regexp = "^(|.{8,})$",
    	    message = "A senha deve ter pelo menos 8 caracteres"
    	)
    	String senha
) {}
