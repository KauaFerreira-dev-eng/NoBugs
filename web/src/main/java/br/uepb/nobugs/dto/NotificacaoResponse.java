package br.uepb.nobugs.dto;

import br.uepb.nobugs.model.Notificacao;
import java.time.LocalDateTime;

/** Aviso do morador sobre uma ocorrência dele. */
public record NotificacaoResponse(
        Long id,
        Long ocorrenciaId,
        String mensagem,
        boolean lida,
        LocalDateTime criadaEm) {

    public static NotificacaoResponse from(Notificacao n) {
        return new NotificacaoResponse(n.getId(), n.getOcorrenciaId(), n.getMensagem(), n.isLida(), n.getCriadaEm());
    }
}
