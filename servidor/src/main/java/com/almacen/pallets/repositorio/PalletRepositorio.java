package com.almacen.pallets.repositorio;

import com.almacen.pallets.modelo.Pallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PalletRepositorio extends JpaRepository<Pallet, Long> {

    List<Pallet> findByIngresoId(Long ingresoId);

    Optional<Pallet> findByCodigoPalletAndIngresoId(String codigoPallet, Long ingresoId);

    boolean existsByCodigoPalletAndIngresoId(String codigoPallet, Long ingresoId);

    @Query("SELECT p FROM Pallet p WHERE p.referencia.id = :referenciaId ORDER BY p.fechaRegistro DESC")
    List<Pallet> findByReferenciaId(@Param("referenciaId") Long referenciaId);

    /**
     * Consulta para inventario: pallets con su referencia y cantidad de paneles.
     * Solo incluye pallets de ingresos cerrados (stock real disponible).
     */
    @Query("""
        SELECT p FROM Pallet p
        JOIN FETCH p.referencia r
        JOIN FETCH p.ingreso i
        WHERE i.estado = 'CERRADO'
        AND p.id NOT IN (
            SELECT dp.id FROM Despacho d JOIN d.palletsAsignados dp
            WHERE d.estado = 'COMPLETADO'
        )
        ORDER BY r.codigo, p.codigoPallet
        """)
    List<Pallet> findStockDisponible();

    @Query("""
        SELECT p FROM Pallet p
        JOIN FETCH p.referencia r
        WHERE r.id = :referenciaId
        AND p.ingreso.estado = 'CERRADO'
        ORDER BY p.codigoPallet
        """)
    List<Pallet> findStockPorReferencia(@Param("referenciaId") Long referenciaId);
}
