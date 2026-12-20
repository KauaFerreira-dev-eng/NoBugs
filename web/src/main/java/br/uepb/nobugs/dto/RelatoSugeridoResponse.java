package br.uepb.nobugs.dto;

/** Corpo do 409 RELATO_SUGERIDO: a tela mostra a pergunta e devolve a resposta com o protocolo confirmado. */
public record RelatoSugeridoResponse(
        String codigo,
        String mensagem,
        String protocoloSugerido,
        String categoria,
        long distanciaMetros) {
}
