package test;

import model.Recarga;
import model.RegraDeNegocioException;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class RecargaTest {

    private final LocalDateTime dataHora = LocalDateTime.of(2026, 11, 20, 9, 0);

    @Test
    public void recargaValidaGuardaValorEDataHora() {
        Recarga recarga = new Recarga(new BigDecimal("50.00"), dataHora);

        assertEquals(new BigDecimal("50.00"), recarga.getValor());
        assertEquals(dataHora, recarga.getDataHora());
        assertEquals("Recarga", recarga.getDescricao());
    }

    @Test
    public void valorZeroERecusado() {
        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class, () -> new Recarga(BigDecimal.ZERO, dataHora));

        assertEquals("O valor da recarga deve ser positivo.", e.getMessage());
    }

    @Test
    public void valorNegativoERecusado() {
        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class, () -> new Recarga(new BigDecimal("-10.00"), dataHora));

        assertEquals("O valor da recarga deve ser positivo.", e.getMessage());
    }

    @Test
    public void valorNuloERecusado() {
        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class, () -> new Recarga(null, dataHora));

        assertEquals("Valor, data e horário não podem ser nulos.", e.getMessage());
    }

    @Test
    public void dataHoraNulaERecusada() {
        RegraDeNegocioException e = assertThrows(RegraDeNegocioException.class, () -> new Recarga(new BigDecimal("10.00"), null));

        assertEquals("Valor, data e horário não podem ser nulos.", e.getMessage());
    }

    @Test
    public void menorValorPositivoEAceito() {
        Recarga recarga = new Recarga(new BigDecimal("0.01"), dataHora);

        assertEquals(new BigDecimal("0.01"), recarga.getValor());
    }

}
