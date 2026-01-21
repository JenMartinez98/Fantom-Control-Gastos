package ar.com.controlgastos;

import ar.com.controlgastos.modelo.Gasto;
import ar.com.controlgastos.modelo.Reporte;
import ar.com.controlgastos.servicio.DetectorGastosFantasma;
import ar.com.controlgastos.servicio.ExportadorReporte;
import ar.com.controlgastos.servicio.ImportadorCSV;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;



public class Fantom {
    public static void main(String[] args) {
        List<Gasto> gastos;
        BigDecimal umbral = new BigDecimal("200");
        int frecuenciaMinima = 3;
        String patronFecha = "yyyy-MM-dd";
        String exportFormato = null; // "csv" o "json"
        String exportRuta = null;

        if (args != null && args.length >= 3) {
            try {
                umbral = new BigDecimal(args[1]);
                frecuenciaMinima = Integer.parseInt(args[2]);
            } catch (Exception ignored) { }
        }
        if (args != null && args.length >= 4) {
            patronFecha = args[3];
        }
        if (args != null && args.length >= 6) {
            exportFormato = args[4];
            exportRuta = args[5];
        }

        if (args != null && args.length >= 1) {
            String ruta = args[0];
            try {
                ImportadorCSV importador = new ImportadorCSV();
                importador.setFormatoFecha(DateTimeFormatter.ofPattern(patronFecha));
                ImportadorCSV.ResultadoImportacion resultado = importador.importarResultado(Paths.get(ruta));
                gastos = resultado.gastos;
                System.out.println("Importación desde: " + ruta);
                System.out.println("Líneas procesadas: " + resultado.lineasProcesadas + ", inválidas: " + resultado.lineasInvalidas + ", gastos importados: " + gastos.size());
            } catch (Exception e) {
                System.err.println("Error importando CSV: " + e.getMessage());
                System.err.println("Continuando con datos de ejemplo...");
                gastos = ejemplo();
            }
        } else {
            gastos = ejemplo();
        }

       DetectorGastosFantasma detector = new DetectorGastosFantasma(umbral, frecuenciaMinima);
        Reporte reporte = detector.analizarGastos(gastos);

        System.out.println("---- Reporte Gastos Fantasma ----");
        System.out.println("Total fantasma: $" + reporte.getTotalGastosFantasma());
        System.out.println("Impacto mensual (estimado): $" + reporte.getImpactoMensual());
        System.out.println("Impacto anual (estimado): $" + reporte.getImpactoAnual());
        System.out.println("Índice fantasma: " + reporte.getIndiceFantasma());

        if (exportFormato != null && exportRuta != null) {
            try {
                ExportadorReporte exportador = new ExportadorReporte();
                Path destino = Paths.get(exportRuta);
                if ("csv".equalsIgnoreCase(exportFormato)) {
                    exportador.exportarCSV(reporte, destino);
                    System.out.println("Reporte exportado a CSV en: " + exportRuta);
                } else if ("json".equalsIgnoreCase(exportFormato)) {
                    exportador.exportarJSON(reporte, destino);
                    System.out.println("Reporte exportado a JSON en: " + exportRuta);
                } else {
                    System.err.println("Formato de exportación no reconocido: " + exportFormato + ". Use 'csv' o 'json'.");
                }
            } catch (Exception ex) {
                System.err.println("Error exportando reporte: " + ex.getMessage());
            }
        }
    }

    private static List<Gasto> ejemplo() {
        return Arrays.asList(
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(10), new BigDecimal("150"), "cafeteria", "cafe"),
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(9), new BigDecimal("180"), "cafeteria", "cafe"),
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(8), new BigDecimal("120"), "cafeteria", "medialuna"),
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(30), new BigDecimal("2500"), "supermercado", "compra grande"),
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(2), new BigDecimal("90"), "apps", "suscripcion"),
                new Gasto(UUID.randomUUID().toString(), LocalDate.now().minusDays(1), new BigDecimal("90"), "apps", "suscripcion")
        );
    }
}
