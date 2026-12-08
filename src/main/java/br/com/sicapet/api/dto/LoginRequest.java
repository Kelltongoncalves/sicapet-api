
package br.com.sicapet.api.dto;

public record LoginRequest(
    String email,
    String senha
) {
}
