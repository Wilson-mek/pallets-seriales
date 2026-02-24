package com.almacen.pallets.controlador;

import com.almacen.pallets.dto.Dtos;
import com.almacen.pallets.servicio.IngresoServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST para la gestión de ingresos.
 */
@RestController
@RequestMapping("/api/ingresos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class IngresoControlador {

    private final IngresoServicio ingresoServicio;

    /** POST /api/ingresos - Crear un nuevo ingreso (Supervisor) */
    @PostMapping
    public ResponseEntity<Dtos.RespuestaIngreso> crear(
            @Valid @RequestBody Dtos.SolicitudCrearIngreso solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ingresoServicio.crearIngreso(solicitud));
    }

    /** GET /api/ingresos - Listar todos los ingresos */
    @GetMapping
    public ResponseEntity<List<Dtos.RespuestaIngreso>> listarTodos() {
        return ResponseEntity.ok(ingresoServicio.listarTodos());
    }

    /** GET /api/ingresos/abiertos - Listar ingresos abiertos (para auxiliares) */
    @GetMapping("/abiertos")
    public ResponseEntity<List<Dtos.RespuestaIngreso>> listarAbiertos() {
        return ResponseEntity.ok(ingresoServicio.listarAbiertos());
    }

    /** GET /api/ingresos/{id} - Obtener ingreso por ID */
    @GetMapping("/{id}")
    public ResponseEntity<Dtos.RespuestaIngreso> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ingresoServicio.obtenerPorId(id));
    }

    /** GET /api/ingresos/numero/{numero} - Obtener ingreso por número */
    @GetMapping("/numero/{numero}")
    public ResponseEntity<Dtos.RespuestaIngreso> obtenerPorNumero(@PathVariable String numero) {
        return ResponseEntity.ok(ingresoServicio.obtenerPorNumero(numero));
    }

    /** PUT /api/ingresos/{id}/cerrar - Cerrar ingreso (Supervisor) */
    @PutMapping("/{id}/cerrar")
    public ResponseEntity<Dtos.RespuestaIngreso> cerrar(
            @PathVariable Long id,
            @Valid @RequestBody Dtos.SolicitudCerrarIngreso solicitud) {
        return ResponseEntity.ok(ingresoServicio.cerrarIngreso(id, solicitud));
    }

    /** POST /api/ingresos/{id}/pallets - Registrar pallet en un ingreso (Auxiliar) */
    @PostMapping("/{id}/pallets")
    public ResponseEntity<Dtos.RespuestaPallet> registrarPallet(
            @PathVariable Long id,
            @Valid @RequestBody Dtos.SolicitudRegistrarPallet solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ingresoServicio.registrarPallet(id, solicitud));
    }

    /** GET /api/ingresos/{id}/pallets - Listar pallets de un ingreso */
    @GetMapping("/{id}/pallets")
    public ResponseEntity<List<Dtos.RespuestaPallet>> listarPallets(@PathVariable Long id) {
        return ResponseEntity.ok(ingresoServicio.listarPalletsPorIngreso(id));
    }

    /** GET /api/ingresos/validar-serial/{serial} - Validar serial en tiempo real */
    @GetMapping("/validar-serial/{serial}")
    public ResponseEntity<Dtos.RespuestaValidacionSerial> validarSerial(
            @PathVariable String serial) {
        return ResponseEntity.ok(ingresoServicio.validarSerial(serial));
    }
}
