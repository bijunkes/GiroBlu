package model;

import java.math.BigDecimal;

// Bicicleta com bateria - Tarifa intermediária - Consumo de 1% por minuto.
public class BicicletaEletrica extends VeiculoEletrico {

    public BicicletaEletrica(String codigo, String modelo, Estacao estacao, int bateria) {
        super(codigo, modelo, estacao, bateria);
    }

    // Gasta 1% de bateria a cada minuto
    @Override
    protected int consumoPorMinuto() {
        return 1;
    }

    // Valor fixo de desbloqueio R$ 2,00
    @Override
    public BigDecimal taxaDesbloqueio() {
        return new BigDecimal("2.00");
    }

    // Valor por minuto R$ 0,30
    @Override
    public BigDecimal valorPorMinuto() {
        return new BigDecimal("0.30");
    }

    @Override
    public TipoVeiculo tipo() {
        return TipoVeiculo.BICICLETA_ELETRICA;
    }

}
