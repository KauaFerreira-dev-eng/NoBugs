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

/** Cada classificação de risco de uma ocorrência: de qual nível para qual, quem fez e quando. Vira uma tabela no banco. */
@Entity
@Table(name = "historico_risco")
public class HistoricoRisco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ocorrenciaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Risco riscoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Risco riscoNovo;

    @Column(nullable = false)
    private String autor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Papel papelAutor;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    /** Construtor vazio exigido pelo JPA. */
    protected HistoricoRisco() {
    }

    public HistoricoRisco(Long ocorrenciaId, Risco riscoAnterior, Risco riscoNovo, String autor, Papel papelAutor) {
        this.ocorrenciaId = ocorrenciaId;
        this.riscoAnterior = riscoAnterior;
        this.riscoNovo = riscoNovo;
        this.autor = autor;
        this.papelAutor = papelAutor;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getOcorrenciaId() { return ocorrenciaId; }
    public Risco getRiscoAnterior() { return riscoAnterior; }
    public Risco getRiscoNovo() { return riscoNovo; }
    public String getAutor() { return autor; }
    public Papel getPapelAutor() { return papelAutor; }
    public LocalDateTime getDataHora() { return dataHora; }
}
