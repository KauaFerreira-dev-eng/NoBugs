package br.uepb.nobugs.dto;

import br.uepb.nobugs.model.Ocorrencia;
import java.time.LocalDateTime;

/** Um relato repetido, como o órgão vê: protocolo, quem reportou e quando. */
public record RelatoResponse(String protocolo, String autor, LocalDateTime criadoEm) {

    public static RelatoResponse from(Ocorrencia relato) {
        String autor = relato.getAutor() == null ? null : relato.getAutor().getNome();
        return new RelatoResponse(relato.getProtocolo(), autor, relato.getCriadoEm());
    }
}
