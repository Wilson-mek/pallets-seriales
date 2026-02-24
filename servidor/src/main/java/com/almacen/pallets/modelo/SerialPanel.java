package com.almacen.pallets.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Serial único de un panel solar individual.
 * Cada panel tiene un serial irrepetible en todo el sistema.
 */
@Entity
@Table(name = "seriales_panel",
    indexes = {
        @Index(name = "idx_serial_numero", columnList = "numero_serial"),
        @Index(name = "idx_serial_pallet", columnList = "pallet_id")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class SerialPanel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Serial único del panel (global en todo el sistema) */
    @NotBlank(message = "El número de serial es obligatorio")
    @Column(name = "numero_serial", nullable = false, unique = true, length = 100)
    private String numeroSerial;

    @NotNull(message = "El pallet es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pallet_id", nullable = false)
    private Pallet pallet;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    /** Indica si este serial fue despachado */
    @Column(name = "despachado", nullable = false)
    private boolean despachado = false;

    /** Despacho al que pertenece (nulo si aún no ha sido despachado) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "despacho_id")
    private Despacho despacho;

    @PrePersist
    protected void antesDeGuardar() {
        this.fechaRegistro = LocalDateTime.now();
    }

    public SerialPanel(String numeroSerial) {
        this.numeroSerial = numeroSerial;
    }

    @Override
    public String toString() {
        return numeroSerial;
    }
}
