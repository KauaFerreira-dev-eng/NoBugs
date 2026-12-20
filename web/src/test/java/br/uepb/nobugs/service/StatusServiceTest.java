package br.uepb.nobugs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RecursoNaoEncontradoException;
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
import org.springframework.test.util.ReflectionTestUtils;

/** Ordem obrigatória do status, histórico, permissão e notificação. Sem subir o sistema. */
class StatusServiceTest {

    private OcorrenciaRepository repository;
    private HistoricoStatusRepository historico;
    private NotificacaoRepository notificacoes;
    private NotificacaoService avisos;
    private UsuarioService usuarios;
    private StatusService service;
    private Ocorrencia buraco;   // órgão: OBRAS, status: REGISTRADA

    @BeforeEach
    void preparar() {
        repository = mock(OcorrenciaRepository.class);
        historico = mock(HistoricoStatusRepository.class);
        notificacoes = mock(NotificacaoRepository.class);
        avisos = mock(NotificacaoService.class);
        usuarios = mock(UsuarioService.class);
        service = new StatusService(repository, historico, notificacoes, avisos, usuarios);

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
        verify(avisos).criar(any(), any(), contains("Em análise"));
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
        verify(avisos, never()).criar(any(), any(), any());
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

    // ----- RF13: falha ao salvar o aviso não desfaz a mudança de status -----

    @Test
    void falhaAoSalvarOAvisoNaoImpedeAMudancaDeStatus() {
        logadoComo("obras", Papel.ORGAO, Orgao.OBRAS);
        doThrow(new RuntimeException("erro simulado no banco")).when(avisos).criar(any(), any(), any());

        Ocorrencia r = service.mudarStatus(1L, Status.EM_ANALISE, "obras");   // não pode lançar exceção

        assertEquals(Status.EM_ANALISE, r.getStatus());
        verify(historico).save(any(HistoricoStatus.class));
        verify(avisos).criar(any(), any(), any());
    }

    // ----- contador e leitura dos avisos -----

    private Usuario moradorComId(String login, long id) {
        Usuario u = new Usuario("Ana", login, "hash", Papel.MORADOR);
        ReflectionTestUtils.setField(u, "id", id);
        when(usuarios.buscarPorEmail(login)).thenReturn(u);
        return u;
    }

    @Test
    void contadorMostraSoOsAvisosNaoLidosDoProprioUsuario() {
        moradorComId("ana@exemplo.com", 7L);
        when(notificacoes.countByUsuarioIdAndLidaFalse(7L)).thenReturn(3L);
        assertEquals(3L, service.contarNaoLidas("ana@exemplo.com"));
    }

    @Test
    void abrirOAvisoMarcaComoLido() {
        moradorComId("ana@exemplo.com", 7L);
        Notificacao aviso = new Notificacao(7L, 1L, "Sua ocorrência CO-2026-00001 mudou de Registrada para Em análise.");
        when(notificacoes.findById(10L)).thenReturn(Optional.of(aviso));
        assertFalse(aviso.isLida());

        Notificacao lido = service.marcarComoLida(10L, "ana@exemplo.com");

        assertTrue(lido.isLida());
    }

    @Test
    void moradorNaoLeAvisoDeOutraPessoa() {
        moradorComId("bia@exemplo.com", 8L);
        Notificacao avisoDaAna = new Notificacao(7L, 1L, "mensagem");
        when(notificacoes.findById(10L)).thenReturn(Optional.of(avisoDaAna));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.marcarComoLida(10L, "bia@exemplo.com"));
        assertFalse(avisoDaAna.isLida());
    }


    @Test
    void mudancaNaPrincipalLevaOsRelatosComAvisoParaCadaMorador() {
        Usuario bia = new Usuario("Bia", "bia@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia relato = new Ocorrencia("Mesmo buraco", Categoria.BURACO, "Rua A", null, null, bia, null);
        relato.vincularA(buraco);
        logadoComo("obras", Papel.ORGAO, Orgao.OBRAS);

        service.mudarStatus(1L, Status.EM_ANALISE, "obras");

        assertEquals(Status.EM_ANALISE, relato.getStatus());
        verify(historico, times(2)).save(any(HistoricoStatus.class));
        verify(avisos, times(2)).criar(any(), any(), contains("Em análise"));
    }

    @Test
    void relatoNaoMudaDeStatusSozinho() {
        Usuario bia = new Usuario("Bia", "bia@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia relato = new Ocorrencia("Mesmo buraco", Categoria.BURACO, "Rua A", null, null, bia, null);
        relato.vincularA(buraco);
        when(repository.findById(2L)).thenReturn(Optional.of(relato));
        logadoComo("admin", Papel.ADMIN, null);

        assertThrows(RegraDeNegocioException.class, () -> service.mudarStatus(2L, Status.EM_ANALISE, "admin"));
        assertEquals(Status.REGISTRADA, relato.getStatus());
    }
}
