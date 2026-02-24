package com.almacen.cliente.vista.supervisor;

import com.almacen.cliente.modelo.Modelos;
import com.almacen.cliente.servicio.ApiServicio;
import com.almacen.cliente.util.ConfiguracionCliente;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Diálogo para que el supervisor cree un nuevo ingreso.
 */
public class DialogoNuevoIngreso {

    private final Stage padre;
    private final Runnable alGuardar;
    private Stage dialogo;

    public DialogoNuevoIngreso(Stage padre, Runnable alGuardar) {
        this.padre = padre;
        this.alGuardar = alGuardar;
    }

    public void mostrar() {
        dialogo = new Stage();
        dialogo.initOwner(padre);
        dialogo.initModality(Modality.WINDOW_MODAL);
        dialogo.setTitle("Nuevo Ingreso");
        dialogo.setResizable(false);

        Label titulo = new Label("Crear Nuevo Ingreso");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Número de ingreso
        Label lblNumero = new Label("Número de Ingreso *");
        TextField txtNumero = new TextField();
        txtNumero.setPromptText("Ej: ING-2024-001");
        txtNumero.setPrefHeight(36);

        // Cliente
        Label lblCliente = new Label("Cliente *");
        ComboBox<Modelos.Cliente> cmbCliente = new ComboBox<>();
        cmbCliente.setPrefWidth(300);
        cmbCliente.setPrefHeight(36);

        // Observaciones
        Label lblObs = new Label("Observaciones");
        TextArea txtObs = new TextArea();
        txtObs.setPrefRowCount(3);
        txtObs.setWrapText(true);

        // Cargar clientes
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Cliente> clientes = ApiServicio.listarClientes();
                Platform.runLater(() -> cmbCliente.getItems().setAll(clientes));
            } catch (Exception ex) {
                Platform.runLater(() -> mostrarError("Error al cargar clientes: " + ex.getMessage()));
            }
        });

        // Botones
        Button btnGuardar = new Button("💾 Guardar");
        btnGuardar.setStyle("-fx-background-color: #1565C0; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
        btnGuardar.setPrefWidth(120);

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setPrefWidth(100);

        HBox botones = new HBox(10, btnGuardar, btnCancelar);
        botones.setAlignment(Pos.CENTER_RIGHT);

        btnCancelar.setOnAction(e -> dialogo.close());
        btnGuardar.setOnAction(e -> {
            if (!validar(txtNumero, cmbCliente)) return;
            guardar(txtNumero.getText().trim(), cmbCliente.getValue(), txtObs.getText().trim());
        });

        VBox contenido = new VBox(12,
            titulo,
            lblNumero, txtNumero,
            lblCliente, cmbCliente,
            lblObs, txtObs,
            botones
        );
        contenido.setPadding(new Insets(25));
        contenido.setPrefWidth(370);

        dialogo.setScene(new Scene(contenido));
        dialogo.showAndWait();
    }

    private boolean validar(TextField txtNumero, ComboBox<Modelos.Cliente> cmbCliente) {
        if (txtNumero.getText().trim().isEmpty()) {
            mostrarError("El número de ingreso es obligatorio."); return false;
        }
        if (cmbCliente.getValue() == null) {
            mostrarError("Selecciona un cliente."); return false;
        }
        return true;
    }

    private void guardar(String numero, Modelos.Cliente cliente, String obs) {
        CompletableFuture.runAsync(() -> {
            try {
                ApiServicio.crearIngreso(numero, cliente.getId(), obs, ConfiguracionCliente.getUsuarioActual());
                Platform.runLater(() -> {
                    mostrarInfo("Ingreso " + numero + " creado exitosamente.");
                    dialogo.close();
                    alGuardar.run();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> mostrarError("Error al crear ingreso: " + ex.getMessage()));
            }
        });
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }

    private void mostrarInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
