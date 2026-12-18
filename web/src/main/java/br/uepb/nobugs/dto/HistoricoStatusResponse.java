package br.uepb.nobugs.dto;

import br.uepb.nobugs.model.HistoricoStatus;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Status;
import java.time.LocalDateTime;

/** Uma mudança de status já realizada: de qual para qual, por quem e quando. */
public record HistoricoStatusResponse(
        Status statusAnterior,
        Status statusNovo,
        String autor,
        Papel papelAutor,
        LocalDateTime dataHora) {

    public static HistoricoStatusResponse from(HistoricoStatus h) {
        return new HistoricoStatusResponse(h.getStatusAnterior(), h.getStatusNovo(),
                h.getAutor(), h.getPapelAutor(), h.getDataHora());
    }
}
