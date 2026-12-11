package com.example.model;

import java.time.LocalDate;

public abstract class PedidoLavado implements Priorizable {
    public static final double PORCENTAJE_DESCUENTO_CANTIDAD = 10.0;
    public static final String ESTADO_RECIBIDO = "Recibido";
    public static final String ESTADO_EN_PROCESO = "En proceso";
    public static final String ESTADO_LISTO = "Listo";
    public static final String ESTADO_ENTREGADO = "Entregado";

    private final String codigo;
    private LocalDate fechaIngreso;
    private int cantidadPrendas;
    private String estado;
    private Cliente cliente;
    private boolean descuentoCantidad;

    public PedidoLavado(String codigo, LocalDate fechaIngreso, int cantidadPrendas, Cliente cliente) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("^PED-\\d{4}$")) {
            throw new IllegalArgumentException("El codigo debe tener el formato PED-0000 (ej: PED-0101).");
        }
        this.codigo = codigo.trim().toUpperCase();
        setFechaIngreso(fechaIngreso);
        setCantidadPrendas(cantidadPrendas);
        setCliente(cliente);
        this.estado = ESTADO_RECIBIDO;
        this.descuentoCantidad = false;
    }

    public boolean esEstadoEntregado() {
        return ESTADO_ENTREGADO.equalsIgnoreCase(this.estado);
    }

    public String obtenerSiguienteEstado() {
        if ("Recibido".equalsIgnoreCase(this.estado) || "RECIBIDO".equalsIgnoreCase(this.estado)) {
            return ESTADO_EN_PROCESO;
        }
        if ("En proceso".equalsIgnoreCase(this.estado) || "EN_PROCESO".equalsIgnoreCase(this.estado)) {
            return ESTADO_LISTO;
        }
        if ("Listo".equalsIgnoreCase(this.estado) || "LISTO".equalsIgnoreCase(this.estado)) {
            return ESTADO_ENTREGADO;
        }
        if (esEstadoEntregado() || "ENTREGADO".equalsIgnoreCase(this.estado)) {
            throw new IllegalStateException("El pedido ya esta en el ultimo estado (Entregado) y no puede avanzar mas.");
        }
        throw new IllegalArgumentException("Estado de pedido no reconocido: " + this.estado);
    }

    public abstract double calcularSubtotal();

    public double calcularTotal() {
        return descuentoCantidad ? calcularTotal(PORCENTAJE_DESCUENTO_CANTIDAD) : calcularSubtotal();
    }

    // Sobrecarga de metodo para aplicar descuento porcentual cuando corresponde
    public double calcularTotal(double descuentoPorcentaje) {
        if (descuentoPorcentaje < 0 || descuentoPorcentaje > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0% y 100%.");
        }
        return calcularSubtotal() * (1.0 - descuentoPorcentaje / 100.0);
    }

    public abstract String getTipo();

    public abstract String getDetalleEspecifico();

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        if (fechaIngreso == null || fechaIngreso.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatoria y no puede ser posterior a hoy.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public int getCantidadPrendas() {
        return cantidadPrendas;
    }

    public void setCantidadPrendas(int cantidadPrendas) {
        if (cantidadPrendas < 1 || cantidadPrendas > 30) {
            throw new IllegalArgumentException("La cantidad de prendas debe ser un entero entre 1 y 30.");
        }
        this.cantidadPrendas = cantidadPrendas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado del pedido no puede estar vacio.");
        }
        String limpio = estado.trim();
        if ("Recibido".equalsIgnoreCase(limpio) || "RECIBIDO".equalsIgnoreCase(limpio)) {
            this.estado = ESTADO_RECIBIDO;
        } else if ("En proceso".equalsIgnoreCase(limpio) || "EN_PROCESO".equalsIgnoreCase(limpio)) {
            this.estado = ESTADO_EN_PROCESO;
        } else if ("Listo".equalsIgnoreCase(limpio) || "LISTO".equalsIgnoreCase(limpio)) {
            this.estado = ESTADO_LISTO;
        } else if ("Entregado".equalsIgnoreCase(limpio) || "ENTREGADO".equalsIgnoreCase(limpio)) {
            this.estado = ESTADO_ENTREGADO;
        } else {
            throw new IllegalArgumentException("Estado de pedido no reconocido: " + estado);
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente al pedido.");
        }
        this.cliente = cliente;
    }

    public boolean isDescuentoCantidad() {
        return descuentoCantidad;
    }

    public void setDescuentoCantidad(boolean descuentoCantidad) {
        this.descuentoCantidad = descuentoCantidad;
    }
}
