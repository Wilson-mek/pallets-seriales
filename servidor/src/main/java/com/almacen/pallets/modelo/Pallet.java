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
 * Representa un pallet físico que agrupa paneles solares de una misma referencia.
 * Cada pallet tiene entre 33 y 36 paneles con serial único.
 */
@Entity
@Table(name = "pallets",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"codigo_pallet", "ingreso_id"},
        name = "uk_pallet_ingreso"
    )
)
@Getter
@Setter
@NoArgsConstructor
public class Pallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identificador físico del pallet (escaneado o digitado por el auxiliar) */
    @NotBlank(message = "El código del pallet es obligatorio")
    @Column(name = "codigo_pallet", nullable = false, length = 100)
    private String codigoPallet;

    @NotNull(message = "El ingreso es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingreso_id", nullable = false)
    private Ingreso ingreso;

    @NotNull(message = "La referencia del panel es obligatoria")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "referencia_id", nullable = false)
    private ReferenciaPanel referencia;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    /** Auxiliar que registró el pallet */
    @Column(name = "registrado_por", nullable = false, length = 100)
    private String registradoPor;

    @OneToMany(mappedBy = "pallet", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<SerialPanel> seriales = new ArrayList<>();

    @PrePersist
    protected void antesDeGuardar() {
        this.fechaRegistro = LocalDateTime.now();
    }

    /** Agrega un serial al pallet */
    public void agregarSerial(SerialPanel serial) {
        serial.setPallet(this);
        this.seriales.add(serial);
    }

    /** Retorna cuántos paneles tiene registrados este pallet */
    public int getCantidadPaneles() {
        return seriales.size();
    }

    @Override
    public String toString() {
        return codigoPallet + " (" + getCantidadPaneles() + " paneles)";
    }
}
