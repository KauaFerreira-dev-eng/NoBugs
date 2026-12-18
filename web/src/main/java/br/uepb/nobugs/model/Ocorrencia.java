package br.uepb.nobugs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.FetchType;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Uma ocorrência de problema urbano registrada por um morador. Vira uma tabela no banco. */
@Entity
@Table(name = "ocorrencias")
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String protocolo;

    @Column(nullable = false, length = 500)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Risco risco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Orgao orgao;

    private String endereco;
    private Double latitude;
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    /** Bairro da ocorrência. Nulo só em ocorrências antigas, cadastradas antes do bairro existir. */
    @ManyToOne
    @JoinColumn(name = "bairro_id")
    private Bairro bairro;

    /** Quem registrou a ocorrência (base do "Minhas ocorrências"). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id")
    private Usuario autor;

    /** Construtor vazio exigido pelo JPA. */
    protected Ocorrencia() {
    }

    public Ocorrencia(String descricao, Categoria categoria,
                      String endereco, Double latitude, Double longitude, Usuario autor, Bairro bairro) {
        this.autor = autor;
        this.bairro = bairro;
        this.descricao = descricao;
        this.categoria = categoria;
        this.orgao = categoria.getOrgao();   // RN01: o órgão vem da categoria
        this.risco = Risco.NAO_CLASSIFICADO; // RF04: quem classifica é o órgão, depois
        this.endereco = endereco;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = Status.REGISTRADA;
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getProtocolo() { return protocolo; }
    public void setProtocolo(String protocolo) { this.protocolo = protocolo; }
    public String getDescricao() { return descricao; }
    public Categoria getCategoria() { return categoria; }
    public Risco getRisco() { return risco; }
    public Orgao getOrgao() { return orgao; }
    public String getEndereco() { return endereco; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public Status getStatus() { return status; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public Usuario getAutor() { return autor; }
    public Bairro getBairro() { return bairro; }

    /** Troca o status. Quem chama (o StatusService) é que confere a ordem, a permissão e registra o histórico. */
    public void mudarStatus(Status novoStatus) {
        this.status = novoStatus;
    }

    /** Troca o órgão responsável. Quem chama (o service) é que confere permissão e registra o histórico. */
    public void reatribuirOrgao(Orgao novoOrgao) {
        this.orgao = novoOrgao;
    }
}
