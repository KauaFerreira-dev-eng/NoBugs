package br.uepb.nobugs.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RecursoNaoEncontradoException;
import br.uepb.nobugs.exception.RegraDeNegocioException;
import br.uepb.nobugs.exception.RelatoSugeridoException;
import br.uepb.nobugs.model.Categoria;
import br.uepb.nobugs.model.HistoricoReatribuicao;
import br.uepb.nobugs.model.HistoricoRisco;
import br.uepb.nobugs.dto.OcorrenciaRequest;
import br.uepb.nobugs.model.Ocorrencia;
import br.uepb.nobugs.model.Orgao;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Risco;
import br.uepb.nobugs.model.Status;
import br.uepb.nobugs.model.Usuario;
import br.uepb.nobugs.repository.HistoricoReatribuicaoRepository;
import br.uepb.nobugs.repository.HistoricoRiscoRepository;
import br.uepb.nobugs.repository.OcorrenciaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Regras de reatribuição de órgão (RN03) e de listagem por órgão. Sem subir o sistema. */
class OcorrenciaServiceTest {

    private OcorrenciaRepository repository;
    private HistoricoReatribuicaoRepository historico;
    private UsuarioService usuarios;
    private OcorrenciaService service;
    private BairroService bairros;
    private HistoricoRiscoRepository historicoRisco;
    private Ocorrencia buraco;   // órgão: OBRAS

    @BeforeEach
    void preparar() {
        repository = mock(OcorrenciaRepository.class);
        historico = mock(HistoricoReatribuicaoRepository.class);
        usuarios = mock(UsuarioService.class);
        bairros = mock(BairroService.class);
        historicoRisco = mock(HistoricoRiscoRepository.class);
        service = new OcorrenciaService(repository, historico, usuarios, bairros, historicoRisco);

        Usuario morador = new Usuario("Ana", "ana@exemplo.com", "hash", Papel.MORADOR);
        buraco = new Ocorrencia("Buraco na rua", Categoria.BURACO, "Rua A", null, null, morador, null);
        when(repository.findById(1L)).thenReturn(Optional.of(buraco));
    }

    private void logadoComo(String login, Papel papel, Orgao orgao) {
        Usuario u = new Usuario("Funcionário", login, "hash", papel, orgao);
        when(usuarios.buscarPorEmail(login)).thenReturn(u);
    }

    @Test
    void administradorReatribuiEGravaHistorico() {
        logadoComo("admin", Papel.ADMIN, null);
        Ocorrencia r = service.reatribuirOrgao(1L, Orgao.LIMPEZA_URBANA, "admin");
        assertEquals(Orgao.LIMPEZA_URBANA, r.getOrgao());
        verify(historico).save(any(HistoricoReatribuicao.class));
    }

    @Test
    void orgaoReatribuiOcorrenciaDoProprioOrgao() {
        logadoComo("obras", Papel.ORGAO, Orgao.OBRAS);
        Ocorrencia r = service.reatribuirOrgao(1L, Orgao.SANEAMENTO, "obras");
        assertEquals(Orgao.SANEAMENTO, r.getOrgao());
    }

    @Test
    void orgaoNaoReatribuiOcorrenciaDeOutroOrgao() {
        logadoComo("saneamento", Papel.ORGAO, Orgao.SANEAMENTO);
        assertThrows(AcessoNegadoException.class,
                () -> service.reatribuirOrgao(1L, Orgao.LIMPEZA_URBANA, "saneamento"));
        verify(historico, never()).save(any(HistoricoReatribuicao.class));
    }

    @Test
    void moradorNaoReatribui() {
        logadoComo("ana@exemplo.com", Papel.MORADOR, null);
        assertThrows(AcessoNegadoException.class,
                () -> service.reatribuirOrgao(1L, Orgao.SANEAMENTO, "ana@exemplo.com"));
    }

    @Test
    void recusaReatribuirParaOMesmoOrgao() {
        logadoComo("admin", Papel.ADMIN, null);
        assertThrows(RegraDeNegocioException.class,
                () -> service.reatribuirOrgao(1L, Orgao.OBRAS, "admin"));
    }

    @Test
    void recusaOcorrenciaInexistente() {
        logadoComo("admin", Papel.ADMIN, null);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.reatribuirOrgao(99L, Orgao.OBRAS, "admin"));
    }

    @Test
    void orgaoListaSoAsOcorrenciasDoProprioOrgao() {
        Usuario morador = new Usuario("Ana", "ana@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia lixo = new Ocorrencia("Lixo", Categoria.LIXO, "Rua B", null, null, morador, null);
        when(repository.findByOrgao(Orgao.OBRAS)).thenReturn(List.of(buraco));
        logadoComo("obras", Papel.ORGAO, Orgao.OBRAS);

        List<Ocorrencia> lista = service.listar(null, "obras");

        assertEquals(1, lista.size());
        assertEquals(Orgao.OBRAS, lista.get(0).getOrgao());
    }

    @Test
    void administradorListaTodasEPodeFiltrarPorOrgao() {
        Usuario morador = new Usuario("Ana", "ana@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia lixo = new Ocorrencia("Lixo", Categoria.LIXO, "Rua B", null, null, morador, null);
        when(repository.findAll()).thenReturn(List.of(buraco, lixo));
        when(repository.findByOrgao(Orgao.LIMPEZA_URBANA)).thenReturn(List.of(lixo));
        logadoComo("admin", Papel.ADMIN, null);

        assertEquals(2, service.listar(null, "admin").size());
        assertEquals(1, service.listar(Orgao.LIMPEZA_URBANA, "admin").size());
    }

    @Test
    void recusaRegistrarOcorrenciaSemBairroIdentificado() {
        Usuario morador = new Usuario("Ana", "ana@exemplo.com", "hash", Papel.MORADOR);
        when(usuarios.buscarPorEmail("ana@exemplo.com")).thenReturn(morador);
        when(bairros.identificarOuCadastrar("Rua B", null, null)).thenThrow(new RegraDeNegocioException("Não reconhecemos o bairro."));
        var pedido = new br.uepb.nobugs.dto.OcorrenciaRequest("Lixo", Categoria.LIXO, "Rua B", null, null, null, null, null, null);

        assertThrows(RegraDeNegocioException.class, () -> service.registrar(pedido, "ana@exemplo.com"));
        verify(repository, never()).save(any(Ocorrencia.class));
    }


    // ----- RN04: relato repetido (mesmo problema, mesma categoria, até 50 m, principal aberta) -----

    private static final double LAT = -7.23;
    private static final double LNG = -35.88;

    private Ocorrencia principalAberta(Categoria categoria) {
        Usuario ana = new Usuario("Ana", "ana@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia p = new Ocorrencia("Buraco grande", categoria, "Rua A", LAT, LNG, ana, null);
        p.setProtocolo("CO-2026-00001");
        return p;
    }

    private void moradorBiaLogada() {
        Usuario bia = new Usuario("Bia", "bia@exemplo.com", "hash", Papel.MORADOR);
        when(usuarios.buscarPorEmail("bia@exemplo.com")).thenReturn(bia);
        when(repository.save(any(Ocorrencia.class))).thenAnswer(i -> {
            Ocorrencia o = i.getArgument(0);
            ReflectionTestUtils.setField(o, "id", 2L);
            return o;
        });
    }

    private OcorrenciaRequest pedido(Categoria categoria, Double lat, Double lng, Boolean mesmoProblema, String protocolo) {
        return new OcorrenciaRequest("Buraco na esquina", categoria, "Rua A, Centro", lat, lng, null, null,
                mesmoProblema, protocolo);
    }

    @Test
    void semRespostaPerguntaSeEOMesmoProblemaENadaEGravado() {
        moradorBiaLogada();
        Ocorrencia principal = principalAberta(Categoria.BURACO);
        when(repository.findByCategoriaAndStatusNotAndPrincipalIsNull(Categoria.BURACO, Status.RESOLVIDA))
                .thenReturn(List.of(principal));

        RelatoSugeridoException ex = assertThrows(RelatoSugeridoException.class,
                () -> service.registrar(pedido(Categoria.BURACO, LAT + 0.00018, LNG, null, null), "bia@exemplo.com"));

        assertEquals("CO-2026-00001", ex.getProtocoloSugerido());
        verify(repository, never()).save(any(Ocorrencia.class));
    }

    @Test
    void confirmadoVinculaORelatoComProtocoloPrOprio() {
        moradorBiaLogada();
        Ocorrencia principal = principalAberta(Categoria.BURACO);
        when(repository.findByCategoriaAndStatusNotAndPrincipalIsNull(Categoria.BURACO, Status.RESOLVIDA))
                .thenReturn(List.of(principal));

        Ocorrencia relato = service.registrar(pedido(Categoria.BURACO, LAT + 0.00018, LNG, true, "CO-2026-00001"),
                "bia@exemplo.com");

        assertSame(principal, relato.getPrincipal());
        assertTrue(relato.getProtocolo().startsWith("CO-") && relato.getProtocolo().endsWith("-00002"),
                "protocolo próprio: " + relato.getProtocolo());
        assertEquals(principal.getStatus(), relato.getStatus());
        assertEquals(Orgao.OBRAS, relato.getOrgao());
        assertTrue(principal.getRelatos().contains(relato));
    }

    @Test
    void confirmacaoDeOutraOcorrenciaPedeDeNovo() {
        moradorBiaLogada();
        when(repository.findByCategoriaAndStatusNotAndPrincipalIsNull(Categoria.BURACO, Status.RESOLVIDA))
                .thenReturn(List.of(principalAberta(Categoria.BURACO)));

        assertThrows(RelatoSugeridoException.class,
                () -> service.registrar(pedido(Categoria.BURACO, LAT, LNG, true, "CO-2026-99999"), "bia@exemplo.com"));
        verify(repository, never()).save(any(Ocorrencia.class));
    }

    @Test
    void negadoViraOcorrenciaNova() {
        moradorBiaLogada();
        when(repository.findByCategoriaAndStatusNotAndPrincipalIsNull(Categoria.BURACO, Status.RESOLVIDA))
                .thenReturn(List.of(principalAberta(Categoria.BURACO)));

        Ocorrencia nova = service.registrar(pedido(Categoria.BURACO, LAT, LNG, false, null), "bia@exemplo.com");

        assertNull(nova.getPrincipal());
        assertEquals(Status.REGISTRADA, nova.getStatus());
    }

    @Test
    void outraCategoriaNaoSugereNenhumVinculo() {
        moradorBiaLogada();
        when(repository.findByCategoriaAndStatusNotAndPrincipalIsNull(Categoria.LIXO, Status.RESOLVIDA))
                .thenReturn(List.of(principalAberta(Categoria.LIXO)));

        Ocorrencia nova = assertDoesNotThrow(
                () -> service.registrar(pedido(Categoria.BURACO, LAT, LNG, null, null), "bia@exemplo.com"));

        assertNull(nova.getPrincipal());
    }

    @Test
    void acimaDe50MetrosNaoSugere() {
        moradorBiaLogada();
        when(repository.findByCategoriaAndStatusNotAndPrincipalIsNull(Categoria.BURACO, Status.RESOLVIDA))
                .thenReturn(List.of(principalAberta(Categoria.BURACO)));

        // cerca de 200 m ao norte da principal
        Ocorrencia nova = assertDoesNotThrow(
                () -> service.registrar(pedido(Categoria.BURACO, LAT + 0.0018, LNG, null, null), "bia@exemplo.com"));

        assertNull(nova.getPrincipal());
    }

    @Test
    void semCoordenadasNaoSugere() {
        moradorBiaLogada();
        Ocorrencia nova = assertDoesNotThrow(
                () -> service.registrar(pedido(Categoria.BURACO, null, null, null, null), "bia@exemplo.com"));
        assertNull(nova.getPrincipal());
        verify(repository, never()).findByCategoriaAndStatusNotAndPrincipalIsNull(any(), any());
    }

    @Test
    void equipeNaoVeRelatosNaListaSoAPrincipal() {
        Usuario bia = new Usuario("Bia", "bia@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia relato = new Ocorrencia("Mesmo buraco", Categoria.BURACO, "Rua A", null, null, bia, null);
        relato.vincularA(buraco);
        when(repository.findByOrgao(Orgao.OBRAS)).thenReturn(List.of(buraco, relato));
        logadoComo("obras", Papel.ORGAO, Orgao.OBRAS);

        List<Ocorrencia> lista = service.listar(null, "obras");

        assertEquals(1, lista.size());
        assertSame(buraco, lista.get(0));
    }

    @Test
    void relatosDaPrincipalSoParaEquipeComMesmoOrgao() {
        Usuario bia = new Usuario("Bia", "bia@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia relato = new Ocorrencia("Mesmo buraco", Categoria.BURACO, "Rua A", null, null, bia, null);
        relato.vincularA(buraco);
        when(repository.findByPrincipalIdOrderByCriadoEmAsc(1L)).thenReturn(List.of(relato));

        logadoComo("obras", Papel.ORGAO, Orgao.OBRAS);
        assertEquals(1, service.relatosDe(1L, "obras").size());

        logadoComo("saneamento", Papel.ORGAO, Orgao.SANEAMENTO);
        assertThrows(AcessoNegadoException.class, () -> service.relatosDe(1L, "saneamento"));

        logadoComo("ana@exemplo.com", Papel.MORADOR, null);
        assertThrows(AcessoNegadoException.class, () -> service.relatosDe(1L, "ana@exemplo.com"));
    }

    @Test
    void relatoNaoMudaDeOrgaoSozinho() {
        Usuario bia = new Usuario("Bia", "bia@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia relato = new Ocorrencia("Mesmo buraco", Categoria.BURACO, "Rua A", null, null, bia, null);
        relato.vincularA(buraco);
        when(repository.findById(2L)).thenReturn(Optional.of(relato));
        logadoComo("admin", Papel.ADMIN, null);

        assertThrows(RegraDeNegocioException.class, () -> service.reatribuirOrgao(2L, Orgao.LIMPEZA_URBANA, "admin"));
    }

    @Test
    void reatribuirAPrincipalLevaOsRelatosJunto() {
        Usuario bia = new Usuario("Bia", "bia@exemplo.com", "hash", Papel.MORADOR);
        Ocorrencia relato = new Ocorrencia("Mesmo buraco", Categoria.BURACO, "Rua A", null, null, bia, null);
        relato.vincularA(buraco);
        logadoComo("admin", Papel.ADMIN, null);

        service.reatribuirOrgao(1L, Orgao.SANEAMENTO, "admin");

        assertEquals(Orgao.SANEAMENTO, relato.getOrgao());
        verify(historico, times(2)).save(any(HistoricoReatribuicao.class));
    }

    @Test
    void orgaoClassificaRiscoDasOcorrenciasDoProprioOrgao() {
        logadoComo("obras", Papel.ORGAO, Orgao.OBRAS);
        Ocorrencia r = service.reclassificarRisco(1L, Risco.ALTO, "obras");
        assertEquals(Risco.ALTO, r.getRisco());
        verify(historicoRisco).save(any(HistoricoRisco.class));
    }

    @Test
    void orgaoNaoClassificaOcorrenciaDeOutroOrgao() {
        logadoComo("saneamento", Papel.ORGAO, Orgao.SANEAMENTO);
        assertThrows(AcessoNegadoException.class, () -> service.reclassificarRisco(1L, Risco.BAIXO, "saneamento"));
        verify(historicoRisco, never()).save(any(HistoricoRisco.class));
    }

    @Test
    void moradorNaoClassificaRisco() {
        logadoComo("ana@exemplo.com", Papel.MORADOR, null);
        assertThrows(AcessoNegadoException.class, () -> service.reclassificarRisco(1L, Risco.ALTO, "ana@exemplo.com"));
    }

    @Test
    void recusaVoltarParaNaoClassificado() {
        logadoComo("admin", Papel.ADMIN, null);
        assertThrows(RegraDeNegocioException.class, () -> service.reclassificarRisco(1L, Risco.NAO_CLASSIFICADO, "admin"));
        verify(historicoRisco, never()).save(any(HistoricoRisco.class));
    }

    @Test
    void recusaMesmoNivelDeRisco() {
        logadoComo("admin", Papel.ADMIN, null);
        service.reclassificarRisco(1L, Risco.MEDIO, "admin");
        assertThrows(RegraDeNegocioException.class, () -> service.reclassificarRisco(1L, Risco.MEDIO, "admin"));
    }
}
