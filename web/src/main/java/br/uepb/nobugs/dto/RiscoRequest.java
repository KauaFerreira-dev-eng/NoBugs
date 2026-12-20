package br.uepb.nobugs.dto;

import br.uepb.nobugs.model.Risco;
import jakarta.validation.constraints.NotNull;

/** Novo nível de risco escolhido pelo órgão. NAO_CLASSIFICADO é recusado na regra de negócio. */
public record RiscoRequest(
        @NotNull(message = "Informe o nível de risco") Risco risco) {
}
