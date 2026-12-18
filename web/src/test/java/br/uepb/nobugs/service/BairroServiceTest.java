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

/** Cadastro de bairros, duplicidade (sem diferenciar maiúsculas e acentos) e desativação. Sem subir o sistema. */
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
    void desativarNaoApagaEBairroDesativadoSaiDaEscolha() {
        logadoComo("admin", Papel.ADMIN);
        Bairro bairro = new Bairro("Malvinas", "Campina Grande");
        when(repository.findById(1L)).thenReturn(Optional.of(bairro));

        Bairro r = service.alterarAtivo(1L, false, "admin");

        assertFalse(r.isAtivo());
        verify(repository, never()).delete(any(Bairro.class));
        assertThrows(RegraDeNegocioException.class, () -> service.buscarAtivo(1L));
    }

    @Test
    void reativarVoltaAAparecerNaEscolha() {
        logadoComo("admin", Papel.ADMIN);
        Bairro bairro = new Bairro("Malvinas", "Campina Grande");
        bairro.desativar();
        when(repository.findById(1L)).thenReturn(Optional.of(bairro));

        service.alterarAtivo(1L, true, "admin");

        assertEquals(bairro, service.buscarAtivo(1L));
    }
}
