package br.uepb.nobugs.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Testa RN01 (órgão vem da categoria) e o estado inicial da ocorrência. */
class OcorrenciaTest {

    private Ocorrencia nova(Categoria categoria) {
        Usuario autor = new Usuario("Ana", "ana@exemplo.com", "hash", Papel.MORADOR);
        return new Ocorrencia("Descrição", categoria, "Rua A", null, null, autor, null);
    }

    @Test
    void novaOcorrenciaNasceRegistradaENaoClassificada() {
        var o = nova(Categoria.BURACO);
        assertEquals(Status.REGISTRADA, o.getStatus());
        assertEquals(Risco.NAO_CLASSIFICADO, o.getRisco());
    }

    @Test
    void orgaoVemDaCategoria() {
        assertEquals(Orgao.OBRAS, nova(Categoria.BURACO).getOrgao());
        assertEquals(Orgao.LIMPEZA_URBANA, nova(Categoria.LIXO).getOrgao());
        assertEquals(Orgao.ILUMINACAO_PUBLICA, nova(Categoria.ILUMINACAO).getOrgao());
    }

    @Test
    void ocorrenciaGuardaQuemRegistrou() {
        var o = nova(Categoria.LIXO);
        assertEquals("ana@exemplo.com", o.getAutor().getEmail());
    }


    @Test
    void distanciaEntreDoisPontosEmMetros() {
        Usuario autor = new Usuario("Ana", "ana@exemplo.com", "hash", Papel.MORADOR);
        var o = new Ocorrencia("Descrição", Categoria.BURACO, null, -7.230, -35.880, autor, null);
        // 0,001 grau de latitude equivale a cerca de 111 m
        double d = o.distanciaEmMetros(-7.229, -35.880);
        assertTrue(d > 110 && d < 112, "distância: " + d);
        assertEquals(0.0, o.distanciaEmMetros(-7.230, -35.880), 1e-6);
    }

    @Test
    void vincularAHerdaStatusEOrgaoDaPrincipal() {
        var principal = nova(Categoria.LIXO);
        principal.mudarStatus(Status.EM_ANALISE);
        var relato = nova(Categoria.LIXO);
        relato.vincularA(principal);
        assertSame(principal, relato.getPrincipal());
        assertEquals(Status.EM_ANALISE, relato.getStatus());
        assertEquals(Orgao.LIMPEZA_URBANA, relato.getOrgao());
        assertTrue(relato.isRelato());
        assertFalse(principal.isRelato());
    }
}
