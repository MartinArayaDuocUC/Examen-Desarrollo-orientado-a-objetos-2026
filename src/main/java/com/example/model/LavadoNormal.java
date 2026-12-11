package com.example.model;

import java.time.LocalDate;

public class LavadoNormal extends PedidoLavado {
    private double pesoKg;
    private String tipoSecado;

    public LavadoNormal(String codigo, LocalDate fechaIngreso, int cantidadPrendas,
                        Cliente cliente, double pesoKg, String tipoSecado) {
        super(codigo, fechaIngreso, cantidadPrendas, cliente);
        setPesoKg(pesoKg);
        setTipoSecado(tipoSecado);
    }

    @Override
    public double calcularSubtotal() {
        double total = 2000.0 * pesoKg;
        if ("Secadora".equalsIgnoreCase(tipoSecado)) {
            total += 1500.0;
        }
        return total;
    }

    @Override
    public boolean esUrgente() {
        return pesoKg > 15.0 && "Secadora".equalsIgnoreCase(tipoSecado);
    }

    @Override
    public String getTipo() {
        return "Lavado normal";
    }

    @Override
    public String getDetalleEspecifico() {
        return String.format("%.1f kg | %s", pesoKg, tipoSecado);
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg < 1.0 || pesoKg > 25.0) {
            throw new IllegalArgumentException("El peso en kg debe estar entre 1,0 y 25,0.");
        }
        this.pesoKg = pesoKg;
    }

    public String getTipoSecado() {
        return tipoSecado;
    }

    public void setTipoSecado(String tipoSecado) {
        if (tipoSecado == null || (!"Aire libre".equalsIgnoreCase(tipoSecado.trim())
                && !"Secadora".equalsIgnoreCase(tipoSecado.trim()))) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de secado valido (Aire libre o Secadora).");
        }
        this.tipoSecado = "Secadora".equalsIgnoreCase(tipoSecado.trim()) ? "Secadora" : "Aire libre";
    }
}
