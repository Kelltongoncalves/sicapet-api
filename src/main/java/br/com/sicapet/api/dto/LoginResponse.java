
package br.com.sicapet.api.dto;

public record LoginResponse(
    String token,
    String tipo,
    long expiraEm,
    String email
) {
}
