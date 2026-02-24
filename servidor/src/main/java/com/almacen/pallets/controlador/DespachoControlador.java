package com.almacen.pallets.controlador;

import com.almacen.pallets.dto.Dtos;
import com.almacen.pallets.servicio.DespachoServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST para la gestión de despachos.
 */
@RestController
@RequestMapping("/api/despachos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DespachoControlador {

    private final DespachoServicio despachoServicio;

    /** POST /api/despachos - Crear despacho y asignar pallets (Supervisor) */
    @PostMapping
    public ResponseEntity<Dtos.RespuestaDespacho> crear(
            @Valid @RequestBody Dtos.SolicitudCrearDespacho solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(despachoServicio.crearDespacho(solicitud));
    }

    /** GET /api/despachos - Listar todos los despachos */
    @GetMapping
    public ResponseEntity<List<Dtos.RespuestaDespacho>> listarTodos() {
        return ResponseEntity.ok(despachoServicio.listarTodos());
    }

    /** GET /api/despachos/activos - Listar despachos pendientes y en proceso */
    @GetMapping("/activos")
    public ResponseEntity<List<Dtos.RespuestaDespacho>> listarActivos() {
        return ResponseEntity.ok(despachoServicio.listarActivos());
    }

    /** GET /api/despachos/{id} - Obtener despacho por ID */
    @GetMapping("/{id}")
    public ResponseEntity<Dtos.RespuestaDespacho> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(despachoServicio.obtenerPorId(id));
    }

    /** GET /api/despachos/{id}/pallets - Pallets asignados al despacho */
    @GetMapping("/{id}/pallets")
    public ResponseEntity<List<Dtos.RespuestaPallet>> listarPallets(@PathVariable Long id) {
        return ResponseEntity.ok(despachoServicio.listarPalletsDeDespacho(id));
    }

    /** PUT /api/despachos/{id}/confirmar-pallet - Auxiliar confirma recogida de pallet */
    @PutMapping("/{id}/confirmar-pallet")
    public ResponseEntity<Dtos.RespuestaDespacho> confirmarPallet(
            @PathVariable Long id,
            @Valid @RequestBody Dtos.SolicitudConfirmarPallet solicitud) {
        return ResponseEntity.ok(despachoServicio.confirmarPallet(id, solicitud));
    }

    /** PUT /api/despachos/{id}/completar - Supervisor completa el despacho */
    @PutMapping("/{id}/completar")
    public ResponseEntity<Dtos.RespuestaDespacho> completar(
            @PathVariable Long id,
            @Valid @RequestBody Dtos.SolicitudCompletarDespacho solicitud) {
        return ResponseEntity.ok(despachoServicio.completarDespacho(id, solicitud));
    }
}
