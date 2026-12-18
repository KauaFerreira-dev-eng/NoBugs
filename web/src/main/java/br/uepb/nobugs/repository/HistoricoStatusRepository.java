package br.uepb.nobugs.repository;

import br.uepb.nobugs.model.HistoricoStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoricoStatusRepository extends JpaRepository<HistoricoStatus, Long> {

    /** Ordem cronológica: a mudança mais antiga primeiro. */
    List<HistoricoStatus> findByOcorrenciaIdOrderByDataHoraAscIdAsc(Long ocorrenciaId);
}
