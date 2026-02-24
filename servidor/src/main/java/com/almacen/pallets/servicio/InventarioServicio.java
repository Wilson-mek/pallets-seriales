package com.almacen.pallets.servicio;

import com.almacen.pallets.dto.Dtos;
import com.almacen.pallets.excepcion.RecursoNoEncontradoException;
import com.almacen.pallets.modelo.*;
import com.almacen.pallets.repositorio.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio para consultas de inventario, trazabilidad y exportación de datos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventarioServicio {

    private final PalletRepositorio palletRepositorio;
    private final SerialPanelRepositorio serialPanelRepositorio;
    private final ReferenciaPanelRepositorio referenciaPanelRepositorio;
    private final IngresoRepositorio ingresoRepositorio;
    private final DespachoRepositorio despachoRepositorio;

    /**
     * Retorna el stock disponible: pallets en ingresos cerrados y no despachados.
     * Agrupados por referencia, con ID del pallet y sumatoria de seriales.
     */
    public List<Dtos.RespuestaInventarioPallet> consultarStockDisponible() {
        return palletRepositorio.findStockDisponible()
            .stream()
            .map(this::mapearInventarioPallet)
            .collect(Collectors.toList());
    }

    /**
     * Stock disponible filtrado por referencia de panel.
     */
    public List<Dtos.RespuestaInventarioPallet> consultarStockPorReferencia(Long referenciaId) {
        referenciaPanelRepositorio.findById(referenciaId)
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Referencia no encontrada con ID: " + referenciaId
            ));
        return palletRepositorio.findStockPorReferencia(referenciaId)
            .stream()
            .map(this::mapearInventarioPallet)
            .collect(Collectors.toList());
    }

    /**
     * Trazabilidad completa de un serial específico.
     * Muestra en qué ingreso entró, a qué pallet pertenece y si fue despachado.
     */
    public Map<String, Object> trazabilidadSerial(String numeroSerial) {
        String normalizado = numeroSerial.trim().toUpperCase();

        SerialPanel serial = serialPanelRepositorio.findByNumeroSerial(normalizado)
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Serial no encontrado: " + normalizado
            ));

        Pallet pallet = serial.getPallet();
        Ingreso ingreso = pallet.getIngreso();

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("serial", normalizado);
        resultado.put("pallet", pallet.getCodigoPallet());
        resultado.put("referencia", pallet.getReferencia().getCodigo());
        resultado.put("referenciaDescripcion", pallet.getReferencia().getDescripcion());
        resultado.put("ingreso", ingreso.getNumeroIngreso());
        resultado.put("cliente", ingreso.getCliente().getNombre());
        resultado.put("fechaIngreso", pallet.getFechaRegistro());
        resultado.put("registradoPor", pallet.getRegistradoPor());
        resultado.put("despachado", serial.isDespachado());

        if (serial.isDespachado() && serial.getDespacho() != null) {
            Despacho despacho = serial.getDespacho();
            resultado.put("numeroDespacho", despacho.getNumeroDespacho());
            resultado.put("fechaDespacho", despacho.getFechaCompletado());
            resultado.put("estadoDespacho", despacho.getEstado().getEtiqueta());
        }

        return resultado;
    }

    /**
     * Resumen de cantidades por referencia (cuántos paneles hay de cada tipo).
     */
    public List<Map<String, Object>> resumenPorReferencia() {
        List<Pallet> stockDisponible = palletRepositorio.findStockDisponible();

        Map<String, List<Pallet>> agrupado = stockDisponible.stream()
            .collect(Collectors.groupingBy(p -> p.getReferencia().getCodigo()));

        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Map.Entry<String, List<Pallet>> entrada : agrupado.entrySet()) {
            ReferenciaPanel ref = entrada.getValue().get(0).getReferencia();
            int totalPaneles = entrada.getValue().stream()
                .mapToInt(Pallet::getCantidadPaneles)
                .sum();
            int totalPallets = entrada.getValue().size();

            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("referenciaCodigo", ref.getCodigo());
            fila.put("referenciaDescripcion", ref.getDescripcion());
            fila.put("marca", ref.getMarca());
            fila.put("potenciaVatios", ref.getPotenciaVatios());
            fila.put("totalPallets", totalPallets);
            fila.put("totalPaneles", totalPaneles);

            // Detalle de cada pallet
            List<Map<String, Object>> detallePallets = entrada.getValue().stream().map(p -> {
                Map<String, Object> dp = new LinkedHashMap<>();
                dp.put("idPallet", p.getId());
                dp.put("codigoPallet", p.getCodigoPallet());
                dp.put("cantidadPaneles", p.getCantidadPaneles());
                dp.put("ingreso", p.getIngreso().getNumeroIngreso());
                return dp;
            }).collect(Collectors.toList());
            fila.put("pallets", detallePallets);

            resultado.add(fila);
        }

        resultado.sort(Comparator.comparing(m -> m.get("referenciaCodigo").toString()));
        return resultado;
    }

    /**
     * Exporta el inventario disponible a formato Excel (.xlsx).
     */
    public byte[] exportarInventarioExcel() throws IOException {
        List<Dtos.RespuestaInventarioPallet> inventario = consultarStockDisponible();

        try (Workbook libro = new XSSFWorkbook();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            Sheet hoja = libro.createSheet("Inventario");

            // Estilo encabezado
            CellStyle estiloEncabezado = libro.createCellStyle();
            Font fuenteNegrita = libro.createFont();
            fuenteNegrita.setBold(true);
            estiloEncabezado.setFont(fuenteNegrita);
            estiloEncabezado.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            estiloEncabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Encabezados
            String[] columnas = {
                "Pallet ID", "Código Pallet", "Referencia", "Descripción",
                "Marca", "Potencia (W)", "Cant. Paneles", "N° Ingreso", "Fecha Ingreso"
            };
            Row filaEncabezado = hoja.createRow(0);
            for (int i = 0; i < columnas.length; i++) {
                Cell celda = filaEncabezado.createCell(i);
                celda.setCellValue(columnas[i]);
                celda.setCellStyle(estiloEncabezado);
                hoja.autoSizeColumn(i);
            }

            // Datos
            int numeroFila = 1;
            for (Dtos.RespuestaInventarioPallet item : inventario) {
                Row fila = hoja.createRow(numeroFila++);
                fila.createCell(0).setCellValue(item.getPalletId());
                fila.createCell(1).setCellValue(item.getCodigoPallet());
                fila.createCell(2).setCellValue(item.getReferenciaCodigo());
                fila.createCell(3).setCellValue(item.getReferenciaDescripcion());
                fila.createCell(4).setCellValue(item.getMarca());
                fila.createCell(5).setCellValue(item.getPotenciaVatios());
                fila.createCell(6).setCellValue(item.getCantidadPaneles());
                fila.createCell(7).setCellValue(item.getNumeroIngreso());
                fila.createCell(8).setCellValue(
                    item.getFechaIngreso() != null ? item.getFechaIngreso().toString() : ""
                );
            }

            // Autoajustar columnas
            for (int i = 0; i < columnas.length; i++) {
                hoja.autoSizeColumn(i);
            }

            libro.write(salida);
            return salida.toByteArray();
        }
    }

    /**
     * Exporta un ingreso específico a CSV.
     */
    public String exportarIngresoCsv(Long ingresoId) {
        List<Pallet> pallets = palletRepositorio.findByIngresoId(ingresoId);
        StringBuilder csv = new StringBuilder();
        csv.append("Pallet ID,Código Pallet,Referencia,Serial,Fecha Registro,Registrado Por\n");

        for (Pallet pallet : pallets) {
            for (SerialPanel serial : pallet.getSeriales()) {
                csv.append(pallet.getId()).append(",")
                    .append(escaparCsv(pallet.getCodigoPallet())).append(",")
                    .append(escaparCsv(pallet.getReferencia().getCodigo())).append(",")
                    .append(escaparCsv(serial.getNumeroSerial())).append(",")
                    .append(serial.getFechaRegistro()).append(",")
                    .append(escaparCsv(pallet.getRegistradoPor())).append("\n");
            }
        }
        return csv.toString();
    }

    // ──────────────────────────────────────────
    // MÉTODOS PRIVADOS
    // ──────────────────────────────────────────

    private Dtos.RespuestaInventarioPallet mapearInventarioPallet(Pallet pallet) {
        return new Dtos.RespuestaInventarioPallet(
            pallet.getId(),
            pallet.getCodigoPallet(),
            pallet.getReferencia().getCodigo(),
            pallet.getReferencia().getDescripcion(),
            pallet.getReferencia().getMarca(),
            pallet.getReferencia().getPotenciaVatios(),
            pallet.getCantidadPaneles(),
            pallet.getIngreso().getNumeroIngreso(),
            pallet.getIngreso().getFechaCreacion()
        );
    }

    private String escaparCsv(String valor) {
        if (valor == null) return "";
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
