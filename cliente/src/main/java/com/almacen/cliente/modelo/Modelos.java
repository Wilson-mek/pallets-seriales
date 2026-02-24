package com.almacen.cliente.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Modelos de datos del cliente JavaFX.
 * Espejan los DTOs del servidor para deserialización JSON.
 */
public class Modelos {

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Ingreso {
        private Long id;
        private String numeroIngreso;
        private String cliente;
        private String estado;
        private String observaciones;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaCierre;
        private String creadoPor;
        private String cerradoPor;
        private int totalPallets;
        private int totalPaneles;

        @Override
        public String toString() {
            return numeroIngreso + " - " + cliente + " [" + estado + "] " +
                   totalPallets + " pallets / " + totalPaneles + " paneles";
        }
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Pallet {
        private Long id;
        private String codigoPallet;
        private String referenciaCodigo;
        private String referenciaDescripcion;
        private int cantidadPaneles;
        private LocalDateTime fechaRegistro;
        private String registradoPor;
        private List<String> seriales;

        @Override
        public String toString() {
            return codigoPallet + " | " + referenciaCodigo + " | " + cantidadPaneles + " paneles";
        }
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Despacho {
        private Long id;
        private String numeroDespacho;
        private String cliente;
        private String estado;
        private String observaciones;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaCompletado;
        private String creadoPor;
        private String completadoPor;
        private int totalPalletsAsignados;
        private int totalPalletsConfirmados;
        private int totalPanelesAsignados;

        @Override
        public String toString() {
            return numeroDespacho + " - " + cliente + " [" + estado + "] " +
                   totalPalletsConfirmados + "/" + totalPalletsAsignados + " pallets";
        }
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Referencia {
        private Long id;
        private String codigo;
        private String descripcion;
        private String marca;
        private Integer potenciaVatios;
        private boolean activa;

        @Override
        public String toString() {
            return codigo + " - " + descripcion + " (" + potenciaVatios + "W)";
        }
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Cliente {
        private Long id;
        private String nombre;
        private String descripcion;

        @Override
        public String toString() {
            return nombre;
        }
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ValidacionSerial {
        private String numeroSerial;
        private boolean disponible;
        private String mensaje;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InventarioPallet {
        private Long palletId;
        private String codigoPallet;
        private String referenciaCodigo;
        private String referenciaDescripcion;
        private String marca;
        private Integer potenciaVatios;
        private int cantidadPaneles;
        private String numeroIngreso;
        private LocalDateTime fechaIngreso;
    }
}
