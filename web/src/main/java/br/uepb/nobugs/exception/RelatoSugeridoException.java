package br.uepb.nobugs.exception;

/**
 * RN04: já existe ocorrência aberta da mesma categoria a até 50 m. A tela precisa perguntar ao morador
 * se é o mesmo problema antes de registrar. Vira HTTP 409 com código RELATO_SUGERIDO.
 */
public class RelatoSugeridoException extends RuntimeException {

    private final String protocoloSugerido;
    private final String categoria;
    private final long distanciaMetros;

    public RelatoSugeridoException(String protocoloSugerido, String categoria, long distanciaMetros) {
        super("Já existe uma ocorrência aberta da mesma categoria (" + categoria + ") a "
                + distanciaMetros + " m deste local. É o mesmo problema?");
        this.protocoloSugerido = protocoloSugerido;
        this.categoria = categoria;
        this.distanciaMetros = distanciaMetros;
    }

    public String getProtocoloSugerido() { return protocoloSugerido; }
    public String getCategoria() { return categoria; }
    public long getDistanciaMetros() { return distanciaMetros; }
}
