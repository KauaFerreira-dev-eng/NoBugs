package br.uepb.nobugs.repository;

import br.uepb.nobugs.model.Categoria;
import br.uepb.nobugs.model.Ocorrencia;
import br.uepb.nobugs.model.Orgao;
import br.uepb.nobugs.model.Status;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** O Spring Data cria sozinho save(), findAll() e também findByAutorId(...) só pelo nome do método. */
public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {

    List<Ocorrencia> findByAutorId(Long autorId);
    
    List<Ocorrencia> findByOrgao(Orgao orgao);

    /** Ocorrências principais (não relatos) da categoria que ainda não estão resolvidas: candidatas a receber um relato repetido. */
    List<Ocorrencia> findByCategoriaAndStatusNotAndPrincipalIsNull(Categoria categoria, Status status);

    /** Relatos repetidos vinculados à principal, do mais antigo para o mais recente. */
    List<Ocorrencia> findByPrincipalIdOrderByCriadoEmAsc(Long principalId);

}
