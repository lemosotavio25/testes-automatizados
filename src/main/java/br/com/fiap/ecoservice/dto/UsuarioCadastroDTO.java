package br.com.fiap.ecoservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioCadastroDTO(
        Long usuarioId, // This might not be needed for creation, consider removing if it's auto-generated

        @NotBlank(message = "O nome é obrigatório!")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório!")
        @Email(message = "Formato de e-mail inválido!")
        String email,

        @NotBlank(message = "A senha é obrigatória!")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres!")
        String senha
) {
}
