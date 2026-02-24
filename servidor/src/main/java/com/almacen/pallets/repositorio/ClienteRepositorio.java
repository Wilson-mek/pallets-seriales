package com.almacen.pallets.repositorio;

import com.almacen.pallets.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepositorio extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByNombre(String nombre);
    List<Cliente> findByActivoTrue();
}
