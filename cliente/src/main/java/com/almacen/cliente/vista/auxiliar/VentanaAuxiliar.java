package com.almacen.cliente.vista.auxiliar;

import com.almacen.cliente.modelo.Modelos;
import com.almacen.cliente.servicio.ApiServicio;
import com.almacen.cliente.util.ConfiguracionCliente;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Ventana del Auxiliar optimizada para PDA.
 * Botones grandes, texto grande, flujo simple con dos pestañas:
 * - Registro en Ingreso
 * - Picking de Despacho
 */
public class VentanaAuxiliar {

    private final Stage escenario;

    // Pestaña ingreso
    private ComboBox<Modelos.Ingreso> cmbIngreso;
    private Label lblInfoIngreso;

    // Pestaña despacho
    private ComboBox<Modelos.Despacho> cmbDespacho;
    private TableView<Modelos.Pallet> tablaPalletsDespacho;
    private Label lblInfoDespacho;

    public VentanaAuxiliar(Stage escenario) {
        this.escenario = escenario;
    }

    public Scene construirEscena() {
        // Barra superior
        Label lblTitulo = new Label("AUXILIAR — " + ConfiguracionCliente.getUsuarioActual());
        lblTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblTitulo.setTextFill(Color.WHITE);

        Button btnSalir = new Button("Salir");
        btnSalir.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-font-size: 14; -fx-background-radius: 6;");
        btnSalir.setOnAction(e -> escenario.close());

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox barraTop = new HBox(10, lblTitulo, espaciador, btnSalir);
        barraTop.setAlignment(Pos.CENTER_LEFT);
        barraTop.setPadding(new Insets(12, 15, 12, 15));
        barraTop.setStyle("-fx-background-color: #2E7D32;");

        // Pestañas
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
            construirPestanaIngreso(),
            construirPestanaDespacho()
        );

        VBox raiz = new VBox(barraTop, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        // Pantalla optimizada para PDA: 480x800
        Scene escena = new Scene(raiz, 480, 780);
        return escena;
    }

    // ──────────────────────────────────────────
    // PESTAÑA INGRESO (Registrar Pallets)
    // ──────────────────────────────────────────

    private Tab construirPestanaIngreso() {
        Tab tab = new Tab("📦 Registrar Pallet");

        // Selector de ingreso
        Label lblSelIngreso = new Label("Selecciona el ingreso:");
        lblSelIngreso.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        cmbIngreso = new ComboBox<>();
        cmbIngreso.setPrefWidth(440);
        cmbIngreso.setPrefHeight(44);

        Button btnRefIngreso = botonGrande("🔄", "#546E7A", 50);
        btnRefIngreso.setOnAction(e -> cargarIngresosAbiertos());

        HBox filaIngreso = new HBox(8, cmbIngreso, btnRefIngreso);

        lblInfoIngreso = new Label("Selecciona un ingreso para ver sus pallets");
        lblInfoIngreso.setFont(Font.font("Arial", 12));
        lblInfoIngreso.setTextFill(Color.GRAY);
        lblInfoIngreso.setWrapText(true);

        cmbIngreso.setOnAction(e -> actualizarInfoIngreso());

        // Botón para abrir formulario de registro
        Button btnRegistrarPallet = botonGrande("➕  Registrar Nuevo Pallet", "#1565C0", 440);
        btnRegistrarPallet.setOnAction(e -> {
            if (cmbIngreso.getValue() == null) {
                mostrarError("Selecciona un ingreso primero.");
                return;
            }
            new VentanaRegistrarPallet(escenario, cmbIngreso.getValue(), this::actualizarInfoIngreso).mostrar();
        });

        VBox contenido = new VBox(14,
            lblSelIngreso,
            filaIngreso,
            lblInfoIngreso,
            new Separator(),
            btnRegistrarPallet
        );
        contenido.setPadding(new Insets(18));
        contenido.setAlignment(Pos.TOP_LEFT);

        tab.setContent(contenido);
        cargarIngresosAbiertos();
        return tab;
    }

    private void cargarIngresosAbiertos() {
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Ingreso> lista = ApiServicio.listarIngresosAbiertos();
                Platform.runLater(() -> {
                    cmbIngreso.getItems().setAll(lista);
                    if (!lista.isEmpty()) cmbIngreso.getSelectionModel().selectFirst();
                    actualizarInfoIngreso();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> lblInfoIngreso.setText("Error al cargar: " + ex.getMessage()));
            }
        });
    }

    private void actualizarInfoIngreso() {
        Modelos.Ingreso ing = cmbIngreso.getValue();
        if (ing == null) return;
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Pallet> pallets = ApiServicio.listarPalletsDeIngreso(ing.getId());
                int totalPaneles = pallets.stream().mapToInt(Modelos.Pallet::getCantidadPaneles).sum();
                Platform.runLater(() ->
                    lblInfoIngreso.setText(
                        "Cliente: " + ing.getCliente() + "\n" +
                        "Pallets registrados: " + pallets.size() + "\n" +
                        "Paneles registrados: " + totalPaneles
                    )
                );
            } catch (Exception ignored) {}
        });
    }

    // ──────────────────────────────────────────
    // PESTAÑA DESPACHO (Picking)
    // ──────────────────────────────────────────

    private Tab construirPestanaDespacho() {
        Tab tab = new Tab("🚚 Picking");

        Label lblSel = new Label("Selecciona el despacho:");
        lblSel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        cmbDespacho = new ComboBox<>();
        cmbDespacho.setPrefWidth(390);
        cmbDespacho.setPrefHeight(44);

        Button btnRef = botonGrande("🔄", "#546E7A", 50);
        btnRef.setOnAction(e -> cargarDespachosActivos());

        HBox filaDes = new HBox(8, cmbDespacho, btnRef);

        lblInfoDespacho = new Label("Selecciona un despacho activo");
        lblInfoDespacho.setFont(Font.font("Arial", 12));
        lblInfoDespacho.setTextFill(Color.GRAY);

        // Tabla de pallets del despacho
        tablaPalletsDespacho = new TableView<>();
        TableColumn<Modelos.Pallet, String> colPallet = new TableColumn<>("Código Pallet");
        colPallet.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCodigoPallet()));
        colPallet.setPrefWidth(200);

        TableColumn<Modelos.Pallet, String> colRef = new TableColumn<>("Referencia");
        colRef.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getReferenciaCodigo()));
        colRef.setPrefWidth(140);

        TableColumn<Modelos.Pallet, String> colPan = new TableColumn<>("Paneles");
        colPan.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
            String.valueOf(c.getValue().getCantidadPaneles())));
        colPan.setPrefWidth(70);

        tablaPalletsDespacho.getColumns().addAll(colPallet, colRef, colPan);
        tablaPalletsDespacho.setPrefHeight(300);

        cmbDespacho.setOnAction(e -> cargarPalletsDespacho());

        Button btnConfirmar = botonGrande("✅  Confirmar Pallet Recogido", "#2E7D32", 440);
        btnConfirmar.setOnAction(e -> confirmarPalletSeleccionado());

        VBox contenido = new VBox(12,
            lblSel, filaDes, lblInfoDespacho,
            new Label("Pallets a recoger (selecciona y confirma):"),
            tablaPalletsDespacho,
            btnConfirmar
        );
        contenido.setPadding(new Insets(18));

        tab.setContent(contenido);
        cargarDespachosActivos();
        return tab;
    }

    private void cargarDespachosActivos() {
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Despacho> lista = ApiServicio.listarDespachosActivos();
                Platform.runLater(() -> {
                    cmbDespacho.getItems().setAll(lista);
                    if (!lista.isEmpty()) {
                        cmbDespacho.getSelectionModel().selectFirst();
                        cargarPalletsDespacho();
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> lblInfoDespacho.setText("Error: " + ex.getMessage()));
            }
        });
    }

    private void cargarPalletsDespacho() {
        Modelos.Despacho des = cmbDespacho.getValue();
        if (des == null) return;
        lblInfoDespacho.setText("Confirmados: " + des.getTotalPalletsConfirmados() +
            " / " + des.getTotalPalletsAsignados());
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Pallet> pallets = ApiServicio.listarPalletsDeDespacho(des.getId());
                Platform.runLater(() -> tablaPalletsDespacho.getItems().setAll(pallets));
            } catch (Exception ex) {
                Platform.runLater(() -> lblInfoDespacho.setText("Error: " + ex.getMessage()));
            }
        });
    }

    private void confirmarPalletSeleccionado() {
        Modelos.Despacho des = cmbDespacho.getValue();
        Modelos.Pallet pallet = tablaPalletsDespacho.getSelectionModel().getSelectedItem();
        if (des == null) { mostrarError("Selecciona un despacho."); return; }
        if (pallet == null) { mostrarError("Selecciona un pallet de la lista."); return; }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION,
            "¿Confirmas que recogiste el pallet:\n" + pallet.getCodigoPallet() + "?",
            ButtonType.YES, ButtonType.NO);
        conf.setHeaderText(null);
        conf.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                CompletableFuture.runAsync(() -> {
                    try {
                        Modelos.Despacho actualizado = ApiServicio.confirmarPallet(
                            des.getId(), pallet.getId(), ConfiguracionCliente.getUsuarioActual()
                        );
                        Platform.runLater(() -> {
                            mostrarInfo("✅ Pallet confirmado. " +
                                actualizado.getTotalPalletsConfirmados() + "/" +
                                actualizado.getTotalPalletsAsignados() + " completados.");
                            cargarDespachosActivos();
                        });
                    } catch (Exception ex) {
                        Platform.runLater(() -> mostrarError("Error: " + ex.getMessage()));
                    }
                });
            }
        });
    }

    // ──────────────────────────────────────────
    // UTILIDADES
    // ──────────────────────────────────────────

    private Button botonGrande(String texto, String color, double ancho) {
        Button btn = new Button(texto);
        btn.setPrefHeight(50);
        btn.setPrefWidth(ancho);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                     "-fx-background-radius: 10; -fx-cursor: hand;");
        return btn;
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }

    private void mostrarInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
