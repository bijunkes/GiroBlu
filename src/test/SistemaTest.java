package test;

import model.*;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class SistemaTest {

    private final LocalDateTime inicio = LocalDateTime.of(2026, 11, 20, 10, 0);

    private Sistema sistemaComViagemDaAna() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarEstacao("FURB", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_ELETRICA, "BE-1", "Caloi", "Prainha", 80);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Universitario());
        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio.minusHours(1));
        sistema.iniciarViagem("ana@email.com", "BE-1", inicio);
        sistema.encerrarViagem("ana@email.com", "FURB", inicio.plusMinutes(25));
        return sistema;
    }

    @Test
    public void estacaoDuplicadaERecusadaIgnorandoMaiusculas() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);

        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarEstacao("prainha", 3));
    }

    @Test
    public void fluxoDaAnaPeloSistemaCobra475() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarEstacao("FURB", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_ELETRICA, "BE-1", "Caloi", "Prainha", 80);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Universitario());
        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio.minusHours(1));

        Viagem viagem = sistema.iniciarViagem("ana@email.com", "BE-1", inicio);
        Viagem encerrada = sistema.encerrarViagem("ana@email.com", "FURB", inicio.plusMinutes(25));

        assertSame(viagem, encerrada);
        assertEquals(25, encerrada.getDuracaoMinutos());
        assertEquals(new BigDecimal("4.75"), encerrada.getValorPago());
    }

    @Test
    public void usuarioComEmailRepetidoERecusadoIgnorandoMaiusculas() {
        Sistema sistema = new Sistema();
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.cadastrarUsuario("Outra Ana", "ANA@EMAIL.COM", new Mensal()));

        assertEquals("Já existe um usuário com esse e-mail.", e.getMessage());
    }

    @Test
    public void veiculoComCodigoRepetidoERecusadoENaoOcupaVaga() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);
        int vagasLivresAntes = sistema.buscarEstacao("Prainha").getVagasLivres();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "bm-1", "Caloi", "Prainha", 100));
        assertEquals(vagasLivresAntes, sistema.buscarEstacao("Prainha").getVagasLivres());
        assertEquals("Já existe um veículo com esse código.", e.getMessage());
    }

    @Test
    public void veiculoEmEstacaoInexistenteERecusado() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Estação Fantasma", 100));
        assertEquals("Estação não encontrada.", e.getMessage());
        assertThrows(RegraDeNegocioException.class, () -> sistema.buscarVeiculo("BM-1"));
    }

    @Test
    public void buscarEstacaoInexistenteERecusado() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.buscarEstacao("Estação Fantasma"));

        assertEquals("Estação não encontrada.", e.getMessage());
    }

    @Test
    public void buscarUsuarioInexistenteERecusado() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.buscarUsuario("ninguem@email.com"));
        assertEquals("Usuário não encontrado.", e.getMessage());
    }

    @Test
    public void buscarVeiculoInexistenteERecusado() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.buscarVeiculo("XX-9"));
        assertEquals("Veículo não encontrado.", e.getMessage());
    }

    @Test
    public void encerrarSemViagemEmAndamentoERecusado() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("FURB", 5);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.encerrarViagem("ana@email.com", "FURB", inicio));
        assertEquals("O usuário não possui viagem em andamento.", e.getMessage());
    }

    @Test
    public void manutencaoPeloSistemaMudaOEstadoDoVeiculo() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);

        sistema.enviarParaManutencao("BM-1");
        assertEquals(EstadoVeiculo.EM_MANUTENCAO, sistema.buscarVeiculo("BM-1").getEstado());

        sistema.concluirManutencao("BM-1");
        assertEquals(EstadoVeiculo.DISPONIVEL, sistema.buscarVeiculo("BM-1").getEstado());
    }

    @Test
    public void recarregarBateriaDeBicicletaMecanicaERecusado() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.recarregarBateria("BM-1"));

        assertEquals("Este veículo não possui bateria.", e.getMessage());
    }

    @Test
    public void consultarDisponiveisListaADescricaoDoVeiculo() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_ELETRICA, "BE-1", "Caloi", "Prainha", 80);

        String texto = sistema.consultarDisponiveis("Prainha");

        assertTrue(texto.contains(sistema.buscarVeiculo("BE-1").descricao()));
        assertTrue(texto.contains("bateria 80%"));
    }

    @Test
    public void consultarDisponiveisEmEstacaoSemVeiculosDevolveAMensagem() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);

        String texto = sistema.consultarDisponiveis("Prainha");

        assertTrue(texto.contains("Nenhum veículo disponível"));
    }

    @Test
    public void faturamentoDoDiaDaViagemMostraUmaViagemDeBicicletaEletrica() {
        Sistema sistema = sistemaComViagemDaAna();
        LocalDate dia = LocalDate.of(2026, 11, 20);

        String texto = sistema.consultarFaturamento(dia, dia);

        assertTrue(texto.contains("Bicicleta elétrica: 1 viagem(ns)"));
        assertTrue(texto.contains("TOTAL GERAL: 1 viagem(ns)"));
        assertTrue(texto.contains(String.format("%.2f", new BigDecimal("4.75"))));
        assertTrue(texto.contains("Bicicleta mecânica: 0 viagem(ns)"));
        assertTrue(texto.contains("Patinete elétrico: 0 viagem(ns)"));
    }

    @Test
    public void faturamentoDePeriodoSemViagensMostraTudoZerado() {
        Sistema sistema = sistemaComViagemDaAna();
        LocalDate inicial = LocalDate.of(2026, 11, 21);
        LocalDate fim = LocalDate.of(2026, 11, 22);

        String texto = sistema.consultarFaturamento(inicial, fim);

        assertTrue(texto.contains("TOTAL GERAL: 0 viagem(ns)"));
        assertFalse(texto.contains("1 viagem(ns)"));
    }

    @Test
    public void faturamentoComDatasInvertidasERecusado() {
        Sistema sistema = new Sistema();
        LocalDate inicial = LocalDate.of(2026, 11, 22);
        LocalDate fim = LocalDate.of(2026, 11, 21);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.consultarFaturamento(inicial, fim));

        assertEquals("A data final não pode ser anterior à inicial.", e.getMessage());
    }

    @Test
    public void faturamentoComDataInicialNulaERecusado() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.consultarFaturamento(null, LocalDate.of(2026, 11, 21)));
        assertEquals("Informe a data inicial e a data fim.", e.getMessage());
    }

    @Test
    public void faturamentoComDataFinalNulaERecusado() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.consultarFaturamento(LocalDate.of(2026, 11, 21), null));
        assertEquals("Informe a data inicial e a data fim.", e.getMessage());
    }

    @Test
    public void registrarRecargaAtualizaOSaldoDoUsuario() {
        Sistema sistema = new Sistema();
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());

        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio);

        assertEquals(0, new BigDecimal("50.00")
                .compareTo(sistema.buscarUsuario("ana@email.com").getSaldo()));
    }

    @Test
    public void viagemEmAndamentoNaoEntraNoFaturamento() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());
        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio.minusHours(1));
        sistema.iniciarViagem("ana@email.com", "BM-1", inicio);

        LocalDate dia = LocalDate.of(2026, 11, 20);
        String texto = sistema.consultarFaturamento(dia, dia);

        assertTrue(texto.contains("TOTAL GERAL: 0 viagem(ns)"));
    }

    @Test
    public void faturamentoSomaViagensDeTiposDiferentes() {
        Sistema sistema = sistemaComViagemDaAna();
        sistema.cadastrarVeiculo(TipoVeiculo.PATINETE_ELETRICO, "PE-1", "Caloi", "Prainha", 60);
        sistema.cadastrarUsuario("Bruno", "bruno@email.com", new Mensal());
        sistema.registrarRecarga("bruno@email.com", new BigDecimal("50.00"), inicio.minusHours(1));
        sistema.iniciarViagem("bruno@email.com", "PE-1", inicio);
        sistema.encerrarViagem("bruno@email.com", "FURB", inicio.plusMinutes(20));

        LocalDate dia = LocalDate.of(2026, 11, 20);
        String texto = sistema.consultarFaturamento(dia, dia);

        assertTrue(texto.contains("Bicicleta elétrica: 1 viagem(ns)"));
        assertTrue(texto.contains("Patinete elétrico: 1 viagem(ns)"));
        assertTrue(texto.contains("TOTAL GERAL: 2 viagem(ns) - R$ " + String.format("%.2f", new BigDecimal("6.75"))));
    }

    @Test
    public void iniciarViagemSemSaldoMinimoEhRecusadoPeloSistema() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.iniciarViagem("ana@email.com", "BM-1", inicio));

        assertEquals("Saldo insuficiente para iniciar a viagem.", e.getMessage());
        assertEquals(EstadoVeiculo.DISPONIVEL, sistema.buscarVeiculo("BM-1").getEstado());
    }

    @Test
    public void segundaViagemSemEncerrarAPrimeiraEhRecusada() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-2", "Caloi", "Prainha", 100);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());
        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio.minusHours(1));
        sistema.iniciarViagem("ana@email.com", "BM-1", inicio);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.iniciarViagem("ana@email.com", "BM-2", inicio.plusMinutes(5)));

        assertEquals("O usuário já possui uma viagem em andamento.", e.getMessage());
        assertEquals(EstadoVeiculo.DISPONIVEL, sistema.buscarVeiculo("BM-2").getEstado());
        assertTrue(sistema.buscarUsuario("ana@email.com").temViagemEmAndamento());
    }

    @Test
    public void iniciarViagemComUsuarioInexistenteEhRecusado() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.iniciarViagem("ninguem@email.com", "BM-1", inicio));

        assertEquals("Usuário não encontrado.", e.getMessage());
        assertEquals(EstadoVeiculo.DISPONIVEL, sistema.buscarVeiculo("BM-1").getEstado());
    }

    @Test
    public void iniciarViagemComVeiculoInexistenteEhRecusado() {
        Sistema sistema = new Sistema();
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());
        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio.minusHours(1));

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.iniciarViagem("ana@email.com", "Teste", inicio));

        assertEquals("Veículo não encontrado.", e.getMessage());
        assertFalse(sistema.buscarUsuario("ana@email.com").temViagemEmAndamento());
    }

    @Test
    public void iniciarViagemComVeiculoEmManutencaoEhRecusadoEUsuarioNaoFicaPreso() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());
        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio.minusHours(1));
        sistema.enviarParaManutencao("BM-1");

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.iniciarViagem("ana@email.com", "BM-1", inicio));

        assertFalse(sistema.buscarUsuario("ana@email.com").temViagemEmAndamento());
        assertEquals(sistema.buscarVeiculo("BM-1").getEstado(), EstadoVeiculo.EM_MANUTENCAO);

        sistema.concluirManutencao("BM-1");
        sistema.iniciarViagem("ana@email.com", "BM-1", inicio);
        assertTrue(sistema.buscarUsuario("ana@email.com").temViagemEmAndamento());
    }

    @Test
    public void encerrarViagemComEstacaoDeDestinoInexistenteEhRecusadaEViagemContinua() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());
        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio.minusHours(1));
        sistema.iniciarViagem("ana@email.com", "BM-1", inicio);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.encerrarViagem("ana@email.com", "Teste", inicio.plusMinutes(10)));

        assertEquals("Estação não encontrada.", e.getMessage());
        assertTrue(sistema.buscarUsuario("ana@email.com").temViagemEmAndamento());
    }

    @Test
    public void encerrarViagemEmEstacaoLotadaEhRecusadaEViagemContinua() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarEstacao("FURB", 1);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-1", "Caloi", "Prainha", 100);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA, "BM-2", "Caloi", "FURB", 100);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());
        sistema.registrarRecarga("ana@email.com", new BigDecimal("50.00"), inicio.minusHours(1));
        sistema.iniciarViagem("ana@email.com", "BM-1", inicio);

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.encerrarViagem("ana@email.com", "FURB", inicio.plusMinutes(10)));

        assertTrue(sistema.buscarUsuario("ana@email.com").temViagemEmAndamento());
    }

    @Test
    public void registrarRecargaComEmailInexistenteEhRecusada() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.registrarRecarga("ninguem@email.com", new BigDecimal("50.00"), inicio));

        assertEquals("Usuário não encontrado.", e.getMessage());
    }

    @Test
    public void registrarRecargaComValorZeroEhRecusadaESaldoContinuaZero() {
        Sistema sistema = new Sistema();
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.registrarRecarga("ana@email.com", BigDecimal.ZERO, inicio));

        assertEquals(0, BigDecimal.ZERO.compareTo(sistema.buscarUsuario("ana@email.com").getSaldo()));
    }

    @Test
    public void extratoDepoisDoFluxoDaAnaContemRecargaEViagem() {
        Sistema sistema = sistemaComViagemDaAna();
        String extrato = sistema.emitirExtrato("ana@email.com");

        assertTrue(extrato.contains("Recarga"));
        assertTrue(extrato.contains("Viagem"));
    }

    @Test
    public void extratoDeEmailInexistenteEhRecusado() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.emitirExtrato("ninguem@email.com"));

        assertEquals("Usuário não encontrado.", e.getMessage());
    }

    @Test
    public void recarregarBateriaDePatineteComTrintaPorCentoVoltaACem() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.PATINETE_ELETRICO, "PE-1", "Caloi", "Prainha", 30);
        sistema.recarregarBateria("PE-1");

        assertTrue(sistema.buscarVeiculo("PE-1").descricao().contains("bateria 100%"));
    }

    @Test
    public void operacoesDeManutencaoEBateriaComCodigoInexistenteSaoRecusadas() {
        Sistema sistema = new Sistema();

        assertThrows(RegraDeNegocioException.class, () -> sistema.recarregarBateria("Teste"));
        assertThrows(RegraDeNegocioException.class, () -> sistema.enviarParaManutencao("Teste"));
        assertThrows(RegraDeNegocioException.class, () -> sistema.concluirManutencao("Teste"));
    }

    @Test
    public void cadastrarEstacaoComNomeEmBrancoEhRecusado() {
        Sistema sistema = new Sistema();

        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarEstacao(" ", 5));
    }

    @Test
    public void cadastrarEstacaoComZeroVagasEhRecusado() {
        Sistema sistema = new Sistema();

        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarEstacao("Prainha", 0));
    }

    @Test
    public void cadastrarUsuarioInvalidoEhRecusado() {
        Sistema sistema = new Sistema();

        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarUsuario(" ", "ana@email.com", new Avulso()));
        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarUsuario("Ana", " ", new Avulso()));
        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarUsuario("Ana", "ana@email.com", null));
    }

    @Test
    public void cadastrarVeiculoInvalidoEhRecusado() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);

        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarVeiculo(null,"BM-1", "Caloi", "Prainha", 100));
        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA," ", "Caloi", "Prainha", 100));
        assertThrows(RegraDeNegocioException.class, () -> sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA,"BM-1", " ", "Prainha", 100));
    }

    @Test
    public void cadastrarVeiculoComBateriaInvalidaEhRecusadoENaoOcupaAVaga() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 1);

        assertThrows(RegraDeNegocioException.class,
                () -> sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_ELETRICA,"BE-1", "Caloi", "Prainha", 150));

        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_ELETRICA,"BE-1", "Caloi", "Prainha", 80);
        assertEquals("BE-1", sistema.buscarVeiculo("BE-1").getCodigo());
    }

    @Test
    public void buscarEstacaoIgnoraMaiusculas() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_ELETRICA,"BE-1", "Caloi", "Prainha", 80);

        assertEquals("Prainha", sistema.buscarEstacao("prainha").getNome());
    }

    @Test
    public void buscarUsuarioEVeiculoDevolvemOsObjetosCadastrados() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_ELETRICA,"BE-1", "Caloi", "Prainha", 80);
        sistema.cadastrarUsuario("Ana", "ana@email.com", new Avulso());

        assertEquals("Ana", sistema.buscarUsuario("ANA@EMAIL.COM").getNome());
        assertEquals("BE-1", sistema.buscarVeiculo("be-1").getCodigo());
    }

    @Test
    public void consultarDisponiveisDeEstacaoInexistenteEhRecusado() {
        Sistema sistema = new Sistema();

        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class,
                () -> sistema.consultarDisponiveis("Estação Fantasma"));

        assertEquals("Estação não encontrada.", e.getMessage());
    }

    @Test
    public void consultarDisponiveisComUnicoVeiculoEmManutencaoDevolveAMensagem() {
        Sistema sistema = new Sistema();
        sistema.cadastrarEstacao("Prainha", 5);
        sistema.cadastrarVeiculo(TipoVeiculo.BICICLETA_MECANICA,"BM-1", "Caloi", "Prainha", 100);
        sistema.enviarParaManutencao("BM-1");

        String texto = sistema.consultarDisponiveis("Prainha");

        assertTrue(texto.contains("Nenhum veículo disponível"));
    }

    @Test
    public void faturamentoDoDiaAnteriorAViagemFicaZerado() {
        Sistema sistema = sistemaComViagemDaAna();
        LocalDate diaAnterior = LocalDate.of(2026, 11, 19);

        String texto = sistema.consultarFaturamento(diaAnterior, diaAnterior);

        assertTrue(texto.contains("TOTAL GERAL: 0 viagem(ns)"));
    }
}