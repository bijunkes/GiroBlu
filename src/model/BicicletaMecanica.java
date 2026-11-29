package model;

import java.math.BigDecimal;

// Bicicleta sem bateria - A mais barata da frota - Usa todas as regras básicas de Veiculo.
public class BicicletaMecanica extends Veiculo {

    public BicicletaMecanica(String codigo, String modelo, Estacao estacao) {
        super(codigo, modelo, estacao);
    }

    // Valor fixo de desbloqueio R$ 1,00
    @Override
    public BigDecimal taxaDesbloqueio() {
        return new BigDecimal("1.00");
    }

    // Valor por minuto R$ 0,15
    @Override
    public BigDecimal valorPorMinuto() {
        return new BigDecimal("0.15");
    }

    @Override
    public TipoVeiculo tipo() {
        return TipoVeiculo.BICICLETA_MECANICA;
    }

}
