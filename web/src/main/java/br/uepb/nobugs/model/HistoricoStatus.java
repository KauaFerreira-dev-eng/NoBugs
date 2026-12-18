package br.uepb.nobugs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Registro de cada mudança de status: de qual para qual, quem mudou e quando. Vira uma tabela no banco. */
@Entity
@Table(name = "historico_status")
public class HistoricoStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ocorrenciaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status statusNovo;

    @Column(nullable = false)
    private String autor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Papel papelAutor;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    /** Construtor vazio exigido pelo JPA. */
    protected HistoricoStatus() {
    }

    public HistoricoStatus(Long ocorrenciaId, Status statusAnterior, Status statusNovo,
                           String autor, Papel papelAutor) {
        this.ocorrenciaId = ocorrenciaId;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.autor = autor;
        this.papelAutor = papelAutor;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getOcorrenciaId() { return ocorrenciaId; }
    public Status getStatusAnterior() { return statusAnterior; }
    public Status getStatusNovo() { return statusNovo; }
    public String getAutor() { return autor; }
    public Papel getPapelAutor() { return papelAutor; }
    public LocalDateTime getDataHora() { return dataHora; }
}
