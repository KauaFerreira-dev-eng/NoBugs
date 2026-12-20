package br.uepb.nobugs.repository;

import br.uepb.nobugs.model.Notificacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    /** Avisos do morador, o mais recente primeiro. */
    List<Notificacao> findByUsuarioIdOrderByCriadaEmDescIdDesc(Long usuarioId);

    /** Quantos avisos do morador ainda não foram lidos (contador do cabeçalho). */
    long countByUsuarioIdAndLidaFalse(Long usuarioId);
}
