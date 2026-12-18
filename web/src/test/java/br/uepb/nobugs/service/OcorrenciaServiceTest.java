package br.uepb.nobugs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RecursoNaoEncontradoException;
import br.uepb.nobugs.exception.RegraDeNegocioException;
import br.uepb.nobugs.model.Categoria;
import br.uepb.nobugs.model.HistoricoReatribuicao;
import br.uepb.nobugs.model.Ocorrencia;
import br.uepb.nobugs.model.Orgao;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Usuario;
import br.uepb.nobugs.repository.HistoricoReatribuicaoRepository;
import br.uepb.nobugs.repository.OcorrenciaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Regras de reatribuição de órgão (RN03) e de listagem por órgão. Sem subir o sistema. */
class OcorrenciaServiceTest {

    private OcorrenciaRepository repository;
    private HistoricoReatribuicaoRepository historico;
    private UsuarioService usuarios;
    private OcorrenciaService service;
    private BairroService bairros;
    private Ocorrencia buraco;   // órgão: OBRAS

    @BeforeEach
    void preparar() {
        repository = mock(OcorrenciaRepository.class);
        historico = mock(HistoricoReatribuicaoRepository.class);
        usuarios = mock(UsuarioService.class);
        bairros = mock(BairroService.class);
        service = new OcorrenciaService(repository, historico, usuarios, bairros);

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
        var pedido = new br.uepb.nobugs.dto.OcorrenciaRequest("Lixo", Categoria.LIXO, "Rua B", null, null, null, null);

        assertThrows(RegraDeNegocioException.class, () -> service.registrar(pedido, "ana@exemplo.com"));
        verify(repository, never()).save(any(Ocorrencia.class));
    }
}
