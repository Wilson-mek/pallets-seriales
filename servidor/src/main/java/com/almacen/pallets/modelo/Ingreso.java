package com.almacen.pallets.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa un ingreso de mercancía al almacén.
 * El supervisor crea el ingreso con un número manual y los auxiliares
 * registran los pallets y seriales asociados.
 */
@Entity
@Table(name = "ingresos")
@Getter
@Setter
@NoArgsConstructor
public class Ingreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número de ingreso escrito manualmente por el supervisor (ej: "ING-2024-001") */
    @NotBlank(message = "El número de ingreso es obligatorio")
    @Column(name = "numero_ingreso", nullable = false, unique = true, length = 50)
    private String numeroIngreso;

    @NotNull(message = "El cliente es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoIngreso estado = EstadoIngreso.ABIERTO;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    /** Usuario supervisor que creó el ingreso */
    @Column(name = "creado_por", nullable = false, length = 100)
    private String creadoPor;

    /** Usuario supervisor que cerró el ingreso */
    @Column(name = "cerrado_por", length = 100)
    private String cerradoPor;

    @OneToMany(mappedBy = "ingreso", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Pallet> pallets = new ArrayList<>();

    @PrePersist
    protected void antesDeGuardar() {
        this.fechaCreacion = LocalDateTime.now();
    }

    /** Cierra el ingreso para que no se puedan agregar más pallets */
    public void cerrar(String usuarioCierre) {
        this.estado = EstadoIngreso.CERRADO;
        this.fechaCierre = LocalDateTime.now();
        this.cerradoPor = usuarioCierre;
    }

    public boolean estaAbierto() {
        return EstadoIngreso.ABIERTO.equals(this.estado);
    }

    /** Retorna el total de paneles registrados en todos los pallets del ingreso */
    public int getTotalPaneles() {
        return pallets.stream()
                .mapToInt(p -> p.getSeriales().size())
                .sum();
    }

    @Override
    public String toString() {
        return numeroIngreso + " [" + estado + "]";
    }
}
