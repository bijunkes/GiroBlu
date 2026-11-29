package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Duration;

/**
 * Uso de um Veiculo por um Usuario de uma estação até outro.
 * A viagem começa no construtor que libera o veículo e a registra
 * como viagem atual do usuário. Ela termina em encerrar(), que devolve
 * o veículo, calcula o valor pelo Plano do usuário e debita esse valor
 * do saldo. Depois de encerrado a viagem é um Lancamento de débido no extrato
 */
public class Viagem implements Lancamento {

    private Usuario usuario;
    private Veiculo veiculo;
    private Estacao estacaoOrigem;
    private Estacao estacaoDestino;

    private LocalDateTime inicio;
    private LocalDateTime termino;

    private BigDecimal valorPago;
    private int duracaoMinutos;

    /**
     * Saldo mínimo em reais que o usuário precisa ter para iniciar uma viagem
     */
    private static final BigDecimal SALDO_MINIMO = new BigDecimal("5.00");

    /**
     * Inicia uma viagem. O veículo é liberado e sai da estação, e a viagem
     * passar a ser a viagem atual do usuário.
     *
     * @param usuario Usuário que vai fazer a viagem
     * @param veiculo Veículo que vai ser usado
     * @param inicio Data e hora do início
     * @throws RegraDeNegocioException se algum parametro for nulo, se o usuário
     *                                 já tiver uma viagem em andamento, se o
     *                                 saldo for menor que 5 reais ou se o veículo
     *                                 não puder ser liberado
     */
    public Viagem(Usuario usuario, Veiculo veiculo, LocalDateTime inicio) {
        if (usuario == null) {
            throw new RegraDeNegocioException("Informe o usuário.");
        }
        if (veiculo == null) {
            throw new RegraDeNegocioException("Informe o veículo.");
        }
        if (inicio == null) {
            throw new RegraDeNegocioException("Informe a data e a hora do início.");
        }
        if (usuario.temViagemEmAndamento()) {
            throw new RegraDeNegocioException("O usuário já possui uma viagem em andamento.");
        }
        if (usuario.getSaldo().compareTo(SALDO_MINIMO) < 0) {
            throw new RegraDeNegocioException("Saldo insuficiente para iniciar a viagem.");
        }

        this.estacaoOrigem = veiculo.getEstacao();
        this.usuario = usuario;
        this.veiculo = veiculo;
        this.inicio = inicio;
        veiculo.liberar();
        this.usuario.definirViagemAtual(this);
    }

    /**
     * @return usuário que fez a viagem
     */
    public Usuario getUsuario() { return usuario; }

    /**
     * @return veículo usado na viagem
     */
    public Veiculo getVeiculo() { return veiculo; }

    /**
     * @return data e hora do inicio
     */
    public LocalDateTime getInicio() { return inicio; }

    /**
     * @return data e hora do término ou null se a viagem não terminou
     */
    public LocalDateTime getTermino() { return termino; }

    /**
     * @return duração da viagem em minutos ou 0 se ela não terminou
     */
    public int getDuracaoMinutos() { return duracaoMinutos; }

    /**
     * @return valor cobrado em reais arrendodado para duas casas ou null
     *         se a viagem não terminou
     */
    public BigDecimal getValorPago() { return valorPago; }

    /**
     * Indica se a viagem já terminou.
     *
     * @return true se a viagem foi encerrada.
     */
    public boolean isEncerrada() {
        return termino != null;
    }

    /**
     * Encerra a viagem. O veículo é devolvido na estação de destino, o valor
     * é calculado pelo Plano do usuário e arredondado para duas casa decimais
     * e o débito é lançado no saldo.
     * A duração é o número de minutos completos entre o início e o término.
     *
     * @param destino stação onde o veiculo é devolvido
     * @param termino data e hora do término, dever ser posterior ao inicio
     * @throws RegraDeNegocioException se algum parametro for nulo, se a viagem
     *                                 já tiver sido encerrada, se o término não
     *                                 for posterior ao início ou se o veículo
     *                                 não puder ser devolvido na estação
     */
    public void encerrar(Estacao destino, LocalDateTime termino) {
        if (termino == null) {
            throw new RegraDeNegocioException("Informe a data e a hora do término.");
        }
        if (destino == null) {
            throw new RegraDeNegocioException("Informe a estação de destino.");
        }
        if (this.termino != null) {
            throw new RegraDeNegocioException("Esta viagem já foi encerrada.");
        }
        if (!termino.isAfter(inicio)) {
            throw new RegraDeNegocioException("O término deve ser posterior ao início.");
        }

        int minutos = (int) Duration.between(inicio, termino).toMinutes();
        veiculo.devolver(destino, minutos);
        BigDecimal valor = usuario.getPlano().calcularValor(veiculo, minutos);
        valor = valor.setScale(2, RoundingMode.HALF_UP);

        this.termino = termino;
        this.estacaoDestino = destino;
        this.duracaoMinutos = minutos;
        this.valorPago = valor;

        usuario.concluirViagem(this);
    }

    /**
     * @return data e hora do término ou null se a viagem não terminou
     */
    @Override
    public LocalDateTime getDataHora() {
        return termino;
    }

    /**
     * Como a viagem é um débito, o valor é o valor pago com sinal negativo.
     *
     * @throws NullPointerException se a viagem não tivem sido encerrada
     */
    @Override
    public BigDecimal getValor() {
        return valorPago.negate();
    }

    /**
     * O formato é "Viagem - modelo (x min)"
     */
    @Override
    public String getDescricao() {
        return "Viagem - " + veiculo.getModelo() + " (" + duracaoMinutos + " min)";
    }

}
