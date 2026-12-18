package br.uepb.nobugs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Bairro cadastrado pelo administrador. Nunca é apagado: quando sai de uso, fica "desativado",
 * some da escolha do morador, mas as ocorrências antigas continuam ligadas a ele.
 */
@Entity
@Table(name = "bairros")
public class Bairro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(nullable = false, length = 80)
    private String cidade;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean ativo;

    /** Construtor vazio exigido pelo JPA. */
    protected Bairro() {
    }

    public Bairro(String nome, String cidade) {
        this.nome = nome.trim();
        this.cidade = cidade.trim();
        this.ativo = true;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCidade() { return cidade; }
    public boolean isAtivo() { return ativo; }

    public void desativar() { this.ativo = false; }
    public void reativar() { this.ativo = true; }

    /** Compara nome e cidade ignorando maiúsculas, acentos e espaços extras. */
    public boolean mesmoNomeNaCidade(String outroNome, String outraCidade) {
        return normalizar(nome).equals(normalizar(outroNome)) && normalizar(cidade).equals(normalizar(outraCidade));
    }

    /**
     * Chave para procurar um nome dentro de um texto: sem acento, minúscula, só letras e números,
     * com espaço antes e depois. Assim "Catolé" encontra " catole " em "Rua X, Catolé - Campina Grande".
     */
    public static String chaveDeBusca(String texto) {
        String sem = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return " " + sem.replaceAll("[^a-z0-9]+", " ").trim() + " ";
    }

    /** "Catolé" -> "catole"; "  Jardim   Tavares " -> "jardim tavares". */
    public static String normalizar(String texto) {
        String semAcento = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
