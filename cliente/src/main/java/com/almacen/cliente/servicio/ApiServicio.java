package com.almacen.cliente.servicio;

import com.almacen.cliente.modelo.Modelos;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Capa de servicio del cliente: encapsula todas las llamadas a la API REST.
 * Cada método lanza Exception en caso de error de red o del servidor.
 */
public class ApiServicio {

    private ApiServicio() {}

    // ──────────────────────────────────────────
    // INGRESOS
    // ──────────────────────────────────────────

    public static List<Modelos.Ingreso> listarIngresos() throws Exception {
        return ClienteHttp.get("/api/ingresos", new TypeReference<>() {});
    }

    public static List<Modelos.Ingreso> listarIngresosAbiertos() throws Exception {
        return ClienteHttp.get("/api/ingresos/abiertos", new TypeReference<>() {});
    }

    public static Modelos.Ingreso obtenerIngreso(Long id) throws Exception {
        return ClienteHttp.get("/api/ingresos/" + id, new TypeReference<>() {});
    }

    public static Modelos.Ingreso crearIngreso(String numero, Long clienteId,
                                                String observaciones, String usuario) throws Exception {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("numeroIngreso", numero);
        cuerpo.put("clienteId", clienteId);
        cuerpo.put("observaciones", observaciones);
        cuerpo.put("creadoPor", usuario);
        return ClienteHttp.post("/api/ingresos", cuerpo, new TypeReference<>() {});
    }

    public static Modelos.Ingreso cerrarIngreso(Long id, String usuario) throws Exception {
        Map<String, String> cuerpo = Map.of("cerradoPor", usuario);
        return ClienteHttp.put("/api/ingresos/" + id + "/cerrar", cuerpo, new TypeReference<>() {});
    }

    public static List<Modelos.Pallet> listarPalletsDeIngreso(Long ingresoId) throws Exception {
        return ClienteHttp.get("/api/ingresos/" + ingresoId + "/pallets", new TypeReference<>() {});
    }

    public static Modelos.Pallet registrarPallet(Long ingresoId, String codigoPallet,
                                                  Long referenciaId, List<String> seriales,
                                                  String usuario) throws Exception {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("codigoPallet", codigoPallet);
        cuerpo.put("referenciaId", referenciaId);
        cuerpo.put("seriales", seriales);
        cuerpo.put("registradoPor", usuario);
        return ClienteHttp.post("/api/ingresos/" + ingresoId + "/pallets", cuerpo, new TypeReference<>() {});
    }

    public static Modelos.ValidacionSerial validarSerial(String serial) throws Exception {
        return ClienteHttp.get("/api/ingresos/validar-serial/" + serial, new TypeReference<>() {});
    }

    // ──────────────────────────────────────────
    // DESPACHOS
    // ──────────────────────────────────────────

    public static List<Modelos.Despacho> listarDespachos() throws Exception {
        return ClienteHttp.get("/api/despachos", new TypeReference<>() {});
    }

    public static List<Modelos.Despacho> listarDespachosActivos() throws Exception {
        return ClienteHttp.get("/api/despachos/activos", new TypeReference<>() {});
    }

    public static Modelos.Despacho crearDespacho(String numero, Long clienteId,
                                                  List<Long> palletIds, String observaciones,
                                                  String usuario) throws Exception {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("numeroDespacho", numero);
        cuerpo.put("clienteId", clienteId);
        cuerpo.put("palletIds", palletIds);
        cuerpo.put("observaciones", observaciones);
        cuerpo.put("creadoPor", usuario);
        return ClienteHttp.post("/api/despachos", cuerpo, new TypeReference<>() {});
    }

    public static List<Modelos.Pallet> listarPalletsDeDespacho(Long despachoId) throws Exception {
        return ClienteHttp.get("/api/despachos/" + despachoId + "/pallets", new TypeReference<>() {});
    }

    public static Modelos.Despacho confirmarPallet(Long despachoId, Long palletId, String usuario) throws Exception {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("palletId", palletId);
        cuerpo.put("confirmadoPor", usuario);
        return ClienteHttp.put("/api/despachos/" + despachoId + "/confirmar-pallet", cuerpo, new TypeReference<>() {});
    }

    public static Modelos.Despacho completarDespacho(Long despachoId, String usuario) throws Exception {
        Map<String, String> cuerpo = Map.of("completadoPor", usuario);
        return ClienteHttp.put("/api/despachos/" + despachoId + "/completar", cuerpo, new TypeReference<>() {});
    }

    // ──────────────────────────────────────────
    // INVENTARIO
    // ──────────────────────────────────────────

    public static List<Modelos.InventarioPallet> consultarInventario() throws Exception {
        return ClienteHttp.get("/api/inventario", new TypeReference<>() {});
    }

    public static List<Map<String, Object>> resumenPorReferencia() throws Exception {
        return ClienteHttp.get("/api/inventario/resumen", new TypeReference<>() {});
    }

    public static Map<String, Object> trazabilidadSerial(String serial) throws Exception {
        return ClienteHttp.get("/api/inventario/trazabilidad/" + serial, new TypeReference<>() {});
    }

    public static byte[] exportarInventarioExcel() throws Exception {
        return ClienteHttp.getBytes("/api/inventario/exportar/excel");
    }

    public static String exportarIngresoCsv(Long ingresoId) throws Exception {
        return ClienteHttp.get("/api/ingresos/" + ingresoId + "/exportar/csv", new TypeReference<>() {});
    }

    // ──────────────────────────────────────────
    // CATÁLOGOS
    // ──────────────────────────────────────────

    public static List<Modelos.Referencia> listarReferencias() throws Exception {
        return ClienteHttp.get("/api/referencias", new TypeReference<>() {});
    }

    public static List<Modelos.Cliente> listarClientes() throws Exception {
        return ClienteHttp.get("/api/clientes", new TypeReference<>() {});
    }
}
