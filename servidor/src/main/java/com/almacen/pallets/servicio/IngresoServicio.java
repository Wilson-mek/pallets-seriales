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
 * Lógica de negocio para la gestión de ingresos de pallets al almacén.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngresoServicio {

    private final IngresoRepositorio ingresoRepositorio;
    private final ClienteRepositorio clienteRepositorio;
    private final PalletRepositorio palletRepositorio;
    private final ReferenciaPanelRepositorio referenciaPanelRepositorio;
    private final SerialPanelRepositorio serialPanelRepositorio;

    // ──────────────────────────────────────────
    // INGRESOS
    // ──────────────────────────────────────────

    @Transactional
    public Dtos.RespuestaIngreso crearIngreso(Dtos.SolicitudCrearIngreso solicitud) {
        if (ingresoRepositorio.existsByNumeroIngreso(solicitud.getNumeroIngreso())) {
            throw new ReglaDeNegocioException(
                "Ya existe un ingreso con el número: " + solicitud.getNumeroIngreso()
            );
        }

        Cliente cliente = clienteRepositorio.findById(solicitud.getClienteId())
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Cliente no encontrado con ID: " + solicitud.getClienteId()
            ));

        Ingreso ingreso = new Ingreso();
        ingreso.setNumeroIngreso(solicitud.getNumeroIngreso());
        ingreso.setCliente(cliente);
        ingreso.setObservaciones(solicitud.getObservaciones());
        ingreso.setCreadoPor(solicitud.getCreadoPor());

        Ingreso guardado = ingresoRepositorio.save(ingreso);
        log.info("Ingreso creado: {} por {}", guardado.getNumeroIngreso(), guardado.getCreadoPor());
        return mapearIngreso(guardado);
    }

    public List<Dtos.RespuestaIngreso> listarTodos() {
        return ingresoRepositorio.findTodosOrdenadosPorFecha()
            .stream()
            .map(this::mapearIngreso)
            .collect(Collectors.toList());
    }

    public List<Dtos.RespuestaIngreso> listarAbiertos() {
        return ingresoRepositorio.findByEstadoOrderByFechaCreacionDesc(EstadoIngreso.ABIERTO)
            .stream()
            .map(this::mapearIngreso)
            .collect(Collectors.toList());
    }

    public Dtos.RespuestaIngreso obtenerPorId(Long id) {
        Ingreso ingreso = buscarIngresoPorId(id);
        return mapearIngreso(ingreso);
    }

    public Dtos.RespuestaIngreso obtenerPorNumero(String numero) {
        Ingreso ingreso = ingresoRepositorio.findByNumeroIngreso(numero)
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Ingreso no encontrado con número: " + numero
            ));
        return mapearIngreso(ingreso);
    }

    @Transactional
    public Dtos.RespuestaIngreso cerrarIngreso(Long id, Dtos.SolicitudCerrarIngreso solicitud) {
        Ingreso ingreso = buscarIngresoPorId(id);

        if (!ingreso.estaAbierto()) {
            throw new ReglaDeNegocioException(
                "El ingreso " + ingreso.getNumeroIngreso() + " ya está " + ingreso.getEstado()
            );
        }

        ingreso.cerrar(solicitud.getCerradoPor());
        Ingreso guardado = ingresoRepositorio.save(ingreso);
        log.info("Ingreso cerrado: {} por {}", guardado.getNumeroIngreso(), guardado.getCerradoPor());
        return mapearIngreso(guardado);
    }

    // ──────────────────────────────────────────
    // PALLETS DENTRO DE UN INGRESO
    // ──────────────────────────────────────────

    @Transactional
    public Dtos.RespuestaPallet registrarPallet(Long ingresoId, Dtos.SolicitudRegistrarPallet solicitud) {
        Ingreso ingreso = buscarIngresoPorId(ingresoId);

        if (!ingreso.estaAbierto()) {
            throw new ReglaDeNegocioException(
                "No se puede registrar en el ingreso " + ingreso.getNumeroIngreso() +
                " porque está " + ingreso.getEstado()
            );
        }

        if (palletRepositorio.existsByCodigoPalletAndIngresoId(solicitud.getCodigoPallet(), ingresoId)) {
            throw new ReglaDeNegocioException(
                "El pallet '" + solicitud.getCodigoPallet() + "' ya fue registrado en este ingreso"
            );
        }

        ReferenciaPanel referencia = referenciaPanelRepositorio.findById(solicitud.getReferenciaId())
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Referencia de panel no encontrada con ID: " + solicitud.getReferenciaId()
            ));

        validarSeriales(solicitud.getSeriales());

        Pallet pallet = new Pallet();
        pallet.setCodigoPallet(solicitud.getCodigoPallet());
        pallet.setIngreso(ingreso);
        pallet.setReferencia(referencia);
        pallet.setRegistradoPor(solicitud.getRegistradoPor());

        for (String numeroSerial : solicitud.getSeriales()) {
            SerialPanel serial = new SerialPanel(numeroSerial.trim().toUpperCase());
            pallet.agregarSerial(serial);
        }

        Pallet guardado = palletRepositorio.save(pallet);
        log.info("Pallet {} registrado en ingreso {} con {} seriales",
            guardado.getCodigoPallet(), ingreso.getNumeroIngreso(), guardado.getCantidadPaneles());
        return mapearPallet(guardado);
    }

    public List<Dtos.RespuestaPallet> listarPalletsPorIngreso(Long ingresoId) {
        buscarIngresoPorId(ingresoId); // Verifica que el ingreso existe
        return palletRepositorio.findByIngresoId(ingresoId)
            .stream()
            .map(this::mapearPallet)
            .collect(Collectors.toList());
    }

    public Dtos.RespuestaValidacionSerial validarSerial(String numeroSerial) {
        String serialNormalizado = numeroSerial.trim().toUpperCase();
        boolean existe = serialPanelRepositorio.existsByNumeroSerial(serialNormalizado);
        if (existe) {
            return new Dtos.RespuestaValidacionSerial(
                serialNormalizado, false, "El serial ya está registrado en el sistema"
            );
        }
        return new Dtos.RespuestaValidacionSerial(serialNormalizado, true, "Serial disponible");
    }

    // ──────────────────────────────────────────
    // MÉTODOS PRIVADOS
    // ──────────────────────────────────────────

    private void validarSeriales(List<String> seriales) {
        if (seriales == null || seriales.isEmpty()) {
            throw new ReglaDeNegocioException("El pallet debe tener al menos un serial");
        }
        if (seriales.size() < 33 || seriales.size() > 36) {
            throw new ReglaDeNegocioException(
                "Un pallet debe tener entre 33 y 36 paneles. Se recibieron: " + seriales.size()
            );
        }

        // Validar duplicados dentro de la misma solicitud
        long distintos = seriales.stream()
            .map(s -> s.trim().toUpperCase())
            .distinct().count();
        if (distintos != seriales.size()) {
            throw new ReglaDeNegocioException("La lista de seriales contiene duplicados");
        }

        // Validar que ningún serial ya exista en el sistema
        for (String serial : seriales) {
            String normalizado = serial.trim().toUpperCase();
            if (serialPanelRepositorio.existsByNumeroSerial(normalizado)) {
                throw new ReglaDeNegocioException(
                    "El serial '" + normalizado + "' ya existe en el sistema"
                );
            }
        }
    }

    private Ingreso buscarIngresoPorId(Long id) {
        return ingresoRepositorio.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Ingreso no encontrado con ID: " + id));
    }

    private Dtos.RespuestaIngreso mapearIngreso(Ingreso ingreso) {
        return new Dtos.RespuestaIngreso(
            ingreso.getId(),
            ingreso.getNumeroIngreso(),
            ingreso.getCliente().getNombre(),
            ingreso.getEstado().getEtiqueta(),
            ingreso.getObservaciones(),
            ingreso.getFechaCreacion(),
            ingreso.getFechaCierre(),
            ingreso.getCreadoPor(),
            ingreso.getCerradoPor(),
            ingreso.getPallets().size(),
            ingreso.getTotalPaneles()
        );
    }

    private Dtos.RespuestaPallet mapearPallet(Pallet pallet) {
        List<String> seriales = pallet.getSeriales().stream()
            .map(SerialPanel::getNumeroSerial)
            .collect(Collectors.toList());
        return new Dtos.RespuestaPallet(
            pallet.getId(),
            pallet.getCodigoPallet(),
            pallet.getReferencia().getCodigo(),
            pallet.getReferencia().getDescripcion(),
            pallet.getCantidadPaneles(),
            pallet.getFechaRegistro(),
            pallet.getRegistradoPor(),
            seriales
        );
    }
}
