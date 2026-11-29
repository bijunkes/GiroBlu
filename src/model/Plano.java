package model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Regra de cálculo de valor aplicado em uma viagem a partir
 * do tipo de plano.
 * Cada tipo de plano (avulso, mensal, universitário) é uma
 * implementação desta interface, com sua própria regra de preço.
 * Assim, um tipo de plano novo pode ser criado sem alterar o código
 * dos existentes.
 */
public interface Plano extends Serializable {

    /**
     * Calcula o valor de uma viagem a partir do tipo de plano.
     *
     * @param veiculo Veículo da viagem, de onde o plano obtém a tarifa e
     *                se concede desconto
     * @param duracao Tempo em minutos
     * @return Valor total da viagem em reais, sem arredondar. Pode ser
     *         0 se o plano concede minutos gratuitos com duração menor
     *         ou igual a 15min.
     */
    BigDecimal calcularValor(
            Veiculo veiculo,
            int duracao
    );
}
