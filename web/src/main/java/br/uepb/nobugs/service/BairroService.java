package br.uepb.nobugs.service;

import br.uepb.nobugs.dto.BairroRequest;
import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RecursoNaoEncontradoException;
import br.uepb.nobugs.exception.RegraDeNegocioException;
import br.uepb.nobugs.model.Bairro;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Usuario;
import br.uepb.nobugs.repository.BairroRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cadastro de bairros (só administrador), escolha pelo morador e desativação sem apagar. */
@Service
public class BairroService {

    private final BairroRepository repository;
    private final UsuarioService usuarioService;

    public BairroService(BairroRepository repository, UsuarioService usuarioService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
    }

    /** Lista de escolha do morador: só os bairros ativos. */
    @Transactional(readOnly = true)
    public List<Bairro> listarAtivos() {
        return repository.findByAtivoTrueOrderByCidadeAscNomeAsc();
    }

    /** Lista completa para o administrador (inclui os desativados). */
    @Transactional(readOnly = true)
    public List<Bairro> listarTodos(String emailDoAdmin) {
        exigirAdmin(emailDoAdmin);
        return repository.findAllByOrderByCidadeAscNomeAsc();
    }

    /** Cadastra um bairro. Mesmo nome na mesma cidade é recusado, sem diferenciar maiúsculas e acentos. */
    @Transactional
    public Bairro cadastrar(BairroRequest request, String emailDoAdmin) {
        exigirAdmin(emailDoAdmin);
        Bairro novo = new Bairro(request.nome(), request.cidade());
        boolean repetido = repository.findAll().stream()
                .anyMatch(existente -> existente.mesmoNomeNaCidade(novo.getNome(), novo.getCidade()));
        if (repetido) {
            throw new RegraDeNegocioException("Já existe um bairro com esse nome nesta cidade.");
        }
        return repository.save(novo);
    }

    /** Desativa ou reativa. Nunca apaga: as ocorrências antigas continuam ligadas ao bairro. */
    @Transactional
    public Bairro alterarAtivo(Long id, boolean ativo, String emailDoAdmin) {
        exigirAdmin(emailDoAdmin);
        Bairro bairro = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Bairro não encontrado."));
        if (ativo) {
            bairro.reativar();
        } else {
            bairro.desativar();
        }
        return bairro;
    }

    /** Bairro escolhido numa nova ocorrência: precisa existir e estar ativo. */
    @Transactional(readOnly = true)
    public Bairro buscarAtivo(Long id) {
        Bairro bairro = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Bairro não encontrado."));
        if (!bairro.isAtivo()) {
            throw new RegraDeNegocioException("Este bairro está desativado. Escolha outro na lista.");
        }
        return bairro;
    }

    private void exigirAdmin(String email) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        if (usuario.getPapel() != Papel.ADMIN) {
            throw new AcessoNegadoException("Só o administrador pode cadastrar ou desativar bairros.");
        }
    }
}
