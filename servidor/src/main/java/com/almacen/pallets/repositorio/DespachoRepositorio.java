package com.almacen.pallets.repositorio;

import com.almacen.pallets.modelo.Despacho;
import com.almacen.pallets.modelo.EstadoDespacho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DespachoRepositorio extends JpaRepository<Despacho, Long> {

    Optional<Despacho> findByNumeroDespacho(String numeroDespacho);

    boolean existsByNumeroDespacho(String numeroDespacho);

    List<Despacho> findByEstadoOrderByFechaCreacionDesc(EstadoDespacho estado);

    List<Despacho> findByClienteIdOrderByFechaCreacionDesc(Long clienteId);

    @Query("SELECT d FROM Despacho d WHERE d.fechaCreacion BETWEEN :desde AND :hasta ORDER BY d.fechaCreacion DESC")
    List<Despacho> findByRangoDeFecha(
        @Param("desde") LocalDateTime desde,
        @Param("hasta") LocalDateTime hasta
    );

    @Query("SELECT d FROM Despacho d ORDER BY d.fechaCreacion DESC")
    List<Despacho> findTodosOrdenadosPorFecha();
}
