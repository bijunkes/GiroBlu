package test;

import model.*;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class TipoPlanoTest {

    @Test
    public void avulsoCriaUmPlanoAvulso() {
        Plano plano = TipoPlano.AVULSO.criar();

        assertEquals(Avulso.class, plano.getClass());
    }

    @Test
    public void mensalCriaUmPlanoMensal() {
        Plano plano = TipoPlano.MENSAL.criar();

        assertEquals(Mensal.class, plano.getClass());
    }

    @Test
    public void universitarioCriaUmPlanoUniversitario() {
        Plano plano = TipoPlano.UNIVERSITARIO.criar();

        assertEquals(Universitario.class, plano.getClass());
    }

    @Test
    public void toStringDosPlanosMostraORotuloLegivel() {
        assertEquals("Avulso", TipoPlano.AVULSO.toString());
        assertEquals("Mensal", TipoPlano.MENSAL.toString());
        assertEquals("Universitário", TipoPlano.UNIVERSITARIO.toString());
    }

    @Test
    public void cadaChamadaDeCriarDevolveUmObjetoNovo() {
        Plano primeiro = TipoPlano.AVULSO.criar();
        Plano segundo = TipoPlano.AVULSO.criar();

        assertNotSame(primeiro, segundo);
    }

    @Test
    public void planoMensalCriadoPeloEnumCobraSoOsMinutosAlemDaFranquia() {
        Estacao estacao = new Estacao("Prainha", 5);
        PatineteEletrico patinete = new PatineteEletrico("PE-1", "Caloi", estacao, 60);
        Plano plano = TipoPlano.MENSAL.criar();
        BigDecimal valor = plano.calcularValor(patinete, 20);

        assertEquals(0, new BigDecimal("2.00").compareTo(valor));
    }
}