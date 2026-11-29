package test;

import model.*;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class UsuarioTest {

    private final LocalDateTime inicio = LocalDateTime.of(2026, 11, 20, 10 ,0);

    @Test
    public void recargaZeroERecusadaESaldoNaoMuda() {
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());
        assertThrows(RegraDeNegocioException.class,
                () -> ana.recarregar(BigDecimal.ZERO, inicio));

        assertEquals(0, BigDecimal.ZERO.compareTo(ana.getSaldo()));
    }

    @Test
    public void duasRecargasSomamNoSaldo() {
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());

        ana.recarregar(new BigDecimal("50.00"), inicio);
        ana.recarregar(new BigDecimal("10.00"), inicio.plusHours(1));

        assertEquals(0, new BigDecimal("60.00").compareTo(ana.getSaldo()));
    }

    @Test
    public void nomeEmBrancoERecusado() {
        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> new Usuario(" ", "ana@email.com", new Avulso()));

        assertEquals("Nome obrigatório.", e.getMessage());
    }

    @Test
    public void emailEmBrancoERecusado() {
        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> new Usuario("Ana", " ", new Avulso()));

        assertEquals("Email obrigatório.", e.getMessage());
    }

    @Test
    public void planoNuloERecusado() {
        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> new Usuario("Ana", "ana@email.com", null));

        assertEquals("Plano obrigatório.", e.getMessage());
    }

    @Test
    public void recargaNegativaERecusadaESaldoNaoMuda() {
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());

        assertThrows(RegraDeNegocioException.class,
                () -> ana.recarregar(new BigDecimal("-5.00"), inicio));

        assertEquals(0, BigDecimal.ZERO.compareTo(ana.getSaldo()));
    }

    @Test
    public void extratoSemLancamentos() {
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());

        assertTrue(ana.emitirExtrato().contains("Nenhum lançamento"));
    }

    @Test
    public void extratoSaiEmOrdemCronologicaMesmoComRecargasForaDeOrdem() {
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());
        ana.recarregar(new BigDecimal("50.00"), inicio.plusHours(1));
        ana.recarregar(new BigDecimal("10.00"), inicio.minusHours(1));

        String extrato = ana.emitirExtrato();

        assertTrue(extrato.contains("09:00"));
        assertTrue(extrato.indexOf("09:00") < extrato.indexOf("11:00"));
    }

    @Test
    public void ultimoSaldoDoExtratoEIgualAoSaldoDoUsuario() {
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        BicicletaEletrica bicicleta = new BicicletaEletrica("BE-1", "Caloi", origem, 80);
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());
        ana.recarregar(new BigDecimal("50.00"), inicio.minusHours(1));
        Viagem viagem = new Viagem(ana, bicicleta, inicio);
        viagem.encerrar(destino, inicio.plusMinutes(25));

        String extrato = ana.emitirExtrato();

        assertTrue(extrato.contains("Saldo: R$ " + String.format("%.2f", ana.getSaldo())));
        assertTrue(extrato.contains(String.format("%.2f", viagem.getValorPago())));
    }

    @Test
    public void concluirViagemDeOutroUsuarioERecusado() {
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bicicleta = new BicicletaMecanica("BM-1", "Caloi", estacao);
        Usuario ana = new Usuario("Ana", "ana@email.com", new Avulso());
        Usuario bruno = new Usuario("Bruno", "bruno@email.com", new Avulso());
        ana.recarregar(new BigDecimal("50.00"), inicio.minusHours(1));
        Viagem viagemDaAna = new Viagem(ana, bicicleta, inicio);

        assertThrows(RegraDeNegocioException.class, () -> bruno.concluirViagem(viagemDaAna));
        assertTrue(ana.temViagemEmAndamento());
        assertEquals(0, BigDecimal.ZERO.compareTo(bruno.getSaldo()));
    }

}
