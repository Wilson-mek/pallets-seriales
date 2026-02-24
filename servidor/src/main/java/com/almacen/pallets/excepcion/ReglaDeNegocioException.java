package com.almacen.pallets.excepcion;

/**
 * Se lanza cuando se viola una regla de negocio.
 * Ejemplo: registrar en un ingreso cerrado, serial duplicado, etc.
 */
public class ReglaDeNegocioException extends RuntimeException {
    public ReglaDeNegocioException(String mensaje) {
        super(mensaje);
    }
}
