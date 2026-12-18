package br.uepb.nobugs.service;

import br.uepb.nobugs.dto.BairroRequest;
import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RecursoNaoEncontradoException;
import br.uepb.nobugs.exception.RegraDeNegocioException;
import br.uepb.nobugs.model.Bairro;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Usuario;
import br.uepb.nobugs.repository.BairroRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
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

    /**
     * Identifica o bairro pelo texto do endereço, entre os bairros ativos. Se mais de um bater
     * (ex.: "Centro" e "Jardim Centro"), vence o nome mais longo. Sem nenhum, a ocorrência é recusada.
     */
    @Transactional(readOnly = true)
    public Bairro identificarPeloEndereco(String endereco) {
        if (endereco == null || endereco.isBlank()) {
            throw new RegraDeNegocioException("Informe o endereço com o bairro para identificarmos o local do problema.");
        }
        String texto = Bairro.chaveDeBusca(endereco);
        return repository.findByAtivoTrueOrderByCidadeAscNomeAsc().stream()
                .filter(b -> texto.contains(Bairro.chaveDeBusca(b.getNome())))
                .max(Comparator.comparingInt((Bairro b) -> Bairro.chaveDeBusca(b.getNome()).length()))
                .orElseThrow(() -> new RegraDeNegocioException(
                        "Não reconhecemos o bairro deste endereço. Confira se o endereço traz o nome do bairro."));
    }

    /**
     * Descobre o bairro do ponto. Se o mapa trouxe bairro e cidade, usa o bairro cadastrado com esse nome
     * ou cadastra um novo automaticamente. Se o bairro estiver desativado, recusa. Sem dado do mapa, procura
     * no texto do endereço entre os bairros ativos.
     */
    @Transactional
    public Bairro identificarOuCadastrar(String endereco, String bairroDoMapa, String cidadeDoMapa) {
        if (bairroDoMapa == null || bairroDoMapa.isBlank() || cidadeDoMapa == null || cidadeDoMapa.isBlank()) {
            return identificarPeloEndereco(endereco);
        }
        String nome = limitar(bairroDoMapa);
        String cidade = limitar(cidadeDoMapa);
        Optional<Bairro> existente = repository.findAll().stream()
                .filter(b -> b.mesmoNomeNaCidade(nome, cidade))
                .findFirst();
        if (existente.isPresent()) {
            if (!existente.get().isAtivo()) {
                throw new RegraDeNegocioException("O bairro " + nome + " está desativado pelo administrador. Não é possível registrar aqui.");
            }
            return existente.get();
        }
        return repository.save(new Bairro(nome, cidade));
    }

    private static String limitar(String texto) {
        String limpo = texto.trim();
        return limpo.length() > 80 ? limpo.substring(0, 80) : limpo;
    }

    private void exigirAdmin(String email) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        if (usuario.getPapel() != Papel.ADMIN) {
            throw new AcessoNegadoException("Só o administrador pode cadastrar ou desativar bairros.");
        }
    }
}
