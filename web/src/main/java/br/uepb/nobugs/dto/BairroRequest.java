package br.uepb.nobugs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dados para cadastrar um bairro (só o administrador). */
public record BairroRequest(
        @NotBlank(message = "O nome do bairro é obrigatório")
        @Size(max = 80, message = "O nome do bairro pode ter no máximo 80 caracteres")
        String nome,

        @NotBlank(message = "A cidade é obrigatória")
        @Size(max = 80, message = "A cidade pode ter no máximo 80 caracteres")
        String cidade) {
}
