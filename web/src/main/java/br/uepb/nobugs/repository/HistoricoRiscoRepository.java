package br.uepb.nobugs.repository;

import br.uepb.nobugs.model.HistoricoRisco;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoricoRiscoRepository extends JpaRepository<HistoricoRisco, Long> {
    /** Classificação mais recente primeiro. */
    List<HistoricoRisco> findByOcorrenciaIdOrderByDataHoraDesc(Long ocorrenciaId);
}
