package br.uepb.nobugs.controller;

import br.uepb.nobugs.dto.ContagemNotificacoesResponse;
import br.uepb.nobugs.dto.HistoricoStatusResponse;
import br.uepb.nobugs.dto.MudancaStatusRequest;
import br.uepb.nobugs.dto.NotificacaoResponse;
import br.uepb.nobugs.dto.OcorrenciaResponse;
import br.uepb.nobugs.service.StatusService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {

    private final StatusService service;

    public StatusController(StatusService service) {
        this.service = service;
    }

    /**
     * PATCH /ocorrencias/{id}/status: avança o status uma etapa. Só ORGAO e ADMIN.
     * 401 sem login, 403 sem permissão, 404 se não existe, 400 se o status for inválido
     * e 409 se pular etapa, voltar ou repetir (nada é alterado).
     */
    @PatchMapping("/ocorrencias/{id}/status")
    public OcorrenciaResponse mudarStatus(@PathVariable Long id,
                                          @Valid @RequestBody MudancaStatusRequest request,
                                          Authentication autenticacao) {
        return OcorrenciaResponse.from(service.mudarStatus(id, request.status(), autenticacao.getName()));
    }

    /** GET /ocorrencias/{id}/historico-status: em ordem cronológica. O morador só vê as suas. */
    @GetMapping("/ocorrencias/{id}/historico-status")
    public List<HistoricoStatusResponse> historico(@PathVariable Long id, Authentication autenticacao) {
        return service.historico(id, autenticacao.getName()).stream().map(HistoricoStatusResponse::from).toList();
    }

    /** GET /notificacoes: avisos do usuário logado (RF13). */
    @GetMapping("/notificacoes")
    public List<NotificacaoResponse> notificacoes(Authentication autenticacao) {
        return service.notificacoesDe(autenticacao.getName()).stream().map(NotificacaoResponse::from).toList();
    }

    /** GET /notificacoes/nao-lidas: quantos avisos ainda não foram lidos (número do cabeçalho). */
    @GetMapping("/notificacoes/nao-lidas")
    public ContagemNotificacoesResponse naoLidas(Authentication autenticacao) {
        return new ContagemNotificacoesResponse(service.contarNaoLidas(autenticacao.getName()));
    }

    /** PATCH /notificacoes/{id}/lida: marca um aviso como lido. */
    @PatchMapping("/notificacoes/{id}/lida")
    public NotificacaoResponse marcarComoLida(@PathVariable Long id, Authentication autenticacao) {
        return NotificacaoResponse.from(service.marcarComoLida(id, autenticacao.getName()));
    }
}
