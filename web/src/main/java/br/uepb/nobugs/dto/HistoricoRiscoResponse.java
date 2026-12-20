package br.uepb.nobugs.dto;

import br.uepb.nobugs.model.HistoricoRisco;
import br.uepb.nobugs.model.Papel;
import br.uepb.nobugs.model.Risco;
import java.time.LocalDateTime;

/** Uma classificação de risco já feita: de qual nível para qual, por quem e quando. */
public record HistoricoRiscoResponse(
        Risco riscoAnterior,
        Risco riscoNovo,
        String autor,
        Papel papelAutor,
        LocalDateTime dataHora) {

    public static HistoricoRiscoResponse from(HistoricoRisco h) {
        return new HistoricoRiscoResponse(h.getRiscoAnterior(), h.getRiscoNovo(),
                h.getAutor(), h.getPapelAutor(), h.getDataHora());
    }
}
