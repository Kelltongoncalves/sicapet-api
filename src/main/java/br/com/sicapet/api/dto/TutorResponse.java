package br.com.sicapet.api.dto;

public record TutorResponse(
    Long id,
    String nome,
    String cpf,
    String telefone,
    String email,
    String bairro,
    boolean ativo
) {}