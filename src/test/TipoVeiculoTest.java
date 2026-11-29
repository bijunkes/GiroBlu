package test;

import model.*;
import org.junit.Test;

import static org.junit.Assert.*;

public class TipoVeiculoTest {

    private final Estacao estacao = new Estacao("Prainha", 10);

    @Test
    public void patineteEletricoCriaUmPatineteComOTipoCorreto() {
        Veiculo veiculo = TipoVeiculo.PATINETE_ELETRICO.criar("PE-1", "Caloi", estacao, 80);

        assertEquals(PatineteEletrico.class, veiculo.getClass());
        assertEquals(TipoVeiculo.PATINETE_ELETRICO, veiculo.tipo());
    }

    @Test
    public void bicicletaEletricaCriaUmBicicletaComOTipoCorreto() {
        Veiculo veiculo = TipoVeiculo.BICICLETA_ELETRICA.criar("BE-1", "Caloi", estacao, 80);

        assertEquals(BicicletaEletrica.class, veiculo.getClass());
        assertEquals(TipoVeiculo.BICICLETA_ELETRICA, veiculo.tipo());
    }

    @Test
    public void bicicletaMecanicaCriaUmBicicletaComOTipoCorreto() {
        Veiculo veiculo = TipoVeiculo.BICICLETA_MECANICA.criar("BM-1", "Caloi", estacao, 80);

        assertEquals(BicicletaMecanica.class, veiculo.getClass());
        assertEquals(TipoVeiculo.BICICLETA_MECANICA, veiculo.tipo());
    }

    @Test
    public void veiculoCriadoPeloEnumOcupaUmaVagaDaEstacao() {
        assertEquals(10, estacao.getVagasLivres());
        TipoVeiculo.BICICLETA_MECANICA.criar("BM-1", "Caloi", estacao, 80);
        assertEquals(9, estacao.getVagasLivres());
    }

    @Test
    public void veiculoCriadoPeloEnumGuardaCodigoEModelo() {
        Veiculo veiculo = TipoVeiculo.BICICLETA_ELETRICA.criar("BE-1", "Caloi", estacao, 80);

        assertEquals("BE-1", veiculo.getCodigo());TipoVeiculo.BICICLETA_MECANICA.criar("BM-1", "Caloi", estacao, 80);
        assertEquals("Caloi", veiculo.getModelo());
    }

    @Test
    public void bateriaInformadaEAplicadaNosEletricos() {
        Veiculo patinete = TipoVeiculo.PATINETE_ELETRICO.criar("PE-1", "Caloi", estacao, 80);
        Veiculo bicicleta = TipoVeiculo.BICICLETA_ELETRICA.criar("BE-1", "Caloi", estacao, 50);

        assertTrue(patinete.descricao().contains("bateria 80%"));
        assertTrue(bicicleta.descricao().contains("bateria 50%"));
    }

    @Test
    public void bateriaInvalidaPeloEnumERecusadaENaoOcupaVaga() {
        assertThrows(RegraDeNegocioException.class,
                () -> TipoVeiculo.PATINETE_ELETRICO.criar("PE-1", "Caloi", estacao, 150));

        assertEquals(10, estacao.getVagasLivres());
    }

    @Test
    public void toStringDosTipos() {
        assertEquals("Bicicleta mecânica", TipoVeiculo.BICICLETA_MECANICA.toString());
        assertEquals("Bicicleta elétrica", TipoVeiculo.BICICLETA_ELETRICA.toString());
        assertEquals("Patinete elétrico", TipoVeiculo.PATINETE_ELETRICO.toString());
    }
}