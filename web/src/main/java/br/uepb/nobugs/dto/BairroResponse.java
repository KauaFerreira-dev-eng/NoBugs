package br.uepb.nobugs.dto;

import br.uepb.nobugs.model.Bairro;

/** Um bairro como a tela mostra. */
public record BairroResponse(Long id, String nome, String cidade, boolean ativo) {

    public static BairroResponse from(Bairro b) {
        return new BairroResponse(b.getId(), b.getNome(), b.getCidade(), b.isAtivo());
    }
}
