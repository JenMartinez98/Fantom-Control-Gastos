package ar.com.controlgastos.servicio;


import ar.com.controlgastos.modelo.Reporte;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExportadorReporte {

    public void exportarCSV(Reporte r, Path destino) throws IOException {
        String header = "totalGastosFantasma,impactoMensual,impactoAnual,indiceFantasma\n";
        String row = String.join(",",
                r.getTotalGastosFantasma().toPlainString(),
                r.getImpactoMensual().toPlainString(),
                r.getImpactoAnual().toPlainString(),
                Integer.toString(r.getIndiceFantasma())
        ) + "\n";
        try (BufferedWriter bw = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            bw.write(header);
            bw.write(row);
        }
    }

    public void exportarJSON(Reporte r, Path destino) throws IOException {
        String json = "{" +
                "\"totalGastosFantasma\":\"" + r.getTotalGastosFantasma().toPlainString() + "\"," +
                "\"impactoMensual\":\"" + r.getImpactoMensual().toPlainString() + "\"," +
                "\"impactoAnual\":\"" + r.getImpactoAnual().toPlainString() + "\"," +
                "\"indiceFantasma\":" + r.getIndiceFantasma() +
                "}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        Files.write(destino, bytes);
    }
}
