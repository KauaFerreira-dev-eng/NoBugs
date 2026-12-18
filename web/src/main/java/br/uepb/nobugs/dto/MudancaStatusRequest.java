package br.uepb.nobugs.dto;

import br.uepb.nobugs.model.Status;
import jakarta.validation.constraints.NotNull;

/** Dados para mudar o status. O status é um valor do enum Status, nunca texto livre. */
public record MudancaStatusRequest(
        @NotNull(message = "O novo status é obrigatório")
        Status status) {
}
