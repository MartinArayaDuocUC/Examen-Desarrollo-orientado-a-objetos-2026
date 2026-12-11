package com.example.model;

import java.time.LocalDate;

public class LavadoSeco extends PedidoLavado {
    private String categoriaPrenda;
    private boolean tratamientoAntimanchas;

    public LavadoSeco(String codigo, LocalDate fechaIngreso, int cantidadPrendas,
                      Cliente cliente, String categoriaPrenda, boolean tratamientoAntimanchas) {
        super(codigo, fechaIngreso, cantidadPrendas, cliente);
        setCategoriaPrenda(categoriaPrenda);
        this.tratamientoAntimanchas = tratamientoAntimanchas;
    }

    @Override
    public double calcularSubtotal() {
        double total = 6000.0 * getCantidadPrendas();
        if (tratamientoAntimanchas) {
            total += 3000.0;
        }
        return total;
    }

    @Override
    public boolean esUrgente() {
        return "Traje".equalsIgnoreCase(categoriaPrenda) && tratamientoAntimanchas;
    }

    @Override
    public String getTipo() {
        return "Lavado en seco";
    }

    @Override
    public String getDetalleEspecifico() {
        return categoriaPrenda + (tratamientoAntimanchas ? " + Antimanchas" : " (Estandar)");
    }

    public String getCategoriaPrenda() {
        return categoriaPrenda;
    }

    public void setCategoriaPrenda(String categoriaPrenda) {
        if (categoriaPrenda == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoria de prenda.");
        }
        String cat = categoriaPrenda.trim();
        if ("Traje".equalsIgnoreCase(cat)) {
            this.categoriaPrenda = "Traje";
        } else if ("Abrigo".equalsIgnoreCase(cat)) {
            this.categoriaPrenda = "Abrigo";
        } else if ("Chaqueta".equalsIgnoreCase(cat)) {
            this.categoriaPrenda = "Chaqueta";
        } else {
            throw new IllegalArgumentException("La categoria de prenda debe ser Traje, Abrigo o Chaqueta.");
        }
    }

    public boolean isTratamientoAntimanchas() {
        return tratamientoAntimanchas;
    }

    public void setTratamientoAntimanchas(boolean tratamientoAntimanchas) {
        this.tratamientoAntimanchas = tratamientoAntimanchas;
    }
}
