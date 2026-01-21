package ar.com.controlgastos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Gasto {
    private final String id;
    private final LocalDate fecha;
    private final BigDecimal monto;
    private final String categoria;
    private final String descripcion;

    public Gasto(String id, LocalDate fecha, BigDecimal monto, String categoria, String descripcion) {
        this.id = id;
        this.fecha = fecha;
        this.monto = monto == null ? BigDecimal.ZERO : monto;
        this.categoria = categoria == null ? "" : categoria;
        this.descripcion = descripcion == null ? "" : descripcion;
    }

    public String getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getMonto() { return monto; }
    public String getCategoria() { return categoria; }
    public String getDescripcion() { return descripcion; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Gasto gasto = (Gasto) o;
        return Objects.equals(id, gasto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Gasto{" +
                "id='" + id + '\'' +
                ", fecha=" + fecha +
                ", monto=" + monto +
                ", categoria='" + categoria + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
