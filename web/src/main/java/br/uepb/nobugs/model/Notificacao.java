package br.uepb.nobugs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Aviso para o morador (RF13), criado quando o status de uma ocorrência dele muda. */
@Entity
@Table(name = "notificacoes")
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private Long ocorrenciaId;

    @Column(nullable = false, length = 300)
    private String mensagem;

    @Column(nullable = false)
    private boolean lida;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    /** Construtor vazio exigido pelo JPA. */
    protected Notificacao() {
    }

    public Notificacao(Long usuarioId, Long ocorrenciaId, String mensagem) {
        this.usuarioId = usuarioId;
        this.ocorrenciaId = ocorrenciaId;
        this.mensagem = mensagem;
        this.lida = false;
        this.criadaEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public Long getOcorrenciaId() { return ocorrenciaId; }
    public String getMensagem() { return mensagem; }
    public boolean isLida() { return lida; }
    public LocalDateTime getCriadaEm() { return criadaEm; }

    public void marcarComoLida() { this.lida = true; }
}
