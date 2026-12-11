package com.example.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !validarRut(rut.trim())) {
            throw new IllegalArgumentException("RUT invalido. Ingrese sin puntos, con guion y digito verificador valido (ej: 12345678-5).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null) {
            throw new IllegalArgumentException("El telefono debe tener exactamente 9 digitos numericos.");
        }
        String limpio = telefono.trim();
        if (limpio.length() != 9) {
            throw new IllegalArgumentException("El telefono debe tener exactamente 9 digitos numericos.");
        }
        for (int i = 0; i < limpio.length(); i++) {
            if (!Character.isDigit(limpio.charAt(i))) {
                throw new IllegalArgumentException("El telefono debe tener exactamente 9 digitos numericos.");
            }
        }
        this.telefono = limpio;
    }

    public static boolean validarRut(String rut) {
        if (rut == null) {
            return false;
        }
        int largo = rut.length();
        if (largo != 9 && largo != 10) {
            return false;
        }
        if (rut.charAt(largo - 2) != '-') {
            return false;
        }
        for (int i = 0; i < largo - 2; i++) {
            if (!Character.isDigit(rut.charAt(i))) {
                return false;
            }
        }
        char dvIngresado = Character.toUpperCase(rut.charAt(largo - 1));
        if (!Character.isDigit(dvIngresado) && dvIngresado != 'K') {
            return false;
        }

        int numero = Integer.parseInt(rut.substring(0, largo - 2));
        int suma = 0;
        int multiplicador = 2;
        while (numero > 0) {
            suma += (numero % 10) * multiplicador;
            numero /= 10;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char dvEsperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        return dvIngresado == dvEsperado;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}