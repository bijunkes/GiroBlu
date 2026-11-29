package model;

import java.math.BigDecimal;

/**
 * Plano Avulso: paga a taxa de desbloqueio mais o valor de cada minuto.
 */
public class Avulso implements Plano {

    @Override
    public BigDecimal calcularValor(Veiculo veiculo, int duracao) {
        BigDecimal minutos = BigDecimal.valueOf(duracao);
        // Custo do tempo = valor por minuto x minutos
        BigDecimal custoMinutos = veiculo.valorPorMinuto().multiply(minutos);
        // Total = taxa de desbloqueio + custo do tempo
        return veiculo.taxaDesbloqueio().add(custoMinutos);
    }

}
