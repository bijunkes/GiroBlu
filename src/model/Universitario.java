package model;

import java.math.BigDecimal;

/**
 * Plano para estudantes com desconto sobre o valor cheio da viagem.
 * O valor cheio é calculado como no plano Avulso (taxa de desbloqueio
 * mais custo por minuto) e recebe desconto de 50% quando o veículo
 * concede desconto para universitários.
 */
public class Universitario implements Plano {

    /**
     * Fator multiplicado ao valor cheio quando há desconto de 50%
     */
    private static final BigDecimal FATOR_DESCONTO = BigDecimal.valueOf(0.5);

    /**
     * Calcula o valor de uma viagem para estudantes.
     *
     * @param veiculo Veículo da viagem de onde vem a tarifa e a informação
     *                de que concede ou não desconto universitário
     * @param duracao Tempo da viagem em minutos
     * @return valor total da viagem em reais, sem arredonta. Metade do
     *         valor cheio se o veículo concede desconto ou o valor cheio
     *         caso contrário
     */
    @Override
    public BigDecimal calcularValor(Veiculo veiculo, int duracao) {
        BigDecimal minutos = BigDecimal.valueOf(duracao);
        BigDecimal custoMinutos = veiculo.valorPorMinuto().multiply(minutos);
        BigDecimal valorCheio = veiculo.taxaDesbloqueio().add(custoMinutos);

        if (veiculo.concedeDescontoUniversitario()) {
            return valorCheio.multiply(FATOR_DESCONTO);
        }
        return valorCheio;
    }
}
