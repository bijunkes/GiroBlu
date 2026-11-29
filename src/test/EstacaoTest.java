package test;

import model.BicicletaMecanica;
import model.Estacao;
import model.EstadoVeiculo;
import model.RegraDeNegocioException;
import org.junit.Test;

import static org.junit.Assert.*;

public class EstacaoTest {

    @Test
    public void estacaoLotadaRecusaNovoVeiculo() {
        Estacao estacao = new Estacao("Prainha", 1);
        new BicicletaMecanica("BM-1", "Caloi", estacao);

        assertFalse(estacao.temVaga());
        assertThrows(RegraDeNegocioException.class, () -> new BicicletaMecanica("BM-2", "Caloi", estacao));
        assertEquals(0, estacao.getVagasLivres());
    }

    @Test
    public void nomeEmBrancoERecusado() {
        assertThrows(RegraDeNegocioException.class, () -> new Estacao(" ", 5));
        assertThrows(RegraDeNegocioException.class, () -> new Estacao(null, 5));
    }

    @Test
    public void vagasZeroOuNegativasSaoRecusadas() {
        assertThrows(RegraDeNegocioException.class, () -> new Estacao("Prainha", 0));
        assertThrows(RegraDeNegocioException.class, () -> new Estacao("Prainha", -1));
    }

    @Test
    public void vagasLivresDescontamOsVeiculosGuardados() {
        Estacao estacao = new Estacao("Prainha", 3);
        new BicicletaMecanica("BM-1", "Caloi", estacao);

        assertEquals(3, estacao.getVagas());
        assertEquals(2, estacao.getVagasLivres());
    }

    @Test
    public void disponiveisNaoIncluemVeiculoEmManutencao() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica emManutencao = new BicicletaMecanica("BM-1", "Caloi", estacao);
        BicicletaMecanica normal = new BicicletaMecanica("BM-2", "Caloi", estacao);
        emManutencao.enviarParaManutencao();

        assertEquals(1, estacao.getDisponiveis().size());
        assertTrue(estacao.getDisponiveis().contains(normal));
        assertFalse(estacao.getDisponiveis().contains(emManutencao));
        assertEquals(3, estacao.getVagasLivres());
    }

    @Test
    public void retirarVeiculoQueNaoEstaNaEstacaoERecusado() {
        Estacao a = new Estacao("Prainha", 5);
        Estacao b = new Estacao("FURB", 5);
        BicicletaMecanica veiculoDaB = new BicicletaMecanica("BM-1", "Caloi", b);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class, () -> a.retirar(veiculoDaB));
        assertEquals("Veículo não está na estação.", e.getMessage());
        assertEquals(4, b.getVagasLivres());
    }

    @Test
    public void temVagaAcompanhaAOcupacao() {
        Estacao estacao = new Estacao("Prainha", 1);
        assertTrue(estacao.temVaga());
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        bicicleta.liberar();

        assertTrue(estacao.temVaga());
    }

    @Test
    public void receberEmEstacaoLotadaERecusadoComMensagem() {
        Estacao lotada = new Estacao("FURB", 1);
        new BicicletaMecanica("BM-1", "Caloi", lotada);
        Estacao outra = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-2", "Caloi", outra);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class, () -> lotada.receber(bicicleta));
        assertEquals("Estação sem vagas.", e.getMessage());
    }
}
