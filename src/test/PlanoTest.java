package test;

import model.*;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

public class PlanoTest {

    private final Estacao estacao = new Estacao("Prainha", 10);

    private void assertValor(String esperado, BigDecimal obtido) {
        assertEquals(0, new BigDecimal(esperado).compareTo(obtido));
    }

    @Test
    public void carlaAvulsoBiciletaMecanica12MinutosPaga280() {
        Veiculo bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        assertValor("2.80", new Avulso().calcularValor(bicicleta, 12));
    }

    @Test
    public void anaUniversitariaBicicletaEletrica25MinutosPaga475() {
        Veiculo bicicleta = new BicicletaEletrica("BE-1", "Caloi", estacao, 80);
        assertValor("4.75", new Universitario().calcularValor(bicicleta, 25));
    }

    @Test
    public void brunoMensalPatineteEletrico20Minutos200() {
        Veiculo patinete = new PatineteEletrico("PE-1", "Caloi", estacao, 100);
        assertValor("2.00", new Mensal().calcularValor(patinete, 20));
    }

    @Test
    public void diegoUniversitarioPatineteEletrico10Minutos700() {
        Veiculo patinete = new PatineteEletrico("PE-1", "Caloi", estacao, 100);
        assertValor("7.00", new Universitario().calcularValor(patinete, 10));
    }

    @Test
    public void evaMensalBicicletaMecanica10Minutos000() {
        Veiculo bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        assertValor("0.00", new Mensal().calcularValor(bicicleta, 10));
    }

}
