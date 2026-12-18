package br.uepb.nobugs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.uepb.nobugs.dto.BairroRequest;
import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RegraDeNegocioException;
import br.uepb.nobugs.model.Bairro;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Usuario;
import br.uepb.nobugs.repository.BairroRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Cadastro, duplicidade, desativação e identificação do bairro pelo endereço. Sem subir o sistema. */
class BairroServiceTest {

    private BairroRepository repository;
    private UsuarioService usuarios;
    private BairroService service;

    @BeforeEach
    void preparar() {
        repository = mock(BairroRepository.class);
        usuarios = mock(UsuarioService.class);
        service = new BairroService(repository, usuarios);
        when(repository.save(any(Bairro.class))).thenAnswer(i -> i.getArgument(0));
    }

    private void logadoComo(String login, Papel papel) {
        when(usuarios.buscarPorEmail(login)).thenReturn(new Usuario("Fulano", login, "hash", papel));
    }

    @Test
    void normalizaIgnorandoAcentoCaixaEEspacos() {
        assertEquals("catole", Bairro.normalizar("  Catolé "));
        assertEquals("jardim tavares", Bairro.normalizar("Jardim   TAVARES"));
    }

    @Test
    void administradorCadastraBairro() {
        logadoComo("admin", Papel.ADMIN);
        when(repository.findAll()).thenReturn(List.of());

        Bairro novo = service.cadastrar(new BairroRequest("Catolé", "Campina Grande"), "admin");

        assertEquals("Catolé", novo.getNome());
        assertTrue(novo.isAtivo());
        verify(repository).save(any(Bairro.class));
    }

    @Test
    void recusaMesmoNomeNaMesmaCidadeSemDiferenciarCaixaEAcento() {
        logadoComo("admin", Papel.ADMIN);
        when(repository.findAll()).thenReturn(List.of(new Bairro("Catolé", "Campina Grande")));

        assertThrows(RegraDeNegocioException.class,
                () -> service.cadastrar(new BairroRequest("CATOLE", "campina grande"), "admin"));
        verify(repository, never()).save(any(Bairro.class));
    }

    @Test
    void mesmoNomeEmOutraCidadeEPermitido() {
        logadoComo("admin", Papel.ADMIN);
        when(repository.findAll()).thenReturn(List.of(new Bairro("Centro", "Campina Grande")));

        service.cadastrar(new BairroRequest("Centro", "Queimadas"), "admin");

        verify(repository).save(any(Bairro.class));
    }

    @Test
    void moradorNaoCadastraBairro() {
        logadoComo("ana@exemplo.com", Papel.MORADOR);
        assertThrows(AcessoNegadoException.class,
                () -> service.cadastrar(new BairroRequest("Centro", "Campina Grande"), "ana@exemplo.com"));
        verify(repository, never()).save(any(Bairro.class));
    }

    @Test
    void desativarNaoApagaEBairroDesativadoNaoEIdentificado() {
        logadoComo("admin", Papel.ADMIN);
        Bairro malvinas = new Bairro("Malvinas", "Campina Grande");
        when(repository.findById(1L)).thenReturn(Optional.of(malvinas));

        Bairro r = service.alterarAtivo(1L, false, "admin");

        assertFalse(r.isAtivo());
        verify(repository, never()).delete(any(Bairro.class));
        // desativado não aparece na lista de bairros ativos, então não pode ser identificado
        when(repository.findByAtivoTrueOrderByCidadeAscNomeAsc()).thenReturn(List.of());
        assertThrows(RegraDeNegocioException.class,
                () -> service.identificarPeloEndereco("Rua A, Malvinas - Campina Grande"));
    }

    @Test
    void identificaBairroPeloEnderecoIgnorandoAcentoECaixa() {
        when(repository.findByAtivoTrueOrderByCidadeAscNomeAsc())
                .thenReturn(List.of(new Bairro("Catolé", "Campina Grande")));

        Bairro achado = service.identificarPeloEndereco("RUA DAS FLORES, 10 - catole - Campina Grande");

        assertEquals("Catolé", achado.getNome());
    }

    @Test
    void nomeMaisLongoVenceQuandoDoisBatem() {
        when(repository.findByAtivoTrueOrderByCidadeAscNomeAsc())
                .thenReturn(List.of(new Bairro("Centro", "Campina Grande"),
                                    new Bairro("Jardim Centro", "Campina Grande")));

        Bairro achado = service.identificarPeloEndereco("Rua B, Jardim Centro, Campina Grande");

        assertEquals("Jardim Centro", achado.getNome());
    }

    @Test
    void nomeNaoPodeAparecerDentroDeOutraPalavra() {
        when(repository.findByAtivoTrueOrderByCidadeAscNomeAsc())
                .thenReturn(List.of(new Bairro("Prata", "Campina Grande")));

        assertThrows(RegraDeNegocioException.class,
                () -> service.identificarPeloEndereco("Rua da Pratalegre, 5"));
    }

    @Test
    void enderecoSemBairroCadastradoEValidoRecusa() {
        when(repository.findByAtivoTrueOrderByCidadeAscNomeAsc()).thenReturn(List.of());
        assertThrows(RegraDeNegocioException.class, () -> service.identificarPeloEndereco("Rua X, 1"));
        assertThrows(RegraDeNegocioException.class, () -> service.identificarPeloEndereco("  "));
    }

    @Test
    void cadastraAutomaticamenteOBairroDoMapaQuandoAindaNaoExiste() {
        when(repository.findAll()).thenReturn(List.of());

        Bairro r = service.identificarOuCadastrar("Rua A, Catolé, Campina Grande", "Catolé", "Campina Grande");

        assertEquals("Catolé", r.getNome());
        assertEquals("Campina Grande", r.getCidade());
        verify(repository).save(any(Bairro.class));
    }

    @Test
    void usaOBairroJaCadastradoEmVezDeDuplicar() {
        Bairro existente = new Bairro("Catolé", "Campina Grande");
        when(repository.findAll()).thenReturn(List.of(existente));

        Bairro r = service.identificarOuCadastrar("Rua A", "CATOLE", "campina grande");

        assertEquals(existente, r);
        verify(repository, never()).save(any(Bairro.class));
    }

    @Test
    void recusaBairroDoMapaQueEstaDesativado() {
        Bairro desativado = new Bairro("Malvinas", "Campina Grande");
        desativado.desativar();
        when(repository.findAll()).thenReturn(List.of(desativado));

        assertThrows(RegraDeNegocioException.class,
                () -> service.identificarOuCadastrar("Rua B", "Malvinas", "Campina Grande"));
        verify(repository, never()).save(any(Bairro.class));
    }
}
