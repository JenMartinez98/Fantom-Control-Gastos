package ar.com.controlgastos.servicio;



import ar.com.controlgastos.servicio.AnalizadorPatrones;
import ar.com.controlgastos.modelo.Gasto;
import ar.com.controlgastos.modelo.Reporte;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class DetectorGastosFantasma {

    private final BigDecimal umbralMonto; // Monto bajo
    private final int frecuenciaMinima;   // Alta frecuencia (repeticiones >= frecuenciaMinima)
    private final AnalizadorPatrones analizador = new AnalizadorPatrones();

    public DetectorGastosFantasma(BigDecimal umbralMonto, int frecuenciaMinima) {
        this.umbralMonto = umbralMonto == null ? BigDecimal.valueOf(500) : umbralMonto;
        this.frecuenciaMinima = Math.max(2, frecuenciaMinima);
    }

    public Reporte analizarGastos(List<Gasto> gastos) {
        List<Gasto> lista = gastos == null ? Collections.emptyList() : new ArrayList<>(gastos);
        if (lista.isEmpty()) {
            java.math.BigDecimal cero = java.math.BigDecimal.ZERO.setScale(2, java.math.RoundingMode.HALF_UP);
            return new Reporte(cero, cero, cero, 0);
        }

        Set<String> idsMontoBajo = lista.stream()
                .filter(g -> g.getMonto().compareTo(umbralMonto) < 0)
                .map(Gasto::getId)
                .collect(Collectors.toSet());

        Set<String> idsRepetidos = detectarRepeticiones(lista);

        Map<String, Long> freqCat = analizador.detectarFrecuenciaPorCategoria(lista);
        Set<String> categoriasAltaFrecuencia = freqCat.entrySet().stream()
                .filter(e -> e.getValue() >= frecuenciaMinima)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        Set<String> idsAltaFrecuencia = lista.stream()
                .filter(g -> categoriasAltaFrecuencia.contains(safe(g.getCategoria())))
                .map(Gasto::getId)
                .collect(Collectors.toSet());

        Set<String> idsFantasma = new HashSet<>();
        Map<String, Integer> score = new HashMap<>();
        for (Gasto g : lista) {
            int s = 0;
            if (idsMontoBajo.contains(g.getId())) s++;
            if (idsRepetidos.contains(g.getId())) s++;
            if (idsAltaFrecuencia.contains(g.getId())) s++;
            if (s >= 2) {
                idsFantasma.add(g.getId());
                score.put(g.getId(), s);
            }
        }

        List<Gasto> gastosFantasma = lista.stream()
                .filter(g -> idsFantasma.contains(g.getId()))
                .collect(Collectors.toList());

        BigDecimal totalFantasma = gastosFantasma.stream()
                .map(Gasto::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalGeneral = lista.stream()
                .map(Gasto::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal impactoMensual = BigDecimal.ZERO;
        BigDecimal impactoAnual = BigDecimal.ZERO;
        Optional<LocalDate> min = lista.stream().map(Gasto::getFecha).min(Comparator.naturalOrder());
        Optional<LocalDate> max = lista.stream().map(Gasto::getFecha).max(Comparator.naturalOrder());
        if (min.isPresent() && max.isPresent()) {
            long dias = Math.max(1, java.time.temporal.ChronoUnit.DAYS.between(min.get(), max.get()) + 1);
            BigDecimal totalPeriodoFantasma = totalFantasma;
            BigDecimal promedioDiario = dias > 0 ? totalPeriodoFantasma.divide(BigDecimal.valueOf(dias), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            impactoMensual = promedioDiario.multiply(BigDecimal.valueOf(30)).setScale(2, RoundingMode.HALF_UP);
            impactoAnual = promedioDiario.multiply(BigDecimal.valueOf(365)).setScale(2, RoundingMode.HALF_UP);
        }

        int indice = BigDecimal.ZERO.compareTo(totalGeneral) == 0
                ? 0
                : totalFantasma.multiply(BigDecimal.valueOf(100))
                    .divide(totalGeneral, 0, RoundingMode.HALF_UP)
                    .intValue();

        return new Reporte(totalFantasma, impactoMensual, impactoAnual, indice);
    }

    public Set<String> detectarRepeticiones(List<Gasto> gastos) {
        if (gastos == null || gastos.isEmpty()) return Collections.emptySet();
        Map<String, Long> byCategoria = analizador.detectarFrecuenciaPorCategoria(gastos);
        Map<String, Long> byDescripcion = analizador.detectarFrecuenciaPorDescripcion(gastos);
        Set<String> categoriasRepetidas = byCategoria.entrySet().stream()
                .filter(e -> e.getValue() >= 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        Set<String> descripcionesRepetidas = byDescripcion.entrySet().stream()
                .filter(e -> e.getValue() >= 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        return gastos.stream()
                .filter(g -> categoriasRepetidas.contains(safe(g.getCategoria()))
                        || descripcionesRepetidas.contains(safe(g.getDescripcion())))
                .map(Gasto::getId)
                .collect(Collectors.toSet());
    }

    private String safe(String s) { return s == null ? "" : s.trim().toLowerCase(Locale.ROOT); }
}
