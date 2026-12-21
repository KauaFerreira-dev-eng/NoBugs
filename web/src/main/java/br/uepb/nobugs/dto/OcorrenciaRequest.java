package br.uepb.nobugs.dto;

import br.uepb.nobugs.model.Categoria;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dados que o morador envia para registrar uma ocorrência (RF01, RF02, RF03, RF09). O risco não vem do morador: o órgão classifica depois (RF04). */
public record OcorrenciaRequest(
        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 500, message = "A descrição pode ter no máximo 500 caracteres")
        String descricao,

        @NotNull(message = "A categoria é obrigatória")
        Categoria categoria,

        String endereco,
        Double latitude,
        Double longitude,

        /** Bairro e cidade que o OpenStreetMap devolveu para o ponto. Não são escolhidos pelo morador. */
        String bairro,
        String cidade,

        /** RN04: resposta à pergunta "é o mesmo problema?". Nulo enquanto a pergunta não foi feita. */
        Boolean mesmoProblema,

        /** Protocolo da ocorrência que a tela mostrou na pergunta. Serve para confirmar que é a mesma que o morador viu. */
        String protocoloSugerido) {

    /** RF02: precisa ter o endereço digitado OU as coordenadas do GPS. */
    @AssertTrue(message = "Informe a localização: permita o acesso ao GPS ou digite o endereço")
    public boolean isLocalizacaoInformada() {
        boolean temEndereco = endereco != null && !endereco.isBlank();
        boolean temCoordenadas = latitude != null && longitude != null;
        return temEndereco || temCoordenadas;
    }
}
