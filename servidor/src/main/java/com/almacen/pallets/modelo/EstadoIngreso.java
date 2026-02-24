package com.almacen.pallets.modelo;

/**
 * Estados posibles de un ingreso al almacén.
 */
public enum EstadoIngreso {

    /** El supervisor creó el ingreso, los auxiliares pueden registrar pallets */
    ABIERTO("Abierto"),

    /** El supervisor cerró el ingreso; no se pueden agregar más pallets */
    CERRADO("Cerrado"),

    /** El ingreso fue anulado */
    ANULADO("Anulado");

    private final String etiqueta;

    EstadoIngreso(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
