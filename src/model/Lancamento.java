package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Qualquer coisa que mexe no saldo do usuário
// Por usar esta interface, o extrato trata todos os lançamentos do mesmo jeito.
public interface Lancamento extends Serializable {
    // Pega quando o lançamento aconteceu
    LocalDateTime getDataHora();
    // Valor positivo = crédio - valor negativo = débito
    BigDecimal getValor();
    // Descrição do extrato
    String getDescricao();
}
