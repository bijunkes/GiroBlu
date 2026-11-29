package model;

import java.math.BigDecimal;

/**
 * Plano Avulso: paga a taxa de desbloqueio mais o valor de cada minuto.
 */
public class Avulso implements Plano {

    /**
     * Calcula o valor de uma viagem avulsa.
     *
     * @param veiculo Veículo da viagem, de onde o plano obtém a tarifa
     *                (taxa de desbloqueio e valor por minuto) e se
     *                concede ou não desconto.
     * @param duracao Duração da viagem em minutos.
     * @return valor total da viagem em reais, sem arredondar. Para durações
     *         não negativas, nunca é menor que a taxa de desbloqueio do veículo..
     */
    @Override
    public BigDecimal calcularValor(Veiculo veiculo, int duracao) {
        BigDecimal minutos = BigDecimal.valueOf(duracao);
        // Custo do tempo = valor por minuto x minutos
        BigDecimal custoMinutos = veiculo.valorPorMinuto().multiply(minutos);
        // Total = taxa de desbloqueio + custo do tempo
        return veiculo.taxaDesbloqueio().add(custoMinutos);
    }

}
