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
 * Representa un despacho de mercancía del almacén.
 * El supervisor asigna pallets y los auxiliares confirman el picking.
 */
@Entity
@Table(name = "despachos")
@Getter
@Setter
@NoArgsConstructor
public class Despacho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número de despacho escrito manualmente por el supervisor (ej: "DES-2024-001") */
    @NotBlank(message = "El número de despacho es obligatorio")
    @Column(name = "numero_despacho", nullable = false, unique = true, length = 50)
    private String numeroDespacho;

    @NotNull(message = "El cliente es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoDespacho estado = EstadoDespacho.PENDIENTE;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_completado")
    private LocalDateTime fechaCompletado;

    /** Usuario supervisor que creó el despacho */
    @Column(name = "creado_por", nullable = false, length = 100)
    private String creadoPor;

    /** Usuario supervisor que completó el despacho */
    @Column(name = "completado_por", length = 100)
    private String completadoPor;

    /**
     * Pallets asignados por el supervisor para este despacho.
     * Los auxiliares confirman cada uno durante el picking.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "despacho_pallets",
        joinColumns = @JoinColumn(name = "despacho_id"),
        inverseJoinColumns = @JoinColumn(name = "pallet_id")
    )
    private List<Pallet> palletsAsignados = new ArrayList<>();

    /**
     * Pallets que el auxiliar ya confirmó (picking realizado).
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "despacho_pallets_confirmados",
        joinColumns = @JoinColumn(name = "despacho_id"))
    @Column(name = "pallet_id")
    private List<Long> idsConfirmados = new ArrayList<>();

    /** Seriales de paneles incluidos en este despacho */
    @OneToMany(mappedBy = "despacho", fetch = FetchType.LAZY)
    private List<SerialPanel> seriales = new ArrayList<>();

    @PrePersist
    protected void antesDeGuardar() {
        this.fechaCreacion = LocalDateTime.now();
    }

    public void completar(String usuarioSupervisor) {
        this.estado = EstadoDespacho.COMPLETADO;
        this.fechaCompletado = LocalDateTime.now();
        this.completadoPor = usuarioSupervisor;
    }

    public boolean estaEnProceso() {
        return EstadoDespacho.EN_PROCESO.equals(this.estado)
            || EstadoDespacho.PENDIENTE.equals(this.estado);
    }

    /** Retorna el total de paneles asignados para despachar */
    public int getTotalPanelesAsignados() {
        return palletsAsignados.stream()
                .mapToInt(p -> p.getSeriales().size())
                .sum();
    }

    /** Retorna cuántos pallets fueron confirmados por los auxiliares */
    public int getCantidadPalletsConfirmados() {
        return idsConfirmados.size();
    }

    @Override
    public String toString() {
        return numeroDespacho + " [" + estado + "]";
    }
}
