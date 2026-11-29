package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Qualquer coisa que mexe no saldo do usuário.
 * Por usar esta interface, o extrato trata todos os lançamentos do mesmo jeito.
 */
public interface Lancamento extends Serializable {

    /**
     * Pega quando o lançamento aconteceu.
     *
     * @return Data e hora do lançamento
     */
    LocalDateTime getDataHora();

    /**
     * Pega o valor do lançamento. Valor positivo = crédito, valor negativo = débito.
     *
     * @return Valor do lançamento
     */
    BigDecimal getValor();

    /**
     * Pega a descrição que aparece no extrato.
     *
     * @return Descrição do lançamento
     */
    String getDescricao();
}
