package br.uepb.nobugs.service;

import br.uepb.nobugs.model.Notificacao;
import br.uepb.nobugs.repository.NotificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Grava o aviso do morador (RF13) numa transação PRÓPRIA.
 * Assim, se o aviso falhar ao salvar, só ele é desfeito: a mudança de status continua valendo.
 */
@Service
public class NotificacaoService {

    private final NotificacaoRepository repository;

    public NotificacaoService(NotificacaoRepository repository) {
        this.repository = repository;
    }

    /** REQUIRES_NEW: abre uma transação nova, separada da que está mudando o status. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Notificacao criar(Long usuarioId, Long ocorrenciaId, String mensagem) {
        return repository.save(new Notificacao(usuarioId, ocorrenciaId, mensagem));
    }
}
