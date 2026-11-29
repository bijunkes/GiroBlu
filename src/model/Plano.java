package model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Define como o valor de uma viagem é calculado,de acordo com o
 * plano do usuário.
 * Cada tipo de plano é uma implementação dessa interface, cada um
 * com sua própria regra de preço.
 * Assim, um novo tipo de plano pode ser criado sem alterar o código
 * dos que já existem.
 * Obs: A interface é Serializable para que o plano possa ser gravado
 * junto com o usuário na persistência.
 */
public interface Plano extends Serializable {

    /**
     * Calcula o valor de uma viagem a partir da regra desse plano.
     *
     * @param veiculo Veículo da viagem, de onde o plano obtém a tarifa
     *                (taxa de desbloqueio e valor por minuto) e se
     *                concede ou não desconto.
     * @param duracao Duração da viagem em minutos.
     * @return Valor total da viagem em reais, sem arredondar. Pode ser
     *         0 se o plano concede minutos gratuitos com duração menor
     *         ou igual a 15min.
     */
    BigDecimal calcularValor(
            Veiculo veiculo,
            int duracao
    );
}
