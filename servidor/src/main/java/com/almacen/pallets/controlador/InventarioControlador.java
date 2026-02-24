package com.almacen.pallets.controlador;

import com.almacen.pallets.dto.Dtos;
import com.almacen.pallets.excepcion.RecursoNoEncontradoException;
import com.almacen.pallets.modelo.ReferenciaPanel;
import com.almacen.pallets.repositorio.ClienteRepositorio;
import com.almacen.pallets.repositorio.ReferenciaPanelRepositorio;
import com.almacen.pallets.servicio.InventarioServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Endpoints REST para inventario, trazabilidad, referencias y clientes.
 */
@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InventarioControlador {

    private final InventarioServicio inventarioServicio;
    private final ReferenciaPanelRepositorio referenciaPanelRepositorio;
    private final ClienteRepositorio clienteRepositorio;

    // ──────────────────────────────────────────
    // INVENTARIO
    // ──────────────────────────────────────────

    /** GET /api/inventario - Stock disponible total */
    @GetMapping("/api/inventario")
    public ResponseEntity<List<Dtos.RespuestaInventarioPallet>> consultarStock() {
        return ResponseEntity.ok(inventarioServicio.consultarStockDisponible());
    }

    /** GET /api/inventario/referencia/{id} - Stock por referencia */
    @GetMapping("/api/inventario/referencia/{id}")
    public ResponseEntity<List<Dtos.RespuestaInventarioPallet>> stockPorReferencia(
            @PathVariable Long id) {
        return ResponseEntity.ok(inventarioServicio.consultarStockPorReferencia(id));
    }

    /** GET /api/inventario/resumen - Resumen agrupado por referencia */
    @GetMapping("/api/inventario/resumen")
    public ResponseEntity<List<Map<String, Object>>> resumenPorReferencia() {
        return ResponseEntity.ok(inventarioServicio.resumenPorReferencia());
    }

    /** GET /api/inventario/trazabilidad/{serial} - Trazabilidad de un serial */
    @GetMapping("/api/inventario/trazabilidad/{serial}")
    public ResponseEntity<Map<String, Object>> trazabilidad(@PathVariable String serial) {
        return ResponseEntity.ok(inventarioServicio.trazabilidadSerial(serial));
    }

    /** GET /api/inventario/exportar/excel - Descarga Excel del inventario */
    @GetMapping("/api/inventario/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel() throws IOException {
        byte[] contenido = inventarioServicio.exportarInventarioExcel();
        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.setContentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        cabeceras.setContentDisposition(
            ContentDisposition.attachment().filename("inventario_pallets.xlsx").build());
        return ResponseEntity.ok().headers(cabeceras).body(contenido);
    }

    /** GET /api/ingresos/{id}/exportar/csv - Descarga CSV de un ingreso */
    @GetMapping("/api/ingresos/{id}/exportar/csv")
    public ResponseEntity<String> exportarIngresoCsv(@PathVariable Long id) {
        String csv = inventarioServicio.exportarIngresoCsv(id);
        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.setContentType(MediaType.parseMediaType("text/csv; charset=UTF-8"));
        cabeceras.setContentDisposition(
            ContentDisposition.attachment().filename("ingreso_" + id + ".csv").build());
        return ResponseEntity.ok().headers(cabeceras).body(csv);
    }

    // ──────────────────────────────────────────
    // REFERENCIAS DE PANELES
    // ──────────────────────────────────────────

    /** GET /api/referencias - Listar referencias activas */
    @GetMapping("/api/referencias")
    public ResponseEntity<List<Dtos.RespuestaReferencia>> listarReferencias() {
        List<Dtos.RespuestaReferencia> referencias = referenciaPanelRepositorio.findByActivaTrue()
            .stream()
            .map(r -> new Dtos.RespuestaReferencia(
                r.getId(), r.getCodigo(), r.getDescripcion(),
                r.getMarca(), r.getPotenciaVatios(), r.isActiva()
            ))
            .collect(Collectors.toList());
        return ResponseEntity.ok(referencias);
    }

    /** POST /api/referencias - Crear nueva referencia */
    @PostMapping("/api/referencias")
    public ResponseEntity<Dtos.RespuestaReferencia> crearReferencia(
            @Valid @RequestBody Dtos.SolicitudCrearReferencia solicitud) {
        if (referenciaPanelRepositorio.existsByCodigo(solicitud.getCodigo())) {
            throw new com.almacen.pallets.excepcion.ReglaDeNegocioException(
                "Ya existe una referencia con código: " + solicitud.getCodigo()
            );
        }
        ReferenciaPanel nueva = new ReferenciaPanel(
            solicitud.getCodigo(), solicitud.getDescripcion(),
            solicitud.getMarca(), solicitud.getPotenciaVatios()
        );
        ReferenciaPanel guardada = referenciaPanelRepositorio.save(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(
            new Dtos.RespuestaReferencia(
                guardada.getId(), guardada.getCodigo(), guardada.getDescripcion(),
                guardada.getMarca(), guardada.getPotenciaVatios(), guardada.isActiva()
            )
        );
    }

    // ──────────────────────────────────────────
    // CLIENTES
    // ──────────────────────────────────────────

    /** GET /api/clientes - Listar clientes activos */
    @GetMapping("/api/clientes")
    public ResponseEntity<List<Map<String, Object>>> listarClientes() {
        List<Map<String, Object>> clientes = clienteRepositorio.findByActivoTrue()
            .stream()
            .map(c -> Map.of(
                "id", c.getId(),
                "nombre", c.getNombre(),
                "descripcion", c.getDescripcion() != null ? c.getDescripcion() : ""
            ))
            .collect(Collectors.toList());
        return ResponseEntity.ok(clientes);
    }
}
