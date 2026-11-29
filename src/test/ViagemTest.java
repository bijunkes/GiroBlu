package test;

import model.*;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class ViagemTest {

    private final LocalDateTime inicio = LocalDateTime.of(2026, 11, 20, 10, 0);

    @Test
    public void anaEncerraViagemPaga475() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        BicicletaEletrica bicicleta = new BicicletaEletrica("BE-1", "Caloi", origem, 80);
        Usuario ana = new Usuario("Ana", "ana@email.com", new Universitario());
        ana.recarregar(new BigDecimal("50.00"), LocalDateTime.of(2026, 11, 20, 9, 0));

        Viagem viagem = new Viagem(ana, bicicleta, inicio);
        viagem.encerrar(destino, inicio.plusMinutes(25));

        assertEquals(25, viagem.getDuracaoMinutos());
        assertEquals(new BigDecimal("4.75"), viagem.getValorPago());
        assertEquals(55, bicicleta.getBateria());
        assertEquals(new BigDecimal("45.25"), ana.getSaldo());
        assertFalse(ana.temViagemEmAndamento());
    }

    @Test
    public void recusaInicioSemSaldoMinimo() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());

        assertThrows(RegraDeNegocioException.class, () -> new Viagem(ana, bicicleta, inicio));
        assertFalse(ana.temViagemEmAndamento());
        assertEquals(EstadoVeiculo.DISPONIVEL, bicicleta.getEstado());
    }

    @Test
    public void veiculoEmManutencaoNaoPrendeUsuario() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());
        ana.recarregar(new BigDecimal("50.00"), inicio.minusHours(1));
        bicicleta.enviarParaManutencao();

        assertThrows(RegraDeNegocioException.class, () -> new Viagem(ana, bicicleta, inicio));
        assertFalse(ana.temViagemEmAndamento());
    }

    @Test
    public void terminoIgualAoInicioERecusado() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", origem);
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());
        ana.recarregar(new BigDecimal("50.00"), inicio.minusHours(1));
        Viagem viagem = new Viagem(ana, bicicleta, inicio);

        assertThrows(RegraDeNegocioException.class, () -> viagem.encerrar(destino, inicio));
        assertTrue(ana.temViagemEmAndamento());
        assertEquals(EstadoVeiculo.EM_USO, bicicleta.getEstado());
    }

    @Test
    public void encerrarDuasVezesRecusado() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", origem);
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());
        ana.recarregar(new BigDecimal("50.00"), inicio.minusHours(1));
        Viagem viagem = new Viagem(ana, bicicleta, inicio);
        viagem.encerrar(destino, inicio.plusMinutes(20));
        BigDecimal saldoDepois = ana.getSaldo();

        assertThrows(RegraDeNegocioException.class, () -> viagem.encerrar(destino, inicio.plusMinutes(20)));;
        assertEquals(saldoDepois, ana.getSaldo());
    }

    @Test
    public void destinoLotadoRecusaEViagemContinuaEmAndamento() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao lotada = new Estacao("FURB", 1);
        new BicicletaMecanica("BM-2", "Outra", lotada);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", origem);
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());
        ana.recarregar(new BigDecimal("50.00"), inicio.minusHours(1));
        Viagem viagem = new Viagem(ana, bicicleta, inicio);
        BigDecimal saldoAntes = ana.getSaldo();

        assertThrows(RegraDeNegocioException.class, () -> viagem.encerrar(lotada, inicio.plusMinutes(20)));;
        assertTrue(ana.temViagemEmAndamento());
        assertEquals(EstadoVeiculo.EM_USO, bicicleta.getEstado());
        assertFalse(viagem.isEncerrada());
        assertEquals(saldoAntes, ana.getSaldo());

        Estacao outra = new Estacao("Centro", 5);
        viagem.encerrar(outra, inicio.plusMinutes(10));
        assertTrue(viagem.isEncerrada());
    }

}
