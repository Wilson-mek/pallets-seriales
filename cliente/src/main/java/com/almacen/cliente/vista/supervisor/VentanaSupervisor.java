package com.almacen.cliente.vista.supervisor;

import com.almacen.cliente.modelo.Modelos;
import com.almacen.cliente.servicio.ApiServicio;
import com.almacen.cliente.util.ConfiguracionCliente;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Ventana principal del Supervisor.
 * Permite gestionar ingresos, despachos, inventario y trazabilidad.
 */
public class VentanaSupervisor {

    private final Stage escenario;

    // Tabs
    private TabPane panelPestanas;

    // Pestaña Ingresos
    private TableView<Modelos.Ingreso> tablaIngresos;
    private Label lblEstadoIngresos;

    // Pestaña Despachos
    private TableView<Modelos.Despacho> tablaDespachos;
    private Label lblEstadoDespachos;

    // Pestaña Inventario
    private TableView<Modelos.InventarioPallet> tablaInventario;
    private Label lblEstadoInventario;

    // Pestaña Trazabilidad
    private TextField txtSerialBusqueda;
    private TextArea areaTrazabilidad;

    public VentanaSupervisor(Stage escenario) {
        this.escenario = escenario;
    }

    public Scene construirEscena() {
        // Barra superior
        HBox barraTop = construirBarraSuperior();

        // Panel de pestañas
        panelPestanas = new TabPane();
        panelPestanas.getTabs().addAll(
            construirPestanaIngresos(),
            construirPestanaDespachos(),
            construirPestanaInventario(),
            construirPestanaTrazabilidad()
        );
        panelPestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        VBox raiz = new VBox(barraTop, panelPestanas);
        VBox.setVgrow(panelPestanas, Priority.ALWAYS);

        Scene escena = new Scene(raiz, 1100, 720);
        escena.getStylesheets().add(getClass().getResource("/estilos/supervisor.css") != null
            ? getClass().getResource("/estilos/supervisor.css").toExternalForm() : "");

        return escena;
    }

    // ──────────────────────────────────────────
    // BARRA SUPERIOR
    // ──────────────────────────────────────────

    private HBox construirBarraSuperior() {
        Label titulo = new Label("Sistema de Pallets — Supervisor");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        titulo.setTextFill(Color.WHITE);

        Label lblUsuario = new Label("Usuario: " + ConfiguracionCliente.getUsuarioActual());
        lblUsuario.setTextFill(Color.LIGHTGRAY);

        Button btnCerrarSesion = new Button("Cerrar sesión");
        btnCerrarSesion.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-background-radius: 6;");
        btnCerrarSesion.setOnAction(e -> escenario.close());

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox barra = new HBox(15, titulo, espaciador, lblUsuario, btnCerrarSesion);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(10, 20, 10, 20));
        barra.setStyle("-fx-background-color: #1a237e;");
        return barra;
    }

    // ──────────────────────────────────────────
    // PESTAÑA INGRESOS
    // ──────────────────────────────────────────

    private Tab construirPestanaIngresos() {
        Tab tab = new Tab("📦 Ingresos");

        // Tabla
        tablaIngresos = new TableView<>();
        agregarColumna(tablaIngresos, "N° Ingreso", "numeroIngreso", 140);
        agregarColumna(tablaIngresos, "Cliente", "cliente", 120);
        agregarColumna(tablaIngresos, "Estado", "estado", 90);
        agregarColumna(tablaIngresos, "Pallets", "totalPallets", 70);
        agregarColumna(tablaIngresos, "Paneles", "totalPaneles", 80);
        agregarColumna(tablaIngresos, "Creado por", "creadoPor", 120);
        agregarColumna(tablaIngresos, "Cerrado por", "cerradoPor", 120);
        agregarColumna(tablaIngresos, "Creación", "fechaCreacion", 160);

        // Barra de acciones
        Button btnNuevo = boton("➕ Nuevo Ingreso", "#1565C0");
        Button btnCerrar = boton("🔒 Cerrar Ingreso", "#E65100");
        Button btnVerPallets = boton("👁 Ver Pallets", "#37474F");
        Button btnExportarCsv = boton("📄 Exportar CSV", "#4CAF50");
        Button btnRefrescar = boton("🔄 Actualizar", "#546E7A");

        lblEstadoIngresos = new Label();
        lblEstadoIngresos.setTextFill(Color.GRAY);

        HBox acciones = new HBox(10, btnNuevo, btnCerrar, btnVerPallets, btnExportarCsv, btnRefrescar, lblEstadoIngresos);
        acciones.setPadding(new Insets(10));
        acciones.setAlignment(Pos.CENTER_LEFT);

        // Eventos
        btnNuevo.setOnAction(e -> abrirDialogoNuevoIngreso());
        btnCerrar.setOnAction(e -> cerrarIngresoSeleccionado());
        btnVerPallets.setOnAction(e -> verPalletsDeIngreso());
        btnExportarCsv.setOnAction(e -> exportarIngresoCsv());
        btnRefrescar.setOnAction(e -> cargarIngresos());

        VBox contenido = new VBox(acciones, tablaIngresos);
        VBox.setVgrow(tablaIngresos, Priority.ALWAYS);
        contenido.setPadding(new Insets(0));

        tab.setContent(contenido);
        cargarIngresos();
        return tab;
    }

    private void cargarIngresos() {
        lblEstadoIngresos.setText("Cargando...");
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Ingreso> lista = ApiServicio.listarIngresos();
                Platform.runLater(() -> {
                    tablaIngresos.getItems().setAll(lista);
                    lblEstadoIngresos.setText(lista.size() + " ingresos");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> mostrarError("Error al cargar ingresos: " + ex.getMessage()));
            }
        });
    }

    private void abrirDialogoNuevoIngreso() {
        new DialogoNuevoIngreso(escenario, () -> cargarIngresos()).mostrar();
    }

    private void cerrarIngresoSeleccionado() {
        Modelos.Ingreso seleccionado = tablaIngresos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { mostrarAdvertencia("Selecciona un ingreso para cerrar."); return; }
        if (!"Abierto".equals(seleccionado.getEstado())) {
            mostrarAdvertencia("Solo se pueden cerrar ingresos en estado Abierto."); return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
            "¿Deseas cerrar el ingreso " + seleccionado.getNumeroIngreso() + "?\n" +
            "Nadie más podrá registrar pallets en él.", ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar cierre");
        confirmacion.setHeaderText(null);
        confirmacion.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                CompletableFuture.runAsync(() -> {
                    try {
                        ApiServicio.cerrarIngreso(seleccionado.getId(), ConfiguracionCliente.getUsuarioActual());
                        Platform.runLater(() -> {
                            mostrarInfo("Ingreso cerrado correctamente.");
                            cargarIngresos();
                        });
                    } catch (Exception ex) {
                        Platform.runLater(() -> mostrarError("Error: " + ex.getMessage()));
                    }
                });
            }
        });
    }

    private void verPalletsDeIngreso() {
        Modelos.Ingreso seleccionado = tablaIngresos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { mostrarAdvertencia("Selecciona un ingreso."); return; }
        new DialogoPalletsIngreso(escenario, seleccionado).mostrar();
    }

    private void exportarIngresoCsv() {
        Modelos.Ingreso seleccionado = tablaIngresos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { mostrarAdvertencia("Selecciona un ingreso para exportar."); return; }

        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar CSV");
        selector.setInitialFileName("ingreso_" + seleccionado.getNumeroIngreso() + ".csv");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File archivo = selector.showSaveDialog(escenario);

        if (archivo != null) {
            CompletableFuture.runAsync(() -> {
                try {
                    String csv = ApiServicio.exportarIngresoCsv(seleccionado.getId());
                    try (FileWriter fw = new FileWriter(archivo)) {
                        fw.write(csv);
                    }
                    Platform.runLater(() -> mostrarInfo("CSV exportado correctamente."));
                } catch (Exception ex) {
                    Platform.runLater(() -> mostrarError("Error al exportar: " + ex.getMessage()));
                }
            });
        }
    }

    // ──────────────────────────────────────────
    // PESTAÑA DESPACHOS
    // ──────────────────────────────────────────

    private Tab construirPestanaDespachos() {
        Tab tab = new Tab("🚚 Despachos");

        tablaDespachos = new TableView<>();
        agregarColumna(tablaDespachos, "N° Despacho", "numeroDespacho", 140);
        agregarColumna(tablaDespachos, "Cliente", "cliente", 120);
        agregarColumna(tablaDespachos, "Estado", "estado", 100);
        agregarColumna(tablaDespachos, "Pallets Asignados", "totalPalletsAsignados", 120);
        agregarColumna(tablaDespachos, "Pallets Confirmados", "totalPalletsConfirmados", 130);
        agregarColumna(tablaDespachos, "Paneles", "totalPanelesAsignados", 80);
        agregarColumna(tablaDespachos, "Creado por", "creadoPor", 110);
        agregarColumna(tablaDespachos, "Completado por", "completadoPor", 120);

        Button btnNuevo = boton("➕ Nuevo Despacho", "#1565C0");
        Button btnCompletar = boton("✅ Completar Despacho", "#2E7D32");
        Button btnVerPallets = boton("👁 Ver Pallets", "#37474F");
        Button btnRefrescar = boton("🔄 Actualizar", "#546E7A");

        lblEstadoDespachos = new Label();
        lblEstadoDespachos.setTextFill(Color.GRAY);

        HBox acciones = new HBox(10, btnNuevo, btnCompletar, btnVerPallets, btnRefrescar, lblEstadoDespachos);
        acciones.setPadding(new Insets(10));
        acciones.setAlignment(Pos.CENTER_LEFT);

        btnNuevo.setOnAction(e -> abrirDialogoNuevoDespacho());
        btnCompletar.setOnAction(e -> completarDespachoSeleccionado());
        btnVerPallets.setOnAction(e -> verPalletsDeDespacho());
        btnRefrescar.setOnAction(e -> cargarDespachos());

        VBox contenido = new VBox(acciones, tablaDespachos);
        VBox.setVgrow(tablaDespachos, Priority.ALWAYS);
        tab.setContent(contenido);
        cargarDespachos();
        return tab;
    }

    private void cargarDespachos() {
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Despacho> lista = ApiServicio.listarDespachos();
                Platform.runLater(() -> {
                    tablaDespachos.getItems().setAll(lista);
                    lblEstadoDespachos.setText(lista.size() + " despachos");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> mostrarError("Error al cargar despachos: " + ex.getMessage()));
            }
        });
    }

    private void abrirDialogoNuevoDespacho() {
        new DialogoNuevoDespacho(escenario, () -> cargarDespachos()).mostrar();
    }

    private void completarDespachoSeleccionado() {
        Modelos.Despacho seleccionado = tablaDespachos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { mostrarAdvertencia("Selecciona un despacho."); return; }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
            "¿Completar el despacho " + seleccionado.getNumeroDespacho() + "?",
            ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        confirmacion.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                CompletableFuture.runAsync(() -> {
                    try {
                        ApiServicio.completarDespacho(seleccionado.getId(), ConfiguracionCliente.getUsuarioActual());
                        Platform.runLater(() -> { mostrarInfo("Despacho completado."); cargarDespachos(); });
                    } catch (Exception ex) {
                        Platform.runLater(() -> mostrarError("Error: " + ex.getMessage()));
                    }
                });
            }
        });
    }

    private void verPalletsDeDespacho() {
        Modelos.Despacho seleccionado = tablaDespachos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) { mostrarAdvertencia("Selecciona un despacho."); return; }
        new DialogoPalletsDespacho(escenario, seleccionado).mostrar();
    }

    // ──────────────────────────────────────────
    // PESTAÑA INVENTARIO
    // ──────────────────────────────────────────

    private Tab construirPestanaInventario() {
        Tab tab = new Tab("📊 Inventario");

        tablaInventario = new TableView<>();
        agregarColumna(tablaInventario, "Pallet ID", "palletId", 80);
        agregarColumna(tablaInventario, "Código Pallet", "codigoPallet", 140);
        agregarColumna(tablaInventario, "Referencia", "referenciaCodigo", 150);
        agregarColumna(tablaInventario, "Descripción", "referenciaDescripcion", 220);
        agregarColumna(tablaInventario, "Marca", "marca", 100);
        agregarColumna(tablaInventario, "Vatios", "potenciaVatios", 70);
        agregarColumna(tablaInventario, "Paneles", "cantidadPaneles", 70);
        agregarColumna(tablaInventario, "Ingreso", "numeroIngreso", 130);

        Button btnCargar = boton("🔄 Actualizar", "#1565C0");
        Button btnExportarExcel = boton("📊 Exportar Excel", "#2E7D32");

        lblEstadoInventario = new Label();
        lblEstadoInventario.setTextFill(Color.GRAY);

        HBox acciones = new HBox(10, btnCargar, btnExportarExcel, lblEstadoInventario);
        acciones.setPadding(new Insets(10));
        acciones.setAlignment(Pos.CENTER_LEFT);

        btnCargar.setOnAction(e -> cargarInventario());
        btnExportarExcel.setOnAction(e -> exportarExcel());

        VBox contenido = new VBox(acciones, tablaInventario);
        VBox.setVgrow(tablaInventario, Priority.ALWAYS);
        tab.setContent(contenido);
        cargarInventario();
        return tab;
    }

    private void cargarInventario() {
        lblEstadoInventario.setText("Cargando...");
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.InventarioPallet> lista = ApiServicio.consultarInventario();
                Platform.runLater(() -> {
                    tablaInventario.getItems().setAll(lista);
                    int totalPaneles = lista.stream().mapToInt(Modelos.InventarioPallet::getCantidadPaneles).sum();
                    lblEstadoInventario.setText(lista.size() + " pallets | " + totalPaneles + " paneles en stock");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> mostrarError("Error al cargar inventario: " + ex.getMessage()));
            }
        });
    }

    private void exportarExcel() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Guardar Excel");
        selector.setInitialFileName("inventario_pallets.xlsx");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel", "*.xlsx"));
        File archivo = selector.showSaveDialog(escenario);

        if (archivo != null) {
            CompletableFuture.runAsync(() -> {
                try {
                    byte[] datos = ApiServicio.exportarInventarioExcel();
                    Files.write(archivo.toPath(), datos);
                    Platform.runLater(() -> mostrarInfo("Excel exportado correctamente."));
                } catch (Exception ex) {
                    Platform.runLater(() -> mostrarError("Error al exportar: " + ex.getMessage()));
                }
            });
        }
    }

    // ──────────────────────────────────────────
    // PESTAÑA TRAZABILIDAD
    // ──────────────────────────────────────────

    private Tab construirPestanaTrazabilidad() {
        Tab tab = new Tab("🔍 Trazabilidad");

        Label lbl = new Label("Ingresa el número de serial del panel:");
        lbl.setFont(Font.font("Arial", 13));

        txtSerialBusqueda = new TextField();
        txtSerialBusqueda.setPromptText("Ej: SN-20240101-001");
        txtSerialBusqueda.setPrefWidth(300);
        txtSerialBusqueda.setPrefHeight(38);
        txtSerialBusqueda.setFont(Font.font("Arial", 14));

        Button btnBuscar = boton("🔍 Buscar", "#1565C0");
        txtSerialBusqueda.setOnAction(e -> buscarTrazabilidad());
        btnBuscar.setOnAction(e -> buscarTrazabilidad());

        HBox filaBusqueda = new HBox(10, txtSerialBusqueda, btnBuscar);
        filaBusqueda.setAlignment(Pos.CENTER_LEFT);

        areaTrazabilidad = new TextArea();
        areaTrazabilidad.setEditable(false);
        areaTrazabilidad.setFont(Font.font("Monospaced", 13));
        areaTrazabilidad.setPromptText("Los resultados de trazabilidad aparecerán aquí...");

        VBox contenido = new VBox(15, lbl, filaBusqueda, areaTrazabilidad);
        contenido.setPadding(new Insets(20));
        VBox.setVgrow(areaTrazabilidad, Priority.ALWAYS);

        tab.setContent(contenido);
        return tab;
    }

    private void buscarTrazabilidad() {
        String serial = txtSerialBusqueda.getText().trim();
        if (serial.isEmpty()) { mostrarAdvertencia("Ingresa un serial para buscar."); return; }

        areaTrazabilidad.setText("Buscando...");
        CompletableFuture.runAsync(() -> {
            try {
                java.util.Map<String, Object> resultado = ApiServicio.trazabilidadSerial(serial);
                StringBuilder sb = new StringBuilder();
                sb.append("═══════════════════════════════════════════\n");
                sb.append("  TRAZABILIDAD DEL SERIAL: ").append(serial).append("\n");
                sb.append("═══════════════════════════════════════════\n\n");
                resultado.forEach((clave, valor) ->
                    sb.append(String.format("  %-22s: %s%n", formatearClave(clave), valor))
                );
                Platform.runLater(() -> areaTrazabilidad.setText(sb.toString()));
            } catch (Exception ex) {
                Platform.runLater(() -> areaTrazabilidad.setText("❌ Serial no encontrado o error: " + ex.getMessage()));
            }
        });
    }

    // ──────────────────────────────────────────
    // UTILIDADES UI
    // ──────────────────────────────────────────

    private <T> void agregarColumna(TableView<T> tabla, String titulo, String propiedad, double ancho) {
        TableColumn<T, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        tabla.getColumns().add(col);
    }

    private Button boton(String texto, String color) {
        Button btn = new Button(texto);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                     "-fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 12;");
        btn.setPrefHeight(34);
        return btn;
    }

    private String formatearClave(String clave) {
        return clave.replaceAll("([A-Z])", " $1")
                    .replace("_", " ")
                    .trim();
    }

    private void mostrarInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle("Error"); a.setHeaderText(null); a.showAndWait();
    }

    private void mostrarAdvertencia(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }
}
