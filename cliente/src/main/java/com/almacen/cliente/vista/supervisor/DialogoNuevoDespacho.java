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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Diálogo para crear un nuevo despacho (supervisor asigna pallets).
 */
public class DialogoNuevoDespacho {

    private final Stage padre;
    private final Runnable alGuardar;
    private Stage dialogo;

    public DialogoNuevoDespacho(Stage padre, Runnable alGuardar) {
        this.padre = padre;
        this.alGuardar = alGuardar;
    }

    public void mostrar() {
        dialogo = new Stage();
        dialogo.initOwner(padre);
        dialogo.initModality(Modality.WINDOW_MODAL);
        dialogo.setTitle("Nuevo Despacho");

        Label titulo = new Label("Crear Nuevo Despacho");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        TextField txtNumero = new TextField();
        txtNumero.setPromptText("Ej: DES-2024-001");
        txtNumero.setPrefHeight(36);

        ComboBox<Modelos.Cliente> cmbCliente = new ComboBox<>();
        cmbCliente.setPrefWidth(300);

        TextArea txtObs = new TextArea();
        txtObs.setPrefRowCount(2);

        // Tabla de pallets disponibles para asignar
        Label lblPallets = new Label("Selecciona los pallets a despachar (Ctrl+Click para múltiples):");
        lblPallets.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        TableView<Modelos.InventarioPallet> tablaPallets = new TableView<>();
        tablaPallets.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        agregarCol(tablaPallets, "Código Pallet", "codigoPallet", 150);
        agregarCol(tablaPallets, "Referencia", "referenciaCodigo", 150);
        agregarCol(tablaPallets, "Paneles", "cantidadPaneles", 80);
        agregarCol(tablaPallets, "Ingreso", "numeroIngreso", 130);
        tablaPallets.setPrefHeight(200);

        Button btnCargarPallets = new Button("🔄 Cargar Stock Disponible");
        btnCargarPallets.setOnAction(e -> cargarPalletsDisponibles(tablaPallets, cmbCliente));

        // Cargar clientes
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Cliente> clientes = ApiServicio.listarClientes();
                Platform.runLater(() -> {
                    cmbCliente.getItems().setAll(clientes);
                    cargarPalletsDisponibles(tablaPallets, cmbCliente);
                });
            } catch (Exception ignored) {}
        });

        Button btnGuardar = new Button("💾 Crear Despacho");
        btnGuardar.setStyle("-fx-background-color: #1565C0; -fx-text-fill: white; -fx-background-radius: 6;");
        Button btnCancelar = new Button("Cancelar");

        HBox botones = new HBox(10, btnGuardar, btnCancelar);
        botones.setAlignment(Pos.CENTER_RIGHT);

        btnCancelar.setOnAction(e -> dialogo.close());
        btnGuardar.setOnAction(e -> {
            if (txtNumero.getText().trim().isEmpty()) { mostrarError("Ingresa el número de despacho."); return; }
            if (cmbCliente.getValue() == null) { mostrarError("Selecciona un cliente."); return; }
            List<Modelos.InventarioPallet> seleccionados = tablaPallets.getSelectionModel().getSelectedItems();
            if (seleccionados.isEmpty()) { mostrarError("Selecciona al menos un pallet."); return; }

            List<Long> palletIds = seleccionados.stream()
                .map(Modelos.InventarioPallet::getPalletId)
                .collect(Collectors.toList());

            CompletableFuture.runAsync(() -> {
                try {
                    ApiServicio.crearDespacho(
                        txtNumero.getText().trim(),
                        cmbCliente.getValue().getId(),
                        palletIds,
                        txtObs.getText().trim(),
                        ConfiguracionCliente.getUsuarioActual()
                    );
                    Platform.runLater(() -> {
                        mostrarInfo("Despacho creado. Los auxiliares pueden iniciar el picking.");
                        dialogo.close();
                        alGuardar.run();
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> mostrarError("Error: " + ex.getMessage()));
                }
            });
        });

        VBox contenido = new VBox(10,
            titulo,
            new Label("N° Despacho *"), txtNumero,
            new Label("Cliente *"), cmbCliente,
            new Label("Observaciones"), txtObs,
            lblPallets, btnCargarPallets, tablaPallets,
            botones
        );
        contenido.setPadding(new Insets(20));

        dialogo.setScene(new Scene(contenido, 560, 620));
        dialogo.showAndWait();
    }

    private void cargarPalletsDisponibles(TableView<Modelos.InventarioPallet> tabla,
                                           ComboBox<Modelos.Cliente> cmbCliente) {
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.InventarioPallet> stock = ApiServicio.consultarInventario();
                Platform.runLater(() -> tabla.getItems().setAll(stock));
            } catch (Exception ex) {
                Platform.runLater(() -> mostrarError("Error al cargar stock: " + ex.getMessage()));
            }
        });
    }

    private <T> void agregarCol(TableView<T> tabla, String titulo, String propiedad, double ancho) {
        TableColumn<T, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        tabla.getColumns().add(col);
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }

    private void mostrarInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
