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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    /**
     * RN04, relato repetido: se esta ocorrência é relato do mesmo problema de outra, aponta para a principal.
     * Nulo nas ocorrências principais. Coluna ocorrencia_principal_id (ver db/01_schema.sql).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ocorrencia_principal_id")
    private Ocorrencia principal;

    /** Relatos vinculados a esta ocorrência principal. Quem grava o vínculo é o vincularA(). */
    @OneToMany(mappedBy = "principal")
    private List<Ocorrencia> relatos = new ArrayList<>();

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
    public Ocorrencia getPrincipal() { return principal; }
    public List<Ocorrencia> getRelatos() { return relatos; }

    /** Verdadeiro se esta ocorrência é um relato repetido de outra (RN04). */
    public boolean isRelato() { return principal != null; }

    /** Verdadeiro se a ocorrência tem latitude e longitude (sem elas, não dá para medir a distância). */
    public boolean temCoordenadas() { return latitude != null && longitude != null; }

    /** Distância em metros até um ponto (fórmula de Haversine). Só use com temCoordenadas() verdadeiro. */
    public double distanciaEmMetros(double lat, double lng) {
        final double raioDaTerraEmMetros = 6_371_000.0;
        double dLat = Math.toRadians(lat - latitude);
        double dLng = Math.toRadians(lng - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(lat))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * raioDaTerraEmMetros * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }

    /**
     * Torna esta ocorrência um relato da principal: ela herda o status e o órgão da principal e não abre
     * atendimento próprio. Quem chama (o service) confere se a principal está aberta, é principal e é da mesma categoria.
     */
    public void vincularA(Ocorrencia principal) {
        this.principal = principal;
        this.status = principal.getStatus();
        this.orgao = principal.getOrgao();
        principal.relatos.add(this);
    }

    /** Troca o status. Quem chama (o StatusService) é que confere a ordem, a permissão e registra o histórico. */
    public void mudarStatus(Status novoStatus) {
        this.status = novoStatus;
    }

    /** Troca o nível de risco. Quem chama (o service) confere permissão, a regra do risco e registra o histórico. */
    public void reclassificarRisco(Risco novoRisco) {
        this.risco = novoRisco;
    }

    /** Troca o órgão responsável. Quem chama (o service) é que confere permissão e registra o histórico. */
    public void reatribuirOrgao(Orgao novoOrgao) {
        this.orgao = novoOrgao;
    }
}
