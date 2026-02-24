package com.almacen.pallets.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Referencia comercial de un panel solar.
 * Ejemplo: "JKM550M-72HL4-V 550W", "TSM-400DE17M 400W"
 */
@Entity
@Table(name = "referencias_panel")
@Getter
@Setter
@NoArgsConstructor
public class ReferenciaPanel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El código de referencia es obligatorio")
    @Column(name = "codigo", nullable = false, unique = true, length = 100)
    private String codigo;

    @NotBlank(message = "La descripción es obligatoria")
    @Column(name = "descripcion", nullable = false, length = 255)
    private String descripcion;

    @NotBlank(message = "La marca es obligatoria")
    @Column(name = "marca", nullable = false, length = 100)
    private String marca;

    @Positive(message = "La potencia debe ser positiva")
    @Column(name = "potencia_vatios", nullable = false)
    private Integer potenciaVatios;

    @Column(name = "activa", nullable = false)
    private boolean activa = true;

    @OneToMany(mappedBy = "referencia", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Pallet> pallets = new ArrayList<>();

    public ReferenciaPanel(String codigo, String descripcion, String marca, Integer potenciaVatios) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.marca = marca;
        this.potenciaVatios = potenciaVatios;
    }

    @Override
    public String toString() {
        return codigo + " - " + descripcion + " (" + potenciaVatios + "W)";
    }
}
