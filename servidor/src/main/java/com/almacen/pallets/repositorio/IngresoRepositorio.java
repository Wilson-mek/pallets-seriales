package com.almacen.pallets.repositorio;

import com.almacen.pallets.modelo.EstadoIngreso;
import com.almacen.pallets.modelo.Ingreso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IngresoRepositorio extends JpaRepository<Ingreso, Long> {

    Optional<Ingreso> findByNumeroIngreso(String numeroIngreso);

    boolean existsByNumeroIngreso(String numeroIngreso);

    List<Ingreso> findByEstadoOrderByFechaCreacionDesc(EstadoIngreso estado);

    List<Ingreso> findByClienteIdOrderByFechaCreacionDesc(Long clienteId);

    @Query("SELECT i FROM Ingreso i WHERE i.fechaCreacion BETWEEN :desde AND :hasta ORDER BY i.fechaCreacion DESC")
    List<Ingreso> findByRangoDeFecha(
        @Param("desde") LocalDateTime desde,
        @Param("hasta") LocalDateTime hasta
    );

    @Query("SELECT i FROM Ingreso i ORDER BY i.fechaCreacion DESC")
    List<Ingreso> findTodosOrdenadosPorFecha();
}
