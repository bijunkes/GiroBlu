package model;

import java.math.BigDecimal;

/**
 * Plano Mensal: não paga taxa de desbloqueio e os primeiros 15 minutos são gratuitos.
 */
public class Mensal implements Plano {

    /** Minutos que não são cobrados. */
    private static final int MINUTOS_GRATIS = 15;

    @Override
    public BigDecimal calcularValor(Veiculo veiculo, int duracao) {
        // Só cobra o que passar dos 15 minutos; Math.max evita número negativo em viagens curtas
        int minutosCobrados = Math.max(0, duracao - MINUTOS_GRATIS);
        BigDecimal minutos = BigDecimal.valueOf(minutosCobrados);
        BigDecimal total = veiculo.valorPorMinuto().multiply(minutos);
        return total;
    }
}
