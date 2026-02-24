package com.almacen.pallets.servicio;

import com.almacen.pallets.dto.Dtos;
import com.almacen.pallets.excepcion.RecursoNoEncontradoException;
import com.almacen.pallets.excepcion.ReglaDeNegocioException;
import com.almacen.pallets.modelo.*;
import com.almacen.pallets.repositorio.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Lógica de negocio para la gestión de despachos.
 * El supervisor asigna pallets y los auxiliares confirman el picking.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DespachoServicio {

    private final DespachoRepositorio despachoRepositorio;
    private final ClienteRepositorio clienteRepositorio;
    private final PalletRepositorio palletRepositorio;
    private final SerialPanelRepositorio serialPanelRepositorio;

    // ──────────────────────────────────────────
    // DESPACHOS
    // ──────────────────────────────────────────

    @Transactional
    public Dtos.RespuestaDespacho crearDespacho(Dtos.SolicitudCrearDespacho solicitud) {
        if (despachoRepositorio.existsByNumeroDespacho(solicitud.getNumeroDespacho())) {
            throw new ReglaDeNegocioException(
                "Ya existe un despacho con el número: " + solicitud.getNumeroDespacho()
            );
        }

        Cliente cliente = clienteRepositorio.findById(solicitud.getClienteId())
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Cliente no encontrado con ID: " + solicitud.getClienteId()
            ));

        List<Pallet> pallets = solicitud.getPalletIds().stream()
            .map(pid -> palletRepositorio.findById(pid)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                    "Pallet no encontrado con ID: " + pid
                ))
            )
            .collect(Collectors.toList());

        // Verificar que ningún pallet esté ya en un despacho activo
        for (Pallet pallet : pallets) {
            if (pallet.getIngreso().getEstado() != EstadoIngreso.CERRADO) {
                throw new ReglaDeNegocioException(
                    "El pallet " + pallet.getCodigoPallet() +
                    " pertenece a un ingreso que aún no ha sido cerrado"
                );
            }
        }

        Despacho despacho = new Despacho();
        despacho.setNumeroDespacho(solicitud.getNumeroDespacho());
        despacho.setCliente(cliente);
        despacho.setObservaciones(solicitud.getObservaciones());
        despacho.setCreadoPor(solicitud.getCreadoPor());
        despacho.setEstado(EstadoDespacho.PENDIENTE);
        despacho.getPalletsAsignados().addAll(pallets);

        Despacho guardado = despachoRepositorio.save(despacho);
        log.info("Despacho creado: {} con {} pallets por {}",
            guardado.getNumeroDespacho(), pallets.size(), guardado.getCreadoPor());
        return mapearDespacho(guardado);
    }

    public List<Dtos.RespuestaDespacho> listarTodos() {
        return despachoRepositorio.findTodosOrdenadosPorFecha()
            .stream()
            .map(this::mapearDespacho)
            .collect(Collectors.toList());
    }

    public List<Dtos.RespuestaDespacho> listarActivos() {
        List<Despacho> pendientes = despachoRepositorio.findByEstadoOrderByFechaCreacionDesc(EstadoDespacho.PENDIENTE);
        List<Despacho> enProceso = despachoRepositorio.findByEstadoOrderByFechaCreacionDesc(EstadoDespacho.EN_PROCESO);
        pendientes.addAll(enProceso);
        return pendientes.stream().map(this::mapearDespacho).collect(Collectors.toList());
    }

    public Dtos.RespuestaDespacho obtenerPorId(Long id) {
        return mapearDespacho(buscarDespachoPorId(id));
    }

    public List<Dtos.RespuestaPallet> listarPalletsDeDespacho(Long despachoId) {
        Despacho despacho = buscarDespachoPorId(despachoId);
        return despacho.getPalletsAsignados().stream()
            .map(p -> {
                List<String> seriales = p.getSeriales().stream()
                    .map(SerialPanel::getNumeroSerial)
                    .collect(Collectors.toList());
                return new Dtos.RespuestaPallet(
                    p.getId(),
                    p.getCodigoPallet(),
                    p.getReferencia().getCodigo(),
                    p.getReferencia().getDescripcion(),
                    p.getCantidadPaneles(),
                    p.getFechaRegistro(),
                    p.getRegistradoPor(),
                    seriales
                );
            })
            .collect(Collectors.toList());
    }

    /**
     * El auxiliar confirma que recogió un pallet durante el picking.
     */
    @Transactional
    public Dtos.RespuestaDespacho confirmarPallet(Long despachoId, Dtos.SolicitudConfirmarPallet solicitud) {
        Despacho despacho = buscarDespachoPorId(despachoId);

        if (!despacho.estaEnProceso()) {
            throw new ReglaDeNegocioException(
                "El despacho " + despacho.getNumeroDespacho() + " no está activo: " + despacho.getEstado()
            );
        }

        boolean palletAsignado = despacho.getPalletsAsignados().stream()
            .anyMatch(p -> p.getId().equals(solicitud.getPalletId()));

        if (!palletAsignado) {
            throw new ReglaDeNegocioException(
                "El pallet no está asignado a este despacho"
            );
        }

        if (despacho.getIdsConfirmados().contains(solicitud.getPalletId())) {
            throw new ReglaDeNegocioException(
                "El pallet ya fue confirmado anteriormente en este despacho"
            );
        }

        // Marcar los seriales del pallet como despachados
        Pallet pallet = palletRepositorio.findById(solicitud.getPalletId())
            .orElseThrow(() -> new RecursoNoEncontradoException("Pallet no encontrado"));

        pallet.getSeriales().forEach(serial -> {
            serial.setDespachado(true);
            serial.setDespacho(despacho);
        });
        palletRepositorio.save(pallet);

        despacho.getIdsConfirmados().add(solicitud.getPalletId());

        // Si todos los pallets fueron confirmados, pasar a EN_PROCESO
        if (despacho.getEstado() == EstadoDespacho.PENDIENTE) {
            despacho.setEstado(EstadoDespacho.EN_PROCESO);
        }

        log.info("Pallet {} confirmado en despacho {} por {}",
            pallet.getCodigoPallet(), despacho.getNumeroDespacho(), solicitud.getConfirmadoPor());

        return mapearDespacho(despachoRepositorio.save(despacho));
    }

    /**
     * El supervisor cierra/completa el despacho.
     */
    @Transactional
    public Dtos.RespuestaDespacho completarDespacho(Long id, Dtos.SolicitudCompletarDespacho solicitud) {
        Despacho despacho = buscarDespachoPorId(id);

        if (!despacho.estaEnProceso()) {
            throw new ReglaDeNegocioException(
                "Solo se pueden completar despachos en proceso. Estado actual: " + despacho.getEstado()
            );
        }

        despacho.completar(solicitud.getCompletadoPor());
        Despacho guardado = despachoRepositorio.save(despacho);
        log.info("Despacho completado: {} por {}", guardado.getNumeroDespacho(), guardado.getCompletadoPor());
        return mapearDespacho(guardado);
    }

    // ──────────────────────────────────────────
    // MÉTODOS PRIVADOS
    // ──────────────────────────────────────────

    private Despacho buscarDespachoPorId(Long id) {
        return despachoRepositorio.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Despacho no encontrado con ID: " + id));
    }

    private Dtos.RespuestaDespacho mapearDespacho(Despacho despacho) {
        return new Dtos.RespuestaDespacho(
            despacho.getId(),
            despacho.getNumeroDespacho(),
            despacho.getCliente().getNombre(),
            despacho.getEstado().getEtiqueta(),
            despacho.getObservaciones(),
            despacho.getFechaCreacion(),
            despacho.getFechaCompletado(),
            despacho.getCreadoPor(),
            despacho.getCompletadoPor(),
            despacho.getPalletsAsignados().size(),
            despacho.getCantidadPalletsConfirmados(),
            despacho.getTotalPanelesAsignados()
        );
    }
}
