package com.almacen.pallets.repositorio;

import com.almacen.pallets.modelo.ReferenciaPanel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReferenciaPanelRepositorio extends JpaRepository<ReferenciaPanel, Long> {
    Optional<ReferenciaPanel> findByCodigo(String codigo);
    List<ReferenciaPanel> findByActivaTrue();
    boolean existsByCodigo(String codigo);
}
