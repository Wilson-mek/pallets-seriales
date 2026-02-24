package com.almacen.pallets.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Agrupa todos los DTOs usados en la comunicación cliente-servidor.
 */
public class Dtos {

    // ======================= INGRESO =======================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SolicitudCrearIngreso {
        @NotBlank(message = "El número de ingreso es obligatorio")
        private String numeroIngreso;

        @NotNull(message = "El cliente es obligatorio")
        private Long clienteId;

        private String observaciones;

        @NotBlank(message = "El usuario que crea el ingreso es obligatorio")
        private String creadoPor;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RespuestaIngreso {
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
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SolicitudCerrarIngreso {
        @NotBlank(message = "El usuario supervisor es obligatorio")
        private String cerradoPor;
    }

    // ======================= PALLET =======================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SolicitudRegistrarPallet {
        @NotBlank(message = "El código del pallet es obligatorio")
        private String codigoPallet;

        @NotNull(message = "La referencia del panel es obligatoria")
        private Long referenciaId;

        @NotBlank(message = "El auxiliar que registra es obligatorio")
        private String registradoPor;

        @NotNull(message = "La lista de seriales es obligatoria")
        private List<String> seriales;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RespuestaPallet {
        private Long id;
        private String codigoPallet;
        private String referenciaCodigo;
        private String referenciaDescripcion;
        private int cantidadPaneles;
        private LocalDateTime fechaRegistro;
        private String registradoPor;
        private List<String> seriales;
    }

    // ======================= DESPACHO =======================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SolicitudCrearDespacho {
        @NotBlank(message = "El número de despacho es obligatorio")
        private String numeroDespacho;

        @NotNull(message = "El cliente es obligatorio")
        private Long clienteId;

        private String observaciones;

        @NotBlank(message = "El supervisor que crea el despacho es obligatorio")
        private String creadoPor;

        @NotNull(message = "Debe asignar al menos un pallet")
        private List<Long> palletIds;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RespuestaDespacho {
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
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SolicitudConfirmarPallet {
        @NotNull(message = "El ID del pallet es obligatorio")
        private Long palletId;

        @NotBlank(message = "El auxiliar que confirma es obligatorio")
        private String confirmadoPor;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SolicitudCompletarDespacho {
        @NotBlank(message = "El supervisor que completa el despacho es obligatorio")
        private String completadoPor;
    }

    // ======================= INVENTARIO =======================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RespuestaInventarioPallet {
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

    // ======================= VALIDACIÓN =======================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RespuestaValidacionSerial {
        private String numeroSerial;
        private boolean disponible;
        private String mensaje;
    }

    // ======================= REFERENCIAS =======================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SolicitudCrearReferencia {
        @NotBlank
        private String codigo;
        @NotBlank
        private String descripcion;
        @NotBlank
        private String marca;
        @NotNull
        private Integer potenciaVatios;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RespuestaReferencia {
        private Long id;
        private String codigo;
        private String descripcion;
        private String marca;
        private Integer potenciaVatios;
        private boolean activa;
    }
}
