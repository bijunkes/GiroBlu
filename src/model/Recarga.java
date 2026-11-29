package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Crédito adicionado ao saldo de um Usuario. Valor sempre positivo.
 */
public class Recarga implements Lancamento {

    private final LocalDateTime dataHora;
    private final BigDecimal valor;

    /**
     * Cria uma recarga.
     *
     * @param valor Valor a creditar em reais, deve ser positivo
     * @param dataHora Data e nora da recarga
     * @throws RegraDeNegocioException se o valor ou a data e hora forem
     *                                 nulos, ou se o valor não for positivo
     */
    public Recarga(BigDecimal valor, LocalDateTime dataHora) {
        if (valor == null || dataHora == null) {
            throw new RegraDeNegocioException("Valor, data e horário não podem ser nulos.");
        }
        if (valor.signum() <= 0) {
            throw new RegraDeNegocioException("O valor da recarga deve ser positivo.");
        }
        this.dataHora = dataHora;
        this.valor = valor;
    }

    /**
     * @return data e hora da recarga
     */
    @Override
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    /**
     * @return valor creditado em reais, sempre positivo
     */
    @Override
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * @return o texto "Recarga"
     */
    @Override
    public String getDescricao() {
        return "Recarga";
    }

}
