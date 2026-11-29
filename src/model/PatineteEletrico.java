package model;

import java.math.BigDecimal;

// Patinete com bateria - Tem a tarifa mais cara - Consome bateria mais rápido - Não aceita desconto do universitário

public class PatineteEletrico extends VeiculoEletrico {

    public PatineteEletrico(String codigo, String modelo, Estacao estacaoInicial, int bateria) {
        super(codigo, modelo, estacaoInicial, bateria);
    }

    // Gasta 2% de bateria a cada minuto
    @Override
    protected int consumoPorMinuto() {
        return 2;
    }

    // Valor fixo de desbloqueio R$ 3,00
    @Override
    public BigDecimal taxaDesbloqueio() {
        return new BigDecimal("3.00");
    }

    // Valor por minuto R$ 0,40
    @Override
    public BigDecimal valorPorMinuto() {
        return new BigDecimal("0.40");
    }

    // Sobrescreve o retorno true fazendo com que o plano universitário pague valor cheio no patinete
    @Override
    public boolean concedeDescontoUniversitario() {
        return false;
    }

    @Override
    public TipoVeiculo tipo() {
        return TipoVeiculo.PATINETE_ELETRICO;
    }

}
