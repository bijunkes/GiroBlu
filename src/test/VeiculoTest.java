package test;

import model.*;
import org.junit.Test;

import static org.junit.Assert.*;

public class VeiculoTest {

    @Test
    public void liberarRetiradaDaEstacaoEMarcaEmUso() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        bicicleta.liberar();

        assertEquals(EstadoVeiculo.EM_USO, bicicleta.getEstado());
        assertNull(bicicleta.getEstacao());
        assertEquals(5, estacao.getVagasLivres());
    }

    @Test
    public void eletricoComMenosDe20PorcentoNaoLiberado() {
        Estacao estacao = new Estacao("Prainha", 5);
        PatineteEletrico patinete = new PatineteEletrico("PE-1", "Caloi", estacao, 19);

        assertThrows(RegraDeNegocioException.class, () -> patinete.liberar());
        assertEquals(EstadoVeiculo.DISPONIVEL, patinete.getEstado());
    }

    @Test
    public void eletricoComExatamente20PorcentoLiberado() {
        Estacao estacao = new Estacao("Prainha", 5);
        PatineteEletrico patinete = new PatineteEletrico("PE-1", "Caloi", estacao, 20);
        patinete.liberar();

        assertEquals(EstadoVeiculo.EM_USO, patinete.getEstado());
    }

    @Test
    public void devolverDescontaABateriaDaBicicletaEletrica() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        BicicletaEletrica bicicleta = new BicicletaEletrica("BE-1", "Caloi", origem, 80);
        bicicleta.liberar();
        bicicleta.devolver(destino, 25);

        assertEquals(55, bicicleta.getBateria());
    }

    @Test
    public void devolverDescontaABateriaDoPatinete() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        PatineteEletrico patinete = new PatineteEletrico("PE-1", "Caloi", origem, 100);
        patinete.liberar();
        patinete.devolver(destino, 10);

        assertEquals(80, patinete.getBateria());
    }

    @Test
    public void bateriaNuncaFicaAbaixoDeZero() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        PatineteEletrico patinete = new PatineteEletrico("PE-1", "Caloi", origem, 20);
        patinete.liberar();
        patinete.devolver(destino, 30);

        assertEquals(0, patinete.getBateria());
    }

    @Test
    public void recarregarVoltaABateriaPara100() {
        Estacao estacao = new Estacao("Prainha", 5);
        PatineteEletrico patinete = new PatineteEletrico("PE-1", "Caloi", estacao, 30);
        patinete.recarregar();

        assertEquals(100, patinete.getBateria());
    }

    @Test
    public void recarregarVeiculoEmUsoERecusado() {
        Estacao estacao = new Estacao("Prainha", 5);
        PatineteEletrico patinete = new PatineteEletrico("PE-1", "Caloi", estacao, 50);
        patinete.liberar();

        assertThrows(RegraDeNegocioException.class, () -> patinete.recarregar());
        assertEquals(50, patinete.getBateria());
    }

    @Test
    public void recarregarBicicletaMecanicaERecusado() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class, () -> bicicleta.recarregar());

        assertEquals("Este veículo não possui bateria.", e.getMessage());
    }

    @Test
    public void manutencaoMudaOEstadoEDepoisVoltaADisponivel() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        bicicleta.enviarParaManutencao();

        assertEquals(EstadoVeiculo.EM_MANUTENCAO, bicicleta.getEstado());

        bicicleta.concluirManutencao();
        assertEquals(EstadoVeiculo.DISPONIVEL, bicicleta.getEstado());
    }

    @Test
    public void veiculoEmUsoNaoVaiParaManutencao() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        bicicleta.liberar();

        assertThrows(RegraDeNegocioException.class, () -> bicicleta.enviarParaManutencao());
        assertEquals(EstadoVeiculo.EM_USO, bicicleta.getEstado());
    }

    @Test
    public void veiculoEmManutencaoNaoELiberadoEContinuaOcupandoVaga() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        bicicleta.enviarParaManutencao();

        assertEquals(4, estacao.getVagasLivres());
        assertEquals(0, estacao.getDisponiveis().size());
        assertThrows(RegraDeNegocioException.class, () -> bicicleta.liberar());
        assertEquals(EstadoVeiculo.EM_MANUTENCAO, bicicleta.getEstado());
    }

    @Test
    public void concluirManutencaoSemEstarEmManutencaoERecusado() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);

        assertThrows(RegraDeNegocioException.class, () -> bicicleta.concluirManutencao());
        assertEquals(EstadoVeiculo.DISPONIVEL, bicicleta.getEstado());
    }

    @Test
    public void devolverEmEstacaoLotadaERecusado() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao lotada = new Estacao("FURB", 1);
        new BicicletaMecanica("BM-2", "Outra", lotada);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", origem);
        bicicleta.liberar();

        assertThrows(RegraDeNegocioException.class, () -> bicicleta.devolver(lotada, 10));
        assertEquals(EstadoVeiculo.EM_USO, bicicleta.getEstado());
        assertNull(bicicleta.getEstacao());

        Estacao outra = new Estacao("Centro", 5);
        bicicleta.devolver(outra, 10);
        assertEquals(EstadoVeiculo.DISPONIVEL, bicicleta.getEstado());
    }

    @Test
    public void bateriaInvalidaERecusadaENaoOcupaVaga() {
        Estacao estacao = new Estacao("Prainha", 1);

        assertThrows(RegraDeNegocioException.class, () -> new PatineteEletrico("PE-1", "Caloi", estacao, 150));
        assertTrue(estacao.temVaga());
        assertEquals(1, estacao.getVagasLivres());
    }

    @Test
    public void descricaoDaMecanicaNaoMostraBateria() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);

        assertEquals("Bicicleta mecânica BM-1 - Caloi", bicicleta.descricao());
    }

    @Test
    public void descricaoDaEletricaMostraABateriaAtual() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        BicicletaEletrica bicicleta = new BicicletaEletrica("BM-1", "Caloi", origem, 80);
        bicicleta.liberar();
        bicicleta.devolver(destino, 25);

        assertTrue(bicicleta.descricao().contains("bateria 55%"));
    }

    @Test
    public void somentePatineteNaoConcedeDescontoUniversitario() {
        Estacao estacao = new Estacao("Prainha", 5);
        PatineteEletrico patinete = new PatineteEletrico("PE-1", "Caloi", estacao, 80);
        BicicletaEletrica bicicletaEletrica = new BicicletaEletrica("BE-1", "Caloi", estacao, 80);;
        BicicletaMecanica bicicletaMecanica = new BicicletaMecanica("BM-1", "Caloi", estacao);

        assertFalse(patinete.concedeDescontoUniversitario());
        assertTrue(bicicletaEletrica.concedeDescontoUniversitario());
        assertTrue(bicicletaMecanica.concedeDescontoUniversitario());
    }
}
