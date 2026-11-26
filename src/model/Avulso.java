package model;

import java.math.BigDecimal;

public class Avulso implements Plano {

    @Override
    public BigDecimal calcularValor(Veiculo veiculo, int duracao) {
        BigDecimal minutos = BigDecimal.valueOf(duracao);
        BigDecimal custoMinutos = veiculo.valorPorMinuto().multiply(minutos);
        return veiculo.taxaDesbloqueio().add(custoMinutos);
    }

}
