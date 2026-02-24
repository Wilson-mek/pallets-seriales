package com.almacen.pallets.modelo;

/**
 * Estados posibles de un despacho.
 */
public enum EstadoDespacho {

    /** El supervisor creó el despacho y asignó pallets; auxiliares pueden confirmar */
    PENDIENTE("Pendiente"),

    /** Los auxiliares están realizando el picking */
    EN_PROCESO("En Proceso"),

    /** El supervisor cerró el despacho; picking completado */
    COMPLETADO("Completado"),

    /** El despacho fue anulado */
    ANULADO("Anulado");

    private final String etiqueta;

    EstadoDespacho(String etiqueta) {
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
