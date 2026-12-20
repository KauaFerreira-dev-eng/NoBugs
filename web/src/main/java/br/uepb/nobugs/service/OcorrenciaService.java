package br.uepb.nobugs.service;

import br.uepb.nobugs.dto.OcorrenciaRequest;
import br.uepb.nobugs.exception.AcessoNegadoException;
import br.uepb.nobugs.exception.RecursoNaoEncontradoException;
import br.uepb.nobugs.exception.RegraDeNegocioException;
import br.uepb.nobugs.exception.RelatoSugeridoException;
import br.uepb.nobugs.model.Bairro;
import br.uepb.nobugs.model.Categoria;
import br.uepb.nobugs.model.HistoricoReatribuicao;
import br.uepb.nobugs.model.Ocorrencia;
import br.uepb.nobugs.model.Orgao;
import br.uepb.nobugs.model.HistoricoRisco;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Risco;
import br.uepb.nobugs.model.Status;
import br.uepb.nobugs.model.Usuario;
import br.uepb.nobugs.repository.HistoricoReatribuicaoRepository;
import br.uepb.nobugs.repository.HistoricoRiscoRepository;
import br.uepb.nobugs.repository.OcorrenciaRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras do cadastro, da consulta e da reatribuição de órgão das ocorrências. */
@Service
public class OcorrenciaService {

    private final HistoricoRiscoRepository historicoRiscoRepository;

    private final OcorrenciaRepository repository;
    private final HistoricoReatribuicaoRepository historicoRepository;
    private final UsuarioService usuarioService;
    private final BairroService bairroService;

    /** RN04: distância máxima, em metros, para considerar que um relato é do mesmo problema. */
    static final double DISTANCIA_MAXIMA_RELATO_METROS = 50.0;

    public OcorrenciaService(OcorrenciaRepository repository,
                             HistoricoReatribuicaoRepository historicoRepository,
                             UsuarioService usuarioService,
                             BairroService bairroService,
                             HistoricoRiscoRepository historicoRiscoRepository) {
        this.repository = repository;
        this.historicoRepository = historicoRepository;
        this.usuarioService = usuarioService;
        this.bairroService = bairroService;
        this.historicoRiscoRepository = historicoRiscoRepository;
    }

    /**
     * Salva a ocorrência do usuário logado e gera o número de protocolo (ex.: CO-2026-00001).
     * RN04: se já existe ocorrência aberta da mesma categoria a até 50 m, o registro só é gravado depois que o morador
     * confirma que é o mesmo problema. Sem resposta, recusa com RelatoSugeridoException (nada é gravado).
     * Confirmado, vira relato da principal (protocolo próprio, sem atendimento novo). Negado, vira ocorrência nova.
     */
    @Transactional
    public Ocorrencia registrar(OcorrenciaRequest request, String emailDoAutor) {
        Usuario autor = usuarioService.buscarPorEmail(emailDoAutor);
        Bairro bairro = bairroService.identificarOuCadastrar(request.endereco(), request.bairro(), request.cidade());
        String endereco = request.endereco() == null || request.endereco().isBlank()
                ? null
                : request.endereco().trim();
        Ocorrencia ocorrencia = new Ocorrencia(
                request.descricao().trim(),
                request.categoria(),
                endereco,
                request.latitude(),
                request.longitude(),
                autor,
                bairro);
        Optional<Ocorrencia> sugerida = relatoSugerido(request.categoria(), request.latitude(), request.longitude());
        if (sugerida.isPresent()) {
            Ocorrencia principal = sugerida.get();
            Boolean mesmoProblema = request.mesmoProblema();
            boolean confirmouAPrincipalMostrada = Boolean.TRUE.equals(mesmoProblema)
                    && request.protocoloSugerido() != null
                    && request.protocoloSugerido().equals(principal.getProtocolo());
            if (mesmoProblema == null || (Boolean.TRUE.equals(mesmoProblema) && !confirmouAPrincipalMostrada)) {
                long distancia = Math.round(principal.distanciaEmMetros(request.latitude(), request.longitude()));
                throw new RelatoSugeridoException(principal.getProtocolo(), principal.getCategoria().getNome(), distancia);
            }
            if (confirmouAPrincipalMostrada) {
                ocorrencia.vincularA(principal);
            }
        }
        ocorrencia = repository.save(ocorrencia);
        ocorrencia.setProtocolo(String.format("CO-%d-%05d", ocorrencia.getCriadoEm().getYear(), ocorrencia.getId()));
        return ocorrencia;
    }

    /** "Minhas ocorrências": só as do usuário logado. */
    @Transactional(readOnly = true)
    public List<Ocorrencia> listarDoAutor(String emailDoAutor) {
        Usuario autor = usuarioService.buscarPorEmail(emailDoAutor);
        return ordenar(repository.findByAutorId(autor.getId()));
    }

    /**
     * Lista para a equipe. Funcionário de órgão vê só as ocorrências do próprio órgão (o filtro pedido é
     * ignorado); o administrador vê todas ou filtra por órgão.
     * Depois de uma reatribuição, a ocorrência deixa de aparecer para o órgão antigo.
     */
    @Transactional(readOnly = true)
    public List<Ocorrencia> listar(Orgao filtroPedido, String emailDoUsuario) {
        return listar(filtroPedido, null, emailDoUsuario);
    }

    /** Igual ao listar acima, e ainda filtra por bairro (ID) quando ele é informado. */
    @Transactional(readOnly = true)
    public List<Ocorrencia> listar(Orgao filtroPedido, Long bairroId, String emailDoUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailDoUsuario);
        Orgao filtro = filtroPedido;
        if (usuario.getPapel() == Papel.ORGAO) {
            if (usuario.getOrgao() == null) {
                throw new AcessoNegadoException("Seu usuário não está vinculado a nenhum órgão.");
            }
            filtro = usuario.getOrgao();
        }
    final Orgao orgaoFiltrado = filtro;
    List<Ocorrencia> ocorrencias = (orgaoFiltrado == null)
        ? repository.findAll()
        : repository.findByOrgao(orgaoFiltrado);
    return ordenar(ocorrencias.stream()
        .filter(o -> !o.isRelato())
        .filter(o -> bairroId == null || (o.getBairro() != null && bairroId.equals(o.getBairro().getId())))
        .toList());
    }

    /**
     * Troca o órgão responsável pela ocorrência e registra no histórico quem fez e quando.
     * Só ORGAO e ADMIN podem trocar (o SecurityConfig já barra antes; aqui é a segunda trava).
     */
    @Transactional
    public Ocorrencia reatribuirOrgao(Long id, Orgao novoOrgao, String emailDoAutor) {
        Usuario autor = usuarioService.buscarPorEmail(emailDoAutor);
        if (!autor.getPapel().podeReatribuirOrgao()) {
            throw new AcessoNegadoException("Só o órgão público ou o administrador pode trocar o órgão responsável.");
        }
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada."));
        if (autor.getPapel() == Papel.ORGAO && autor.getOrgao() != ocorrencia.getOrgao()) {
            throw new AcessoNegadoException("Esta ocorrência pertence a outro órgão.");
        }
        if (ocorrencia.isRelato()) {
            throw new RegraDeNegocioException("Este é um relato repetido: o órgão acompanha a ocorrência principal "
                    + ocorrencia.getPrincipal().getProtocolo() + ".");
        }
        Orgao anterior = ocorrencia.getOrgao();
        if (anterior == novoOrgao) {
            throw new RegraDeNegocioException("A ocorrência já está com esse órgão.");
        }
        ocorrencia.reatribuirOrgao(novoOrgao);
        historicoRepository.save(new HistoricoReatribuicao(id, anterior, novoOrgao, autor.getNome(), autor.getPapel()));
        for (Ocorrencia relato : ocorrencia.getRelatos()) {
            Orgao anteriorDoRelato = relato.getOrgao();
            relato.reatribuirOrgao(novoOrgao);
            historicoRepository.save(new HistoricoReatribuicao(relato.getId(), anteriorDoRelato, novoOrgao,
                    autor.getNome(), autor.getPapel()));
        }
        return ocorrencia;
    }

    /** Relatos repetidos de uma ocorrência principal, com quem reportou. Só ORGAO e ADMIN (o órgão, só do próprio). */
    @Transactional(readOnly = true)
    public List<Ocorrencia> relatosDe(Long id, String emailDoUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailDoUsuario);
        if (usuario.getPapel() == Papel.MORADOR) {
            throw new AcessoNegadoException("Só o órgão público ou o administrador pode ver quem reportou.");
        }
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada."));
        if (usuario.getPapel() == Papel.ORGAO && usuario.getOrgao() != ocorrencia.getOrgao()) {
            throw new AcessoNegadoException("Esta ocorrência pertence a outro órgão.");
        }
        return repository.findByPrincipalIdOrderByCriadoEmAsc(id);
    }

    /**
     * RN04: a principal mais próxima entre as abertas (não resolvidas), não relato e da mesma categoria, a até 50 m.
     * Sem categoria ou sem coordenadas, não há o que comparar: nada é sugerido. Outra categoria nunca é sugerida.
     */
    private Optional<Ocorrencia> relatoSugerido(Categoria categoria, Double latitude, Double longitude) {
        if (categoria == null || latitude == null || longitude == null) {
            return Optional.empty();
        }
        return repository.findByCategoriaAndStatusNotAndPrincipalIsNull(categoria, Status.RESOLVIDA).stream()
                .filter(Ocorrencia::temCoordenadas)
                .filter(o -> o.distanciaEmMetros(latitude, longitude) <= DISTANCIA_MAXIMA_RELATO_METROS)
                .min(Comparator.comparingDouble(o -> o.distanciaEmMetros(latitude, longitude)));
    }

    /**
     * Classifica o risco da ocorrência (RF04). Só o órgão responsável ou o administrador; o funcionário só das do
     * próprio órgão. Não dá para voltar para NAO_CLASSIFICADO, nem gravar o mesmo nível. Fica no histórico.
     * O relato repetido herda o risco da principal, por isso a troca vale para os relatos também.
     */
    @Transactional
    public Ocorrencia reclassificarRisco(Long id, Risco novoRisco, String emailDoAutor) {
        Usuario autor = usuarioService.buscarPorEmail(emailDoAutor);
        if (!autor.getPapel().podeReatribuirOrgao()) {
            throw new AcessoNegadoException("Só o órgão público ou o administrador pode classificar o risco.");
        }
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada."));
        if (autor.getPapel() == Papel.ORGAO && autor.getOrgao() != ocorrencia.getOrgao()) {
            throw new AcessoNegadoException("Esta ocorrência pertence a outro órgão.");
        }
        if (ocorrencia.isRelato()) {
            throw new RegraDeNegocioException("Este é um relato repetido: o risco é definido na ocorrência principal "
                    + ocorrencia.getPrincipal().getProtocolo() + ".");
        }
        if (novoRisco == Risco.NAO_CLASSIFICADO) {
            throw new RegraDeNegocioException("Escolha BAIXO, MÉDIO ou ALTO. Não é possível voltar para não classificado.");
        }
        Risco anterior = ocorrencia.getRisco();
        if (anterior == novoRisco) {
            throw new RegraDeNegocioException("A ocorrência já está com esse nível de risco.");
        }
        ocorrencia.reclassificarRisco(novoRisco);
        for (Ocorrencia relato : ocorrencia.getRelatos()) {
            relato.reclassificarRisco(novoRisco);
        }
        historicoRiscoRepository.save(new HistoricoRisco(id, anterior, novoRisco, autor.getNome(), autor.getPapel()));
        return ocorrencia;
    }

    /** Histórico de classificações de risco. Só o órgão da ocorrência e o administrador veem. */
    @Transactional(readOnly = true)
    public List<HistoricoRisco> historicoDeRisco(Long id, String emailDoUsuario) {
        Usuario usuario = usuarioService.buscarPorEmail(emailDoUsuario);
        Ocorrencia ocorrencia = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada."));
        boolean podeVer = usuario.getPapel() == Papel.ADMIN
                || (usuario.getPapel() == Papel.ORGAO && usuario.getOrgao() == ocorrencia.getOrgao());
        if (!podeVer) {
            throw new AcessoNegadoException("Esta ocorrência pertence a outro órgão.");
        }
        return historicoRiscoRepository.findByOcorrenciaIdOrderByDataHoraDesc(id);
    }

    /** Histórico de trocas de órgão da ocorrência, da mais recente para a mais antiga. */
    @Transactional(readOnly = true)
    public List<HistoricoReatribuicao> historicoDeReatribuicoes(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Ocorrência não encontrada.");
        }
        return historicoRepository.findByOcorrenciaIdOrderByDataHoraDesc(id);
    }

    /** Risco alto primeiro e, dentro do mesmo risco, as mais recentes primeiro (RF04). */
    private List<Ocorrencia> ordenar(List<Ocorrencia> ocorrencias) {
        return ocorrencias.stream()
                .sorted(Comparator.comparing(Ocorrencia::getRisco).reversed()
                        .thenComparing(Ocorrencia::getCriadoEm, Comparator.reverseOrder()))
                .toList();
    }
}
