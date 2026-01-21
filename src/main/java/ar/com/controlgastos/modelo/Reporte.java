package ar.com.controlgastos.modelo;

import java.math.BigDecimal;

public class Reporte {
    private final BigDecimal totalGastosFantasma;
    private final BigDecimal impactoMensual;
    private final BigDecimal impactoAnual;
    private final int indiceFantasma; // 0 a 100

    public Reporte(BigDecimal totalGastosFantasma, BigDecimal impactoMensual, BigDecimal impactoAnual, int indiceFantasma) {
        this.totalGastosFantasma = totalGastosFantasma;
        this.impactoMensual = impactoMensual;
        this.impactoAnual = impactoAnual;
        this.indiceFantasma = indiceFantasma;
    }

    public BigDecimal getTotalGastosFantasma() { return totalGastosFantasma; }
    public BigDecimal getImpactoMensual() { return impactoMensual; }
    public BigDecimal getImpactoAnual() { return impactoAnual; }
    public int getIndiceFantasma() { return indiceFantasma; }

    @Override
    public String toString() {
        return "Reporte{" +
                "totalGastosFantasma=" + totalGastosFantasma +
                ", impactoMensual=" + impactoMensual +
                ", impactoAnual=" + impactoAnual +
                ", indiceFantasma=" + indiceFantasma +
                '}';
    }
}
