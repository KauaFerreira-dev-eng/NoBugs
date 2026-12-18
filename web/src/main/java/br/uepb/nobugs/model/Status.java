package br.uepb.nobugs.model;

/** Situação da ocorrência. Toda ocorrência nasce como REGISTRADA. */
public enum Status {
    REGISTRADA,
    EM_ANALISE,
    EM_ANDAMENTO,
    RESOLVIDA;

    /** Único status permitido depois deste (a ordem é obrigatória). Vazio em RESOLVIDA, que é o fim. */
    public java.util.Optional<Status> proximo() {
        Status[] todos = values();
        return ordinal() + 1 < todos.length ? java.util.Optional.of(todos[ordinal() + 1]) : java.util.Optional.empty();
    }

    /** Só vale avançar exatamente uma etapa: não pula e não volta. */
    public boolean podeIrPara(Status novo) {
        return proximo().filter(p -> p == novo).isPresent();
    }
}
