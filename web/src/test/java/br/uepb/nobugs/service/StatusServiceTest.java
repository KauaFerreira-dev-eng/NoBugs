package br.uepb.nobugs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RegraDeNegocioException;
import br.uepb.nobugs.model.Categoria;
import br.uepb.nobugs.model.HistoricoStatus;
import br.uepb.nobugs.model.Notificacao;
import br.uepb.nobugs.model.Ocorrencia;
import br.uepb.nobugs.model.Orgao;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Status;
import br.uepb.nobugs.model.Usuario;
import br.uepb.nobugs.repository.HistoricoStatusRepository;
import br.uepb.nobugs.repository.NotificacaoRepository;
import br.uepb.nobugs.repository.OcorrenciaRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Ordem obrigatória do status, histórico, permissão e notificação. Sem subir o sistema. */
class StatusServiceTest {

    private OcorrenciaRepository repository;
    private HistoricoStatusRepository historico;
    private NotificacaoRepository notificacoes;
    private UsuarioService usuarios;
    private StatusService service;
    private Ocorrencia buraco;   // órgão: OBRAS, status: REGISTRADA

    @BeforeEach
    void preparar() {
        repository = mock(OcorrenciaRepository.class);
        historico = mock(HistoricoStatusRepository.class);
        notificacoes = mock(NotificacaoRepository.class);
        usuarios = mock(UsuarioService.class);
        service = new StatusService(repository, historico, notificacoes, usuarios);

        Usuario morador = new Usuario("Ana", "ana@exemplo.com", "hash", Papel.MORADOR);
        buraco = new Ocorrencia("Buraco na rua", Categoria.BURACO, "Rua A", null, null, morador, null);
        when(repository.findById(1L)).thenReturn(Optional.of(buraco));
    }

    private void logadoComo(String login, Papel papel, Orgao orgao) {
        when(usuarios.buscarPorEmail(login)).thenReturn(new Usuario("Funcionário", login, "hash", papel, orgao));
    }

    @Test
    void orgaoAvancaUmaEtapaEGravaHistoricoENotificacao() {
        logadoComo("obras", Papel.ORGAO, Orgao.OBRAS);
        Ocorrencia r = service.mudarStatus(1L, Status.EM_ANALISE, "obras");
        assertEquals(Status.EM_ANALISE, r.getStatus());
        verify(historico).save(any(HistoricoStatus.class));
        verify(notificacoes).save(any(Notificacao.class));
    }

    @Test
    void administradorPercorreOCaminhoTodo() {
        logadoComo("admin", Papel.ADMIN, null);
        service.mudarStatus(1L, Status.EM_ANALISE, "admin");
        service.mudarStatus(1L, Status.EM_ANDAMENTO, "admin");
        Ocorrencia r = service.mudarStatus(1L, Status.RESOLVIDA, "admin");
        assertEquals(Status.RESOLVIDA, r.getStatus());
    }

    @Test
    void pularEtapaERecusadoSemAlterarNada() {
        logadoComo("admin", Papel.ADMIN, null);
        assertThrows(RegraDeNegocioException.class, () -> service.mudarStatus(1L, Status.EM_ANDAMENTO, "admin"));
        assertEquals(Status.REGISTRADA, buraco.getStatus());
        verify(historico, never()).save(any(HistoricoStatus.class));
        verify(notificacoes, never()).save(any(Notificacao.class));
    }

    @Test
    void voltarStatusERecusado() {
        logadoComo("admin", Papel.ADMIN, null);
        service.mudarStatus(1L, Status.EM_ANALISE, "admin");
        assertThrows(RegraDeNegocioException.class, () -> service.mudarStatus(1L, Status.REGISTRADA, "admin"));
        assertEquals(Status.EM_ANALISE, buraco.getStatus());
    }

    @Test
    void repetirOStatusAtualERecusado() {
        logadoComo("admin", Papel.ADMIN, null);
        assertThrows(RegraDeNegocioException.class, () -> service.mudarStatus(1L, Status.REGISTRADA, "admin"));
    }

    @Test
    void resolvidaNaoMudaMais() {
        logadoComo("admin", Papel.ADMIN, null);
        service.mudarStatus(1L, Status.EM_ANALISE, "admin");
        service.mudarStatus(1L, Status.EM_ANDAMENTO, "admin");
        service.mudarStatus(1L, Status.RESOLVIDA, "admin");
        assertThrows(RegraDeNegocioException.class, () -> service.mudarStatus(1L, Status.EM_ANDAMENTO, "admin"));
    }

    @Test
    void moradorNaoMudaStatus() {
        logadoComo("ana@exemplo.com", Papel.MORADOR, null);
        assertThrows(AcessoNegadoException.class, () -> service.mudarStatus(1L, Status.EM_ANALISE, "ana@exemplo.com"));
        assertEquals(Status.REGISTRADA, buraco.getStatus());
        verify(historico, never()).save(any(HistoricoStatus.class));
    }

    @Test
    void orgaoNaoMudaStatusDeOcorrenciaDeOutroOrgao() {
        logadoComo("saneamento", Papel.ORGAO, Orgao.SANEAMENTO);
        assertThrows(AcessoNegadoException.class, () -> service.mudarStatus(1L, Status.EM_ANALISE, "saneamento"));
        assertEquals(Status.REGISTRADA, buraco.getStatus());
    }

    @Test
    void moradorNaoVeHistoricoDeOcorrenciaDeOutraPessoa() {
        Usuario outro = new Usuario("Bia", "bia@exemplo.com", "hash", Papel.MORADOR);
        when(usuarios.buscarPorEmail("bia@exemplo.com")).thenReturn(outro);
        assertThrows(AcessoNegadoException.class, () -> service.historico(1L, "bia@exemplo.com"));
    }
}
