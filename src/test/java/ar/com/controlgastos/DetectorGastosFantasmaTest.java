package ar.com.controlgastos;

import ar.com.controlgastos.modelo.Gasto;
import ar.com.controlgastos.modelo.Reporte;
import ar.com.controlgastos.servicio.DetectorGastosFantasma;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DetectorGastosFantasmaTest {

    @Test
    public void retornaCerosCuandoNoHayGastos() {
        DetectorGastosFantasma detector = new DetectorGastosFantasma(new BigDecimal("200"), 3);
        Reporte reporte = detector.analizarGastos(Arrays.asList());
        assertEquals(new BigDecimal("0.00"), reporte.getTotalGastosFantasma());
        assertEquals(0, reporte.getIndiceFantasma());
    }

    @Test
    public void detectaGastosFantasmaConAlMenosDosCriterios() {
        List<Gasto> gastos = Arrays.asList(
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(3), new BigDecimal("100"), "cafeteria", "cafe"),
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(2), new BigDecimal("110"), "cafeteria", "cafe"),
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(1), new BigDecimal("90"), "cafeteria", "cafe"),
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(10), new BigDecimal("3000"), "supermercado", "compra" )
        );
        DetectorGastosFantasma detector = new DetectorGastosFantasma(new BigDecimal("200"), 3);
        Reporte reporte = detector.analizarGastos(gastos);

        assertTrue(reporte.getTotalGastosFantasma().compareTo(new BigDecimal("290")) >= 0);
        assertTrue(reporte.getIndiceFantasma() > 0 && reporte.getIndiceFantasma() <= 100);
    }
}
