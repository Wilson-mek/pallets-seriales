package com.almacen.pallets.repositorio;

import com.almacen.pallets.modelo.SerialPanel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SerialPanelRepositorio extends JpaRepository<SerialPanel, Long> {

    Optional<SerialPanel> findByNumeroSerial(String numeroSerial);

    boolean existsByNumeroSerial(String numeroSerial);

    List<SerialPanel> findByPalletId(Long palletId);

    @Query("SELECT s FROM SerialPanel s WHERE s.pallet.ingreso.id = :ingresoId")
    List<SerialPanel> findByIngresoId(@Param("ingresoId") Long ingresoId);

    @Query("SELECT s FROM SerialPanel s WHERE s.despacho.id = :despachoId")
    List<SerialPanel> findByDespachoId(@Param("despachoId") Long despachoId);

    /** Verifica si un serial ya fue despachado */
    boolean existsByNumeroSerialAndDespachado(String numeroSerial, boolean despachado);
}
