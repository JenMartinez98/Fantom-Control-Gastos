package ar.com.controlgastos.servicio;


import ar.com.controlgastos.modelo.Gasto;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Importa gastos desde un CSV con columnas: fecha,monto,categoria,descripcion
 * Soporta encabezado, comillas y valores con comas.
 */
public class ImportadorCSV {
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void setFormatoFecha(DateTimeFormatter formatoFecha) {
        if (formatoFecha != null) this.formatoFecha = formatoFecha;
    }

    public static class ResultadoImportacion {
        public final List<Gasto> gastos;
        public final int lineasProcesadas;
        public final int lineasInvalidas;
        public ResultadoImportacion(List<Gasto> gastos, int lineasProcesadas, int lineasInvalidas) {
            this.gastos = gastos;
            this.lineasProcesadas = lineasProcesadas;
            this.lineasInvalidas = lineasInvalidas;
        }
    }

    public ResultadoImportacion importarResultado(Path rutaCsv) throws IOException {
        List<Gasto> gastos = new ArrayList<>();
        int procesadas = 0;
        int invalidas = 0;
        try (Reader reader = Files.newBufferedReader(rutaCsv, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader("fecha", "monto", "categoria", "descripcion")
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .setIgnoreEmptyLines(true)
                     .build()
                     .parse(reader)) {
            for (CSVRecord record : parser) {
                procesadas++;
                try {
                    String sFecha = record.get("fecha");
                    String sMonto = record.get("monto");
                    String categoria = record.get("categoria");
                    String descripcion = record.get("descripcion");
                    if (sFecha == null || sMonto == null || categoria == null || descripcion == null) {
                        invalidas++;
                        continue;
                    }
                    LocalDate fecha = LocalDate.parse(sFecha, formatoFecha);
                    BigDecimal monto = new BigDecimal(sMonto);
                    gastos.add(new Gasto(UUID.randomUUID().toString(), fecha, monto, categoria, descripcion));
                } catch (Exception ex) {
                    invalidas++;
                }
            }
        }
        return new ResultadoImportacion(gastos, procesadas, invalidas);
    }

    public List<Gasto> importar(Path rutaCsv) throws IOException {
        return importarResultado(rutaCsv).gastos;
    }
}
