package ar.com.controlgastos.servicio;

import ar.com.controlgastos.modelo.Gasto;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class AnalizadorPatrones {

    public Map<String, List<Gasto>> agruparPorCategoria(List<Gasto> gastos) {
        if (gastos == null) return Collections.emptyMap();
        return gastos.stream().collect(Collectors.groupingBy(g -> safe(g.getCategoria())));
    }

    public Map<String, List<Gasto>> agruparPorMonto(List<Gasto> gastos, BigDecimal umbral) {
        if (gastos == null) return Collections.emptyMap();
        BigDecimal u = umbral == null ? BigDecimal.valueOf(100) : umbral;
        return gastos.stream().collect(Collectors.groupingBy(g -> g.getMonto().compareTo(u) < 0 ? "BAJO" : "ALTO"));
    }

    public Map<String, Long> detectarFrecuenciaPorCategoria(List<Gasto> gastos) {
        if (gastos == null) return Collections.emptyMap();
        return gastos.stream().collect(Collectors.groupingBy(g -> safe(g.getCategoria()), Collectors.counting()));
    }

    public Map<String, Long> detectarFrecuenciaPorDescripcion(List<Gasto> gastos) {
        if (gastos == null) return Collections.emptyMap();
        return gastos.stream().collect(Collectors.groupingBy(g -> safe(g.getDescripcion()), Collectors.counting()));
    }

    private String safe(String s) { return s == null ? "" : s.trim().toLowerCase(Locale.ROOT); }
}
