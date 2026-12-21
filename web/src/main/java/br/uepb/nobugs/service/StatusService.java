package br.uepb.nobugs.service;

import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RecursoNaoEncontradoException;
import br.uepb.nobugs.exception.RegraDeNegocioException;
import br.uepb.nobugs.model.HistoricoStatus;
import br.uepb.nobugs.model.Notificacao;
import br.uepb.nobugs.model.Ocorrencia;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Status;
import br.uepb.nobugs.model.Usuario;
import br.uepb.nobugs.repository.HistoricoStatusRepository;
import br.uepb.nobugs.repository.NotificacaoRepository;
import br.uepb.nobugs.repository.OcorrenciaRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras da mudança de status (ordem obrigatória), do histórico e da notificação ao morador (RF13). */
@Service
public class StatusService {

    private static final Logger log = LoggerFactory.getLogger(StatusService.class);

    private final OcorrenciaRepository repository;
    private final HistoricoStatusRepository historicoRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final NotificacaoService notificacaoService;
    private final UsuarioService usuarioService;

    public StatusService(OcorrenciaRepository repository,
                         HistoricoStatusRepository historicoRepository,
                         NotificacaoRepository notificacaoRepository,
                         NotificacaoService notificacaoService,
                         UsuarioService usuarioService) {
        this.repository = repository;
        this.historicoRepository = historicoRepository;
        this.notificacaoRepository = notificacaoRepository;
        this.notificacaoService = notificacaoService;
        this.usuarioService = usuarioService;
    }

    /**
     * Avança o status uma etapa (Registrada -> Em análise -> Em andamento -> Resolvida).
     * Pular etapa, voltar ou repetir o status é recusado e nada é alterado (nem histórico, nem aviso).
     * Só ORGAO e ADMIN mudam; o ORGAO só mexe nas ocorrências do próprio órgão.
     */
    @Transactional
    public Ocorrencia mudarStatus(Long id, Status novoStatus, String emailDoAutor) {
        Usuario autor = usuarioService.buscarPorEmail(emailDoAutor);
        if (!autor.getPapel().podeMudarStatus()) {
            throw new AcessoNegadoException("Só o órgão público ou o administrador pode mudar o status.");
        }
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada."));
        if (autor.getPapel() == Papel.ORGAO && autor.getOrgao() != ocorrencia.getOrgao()) {
            throw new AcessoNegadoException("Esta ocorrência pertence a outro órgão.");
        }
        if (ocorrencia.isRelato()) {
            throw new RegraDeNegocioException("Este é um relato repetido: o status acompanha a ocorrência principal "
                    + ocorrencia.getPrincipal().getProtocolo() + ".");
        }
        Status anterior = ocorrencia.getStatus();
        if (!anterior.podeIrPara(novoStatus)) {
            String proximo = anterior.proximo().map(Status::name).orElse(null);
            throw new RegraDeNegocioException(proximo == null
                    ? "A ocorrência já está RESOLVIDA e não pode mudar de status."
                    : "Mudança recusada: de " + anterior + " só é possível ir para " + proximo + ".");
        }
        ocorrencia.mudarStatus(novoStatus);
        historicoRepository.save(new HistoricoStatus(id, anterior, novoStatus, autor.getNome(), autor.getPapel()));
        avisarMorador(ocorrencia, anterior, novoStatus);
        // RN04: os relatos repetidos acompanham a principal, com histórico próprio e aviso para cada morador
        for (Ocorrencia relato : ocorrencia.getRelatos()) {
            Status anteriorDoRelato = relato.getStatus();
            if (anteriorDoRelato == novoStatus) {
                continue;
            }
            relato.mudarStatus(novoStatus);
            historicoRepository.save(new HistoricoStatus(relato.getId(), anteriorDoRelato, novoStatus,
                    autor.getNome(), autor.getPapel()));
            avisarMorador(relato, anteriorDoRelato, novoStatus);
        }
        return ocorrencia;
    }

    /**
     * Cria o aviso do morador (protocolo + novo status). Se o aviso não puder ser salvo, a mudança de status
     * continua valendo: o erro só vai para o log do servidor e nada é mostrado ao morador.
     */
    private void avisarMorador(Ocorrencia ocorrencia, Status anterior, Status novo) {
        if (ocorrencia.getAutor() == null) {
            return;
        }
        try {
            notificacaoService.criar(ocorrencia.getAutor().getId(), ocorrencia.getId(),
                    "Sua ocorrência " + ocorrencia.getProtocolo() + " mudou de " + rotulo(anterior)
                            + " para " + rotulo(novo) + ".");
        } catch (RuntimeException e) {
            log.error("Falha ao salvar o aviso da ocorrência {} (id {}): o status {} foi mantido.",
                    ocorrencia.getProtocolo(), ocorrencia.getId(), novo, e);
        }
    }

    /**
     * Histórico de status em ordem cronológica. ORGAO e ADMIN veem de qualquer ocorrência;
     * o morador só vê o das ocorrências que ele mesmo registrou.
     */
    @Transactional(readOnly = true)
    public List<HistoricoStatus> historico(Long id, String emailDoUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailDoUsuario);
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada."));
        if (usuario.getPapel() == Papel.MORADOR
                && (ocorrencia.getAutor() == null || !usuario.getEmail().equals(ocorrencia.getAutor().getEmail()))) {
            throw new AcessoNegadoException("Você só pode consultar o histórico das suas ocorrências.");
        }
        return historicoRepository.findByOcorrenciaIdOrderByDataHoraAscIdAsc(id);
    }

    /** Avisos do usuário logado, o mais recente primeiro. */
    @Transactional(readOnly = true)
    public List<Notificacao> notificacoesDe(String emailDoUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailDoUsuario);
        return notificacaoRepository.findByUsuarioIdOrderByCriadaEmDescIdDesc(usuario.getId());
    }

    /** Quantos avisos do usuário logado ainda não foram lidos. */
    @Transactional(readOnly = true)
    public long contarNaoLidas(String emailDoUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailDoUsuario);
        return notificacaoRepository.countByUsuarioIdAndLidaFalse(usuario.getId());
    }

    /** Marca como lido um aviso do próprio usuário. */
    @Transactional
    public Notificacao marcarComoLida(Long notificacaoId, String emailDoUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailDoUsuario);
        Notificacao n = notificacaoRepository.findById(notificacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aviso não encontrado."));
        if (!n.getUsuarioId().equals(usuario.getId())) {
            // mesma resposta de "não existe", para não revelar avisos de outras pessoas
            throw new RecursoNaoEncontradoException("Aviso não encontrado.");
        }
        n.marcarComoLida();
        return n;
    }

    private String rotulo(Status s) {
        return switch (s) {
            case REGISTRADA -> "Registrada";
            case EM_ANALISE -> "Em análise";
            case EM_ANDAMENTO -> "Em andamento";
            case RESOLVIDA -> "Resolvida";
        };
    }
}
