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
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Ventana para que el auxiliar registre un pallet con sus seriales en un ingreso.
 * Valida cada serial en tiempo real al presionar Enter o el botón Agregar.
 * Optimizada para pantallas pequeñas de PDA.
 */
public class VentanaRegistrarPallet {

    private final Stage padre;
    private final Modelos.Ingreso ingreso;
    private final Runnable alGuardar;

    private Stage ventana;
    private TextField txtCodigoPallet;
    private ComboBox<Modelos.Referencia> cmbReferencia;
    private TextField txtSerial;
    private ListView<String> listaSeriales;
    private Label lblContador;
    private Label lblValidacionSerial;
    private Button btnAgregarSerial;
    private Button btnGuardarPallet;

    private final List<String> seriales = new ArrayList<>();

    public VentanaRegistrarPallet(Stage padre, Modelos.Ingreso ingreso, Runnable alGuardar) {
        this.padre = padre;
        this.ingreso = ingreso;
        this.alGuardar = alGuardar;
    }

    public void mostrar() {
        ventana = new Stage();
        ventana.initOwner(padre);
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle("Registrar Pallet — " + ingreso.getNumeroIngreso());

        // Encabezado
        Label lblIngreso = new Label("Ingreso: " + ingreso.getNumeroIngreso() + "  |  " + ingreso.getCliente());
        lblIngreso.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        lblIngreso.setWrapText(true);

        // Código de pallet
        Label lblPallet = new Label("Código del Pallet:");
        lblPallet.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        txtCodigoPallet = new TextField();
        txtCodigoPallet.setPromptText("Escanea o digita el ID del pallet");
        txtCodigoPallet.setPrefHeight(44);
        txtCodigoPallet.setFont(Font.font("Arial", 14));

        // Referencia del panel
        Label lblRef = new Label("Referencia del Panel:");
        lblRef.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        cmbReferencia = new ComboBox<>();
        cmbReferencia.setPrefWidth(440);
        cmbReferencia.setPrefHeight(44);

        // Cargar referencias disponibles
        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Referencia> refs = ApiServicio.listarReferencias();
                Platform.runLater(() -> cmbReferencia.getItems().setAll(refs));
            } catch (Exception ignored) {}
        });

        // Serial individual
        Label lblSerial = new Label("Agregar Serial:");
        lblSerial.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        txtSerial = new TextField();
        txtSerial.setPromptText("Escanea o digita el serial del panel");
        txtSerial.setPrefHeight(44);
        txtSerial.setFont(Font.font("Arial", 14));

        lblValidacionSerial = new Label("");
        lblValidacionSerial.setFont(Font.font("Arial", 12));
        lblValidacionSerial.setWrapText(true);

        btnAgregarSerial = new Button("✚ Agregar");
        btnAgregarSerial.setPrefHeight(44);
        btnAgregarSerial.setPrefWidth(110);
        btnAgregarSerial.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        btnAgregarSerial.setStyle("-fx-background-color: #1565C0; -fx-text-fill: white; -fx-background-radius: 8;");

        // Validación en tiempo real al escribir
        txtSerial.textProperty().addListener((obs, ant, nuevo) -> {
            lblValidacionSerial.setText("");
            lblValidacionSerial.setTextFill(Color.GRAY);
        });

        // Agregar serial al presionar Enter
        txtSerial.setOnAction(e -> agregarSerial());
        btnAgregarSerial.setOnAction(e -> agregarSerial());

        HBox filaSerial = new HBox(8, txtSerial, btnAgregarSerial);
        HBox.setHgrow(txtSerial, Priority.ALWAYS);

        // Lista de seriales agregados
        lblContador = new Label("Seriales: 0 / 33-36 requeridos");
        lblContador.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        lblContador.setTextFill(Color.GRAY);

        listaSeriales = new ListView<>();
        listaSeriales.setPrefHeight(180);
        listaSeriales.setStyle("-fx-font-size: 12;");

        // Botón eliminar serial seleccionado
        Button btnEliminarSerial = new Button("🗑 Eliminar seleccionado");
        btnEliminarSerial.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-background-radius: 6;");
        btnEliminarSerial.setOnAction(e -> {
            String sel = listaSeriales.getSelectionModel().getSelectedItem();
            if (sel != null) {
                seriales.remove(sel);
                listaSeriales.getItems().remove(sel);
                actualizarContador();
            }
        });

        // Botones finales
        btnGuardarPallet = new Button("💾  Guardar Pallet");
        btnGuardarPallet.setPrefWidth(220);
        btnGuardarPallet.setPrefHeight(52);
        btnGuardarPallet.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        btnGuardarPallet.setStyle("-fx-background-color: #2E7D32; -fx-text-fill: white; -fx-background-radius: 10;");
        btnGuardarPallet.setOnAction(e -> guardarPallet());

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setPrefHeight(44);
        btnCancelar.setOnAction(e -> ventana.close());

        HBox botonesFinales = new HBox(10, btnGuardarPallet, btnCancelar);
        botonesFinales.setAlignment(Pos.CENTER);

        // Layout
        VBox contenido = new VBox(10,
            lblIngreso,
            new Separator(),
            lblPallet, txtCodigoPallet,
            lblRef, cmbReferencia,
            new Separator(),
            lblSerial,
            filaSerial,
            lblValidacionSerial,
            lblContador,
            listaSeriales,
            btnEliminarSerial,
            new Separator(),
            botonesFinales
        );
        contenido.setPadding(new Insets(16));
        contenido.setAlignment(Pos.TOP_LEFT);

        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);

        ventana.setScene(new Scene(scroll, 480, 760));
        ventana.showAndWait();
    }

    private void agregarSerial() {
        String serial = txtSerial.getText().trim().toUpperCase();
        if (serial.isEmpty()) return;

        if (seriales.contains(serial)) {
            lblValidacionSerial.setText("⚠ Este serial ya fue agregado en esta sesión.");
            lblValidacionSerial.setTextFill(Color.ORANGE);
            return;
        }

        if (seriales.size() >= 36) {
            lblValidacionSerial.setText("⚠ Ya tienes 36 seriales (máximo permitido).");
            lblValidacionSerial.setTextFill(Color.RED);
            return;
        }

        // Bloquear UI mientras valida
        btnAgregarSerial.setDisable(true);
        lblValidacionSerial.setText("Validando...");
        lblValidacionSerial.setTextFill(Color.GRAY);

        CompletableFuture.runAsync(() -> {
            try {
                Modelos.ValidacionSerial resultado = ApiServicio.validarSerial(serial);
                Platform.runLater(() -> {
                    btnAgregarSerial.setDisable(false);
                    if (resultado.isDisponible()) {
                        seriales.add(serial);
                        listaSeriales.getItems().add(serial);
                        txtSerial.clear();
                        actualizarContador();
                        lblValidacionSerial.setText("✅ Serial válido y agregado.");
                        lblValidacionSerial.setTextFill(Color.GREEN);
                        txtSerial.requestFocus();
                    } else {
                        lblValidacionSerial.setText("❌ " + resultado.getMensaje());
                        lblValidacionSerial.setTextFill(Color.RED);
                        txtSerial.selectAll();
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    btnAgregarSerial.setDisable(false);
                    lblValidacionSerial.setText("❌ Error al validar: " + ex.getMessage());
                    lblValidacionSerial.setTextFill(Color.RED);
                });
            }
        });
    }

    private void actualizarContador() {
        int total = seriales.size();
        String color;
        if (total >= 33 && total <= 36) color = "-fx-text-fill: #2E7D32;";
        else if (total > 36) color = "-fx-text-fill: #c62828;";
        else color = "-fx-text-fill: #E65100;";

        lblContador.setText("Seriales: " + total + " / 33-36 requeridos");
        lblContador.setStyle(color + " -fx-font-weight: bold;");
    }

    private void guardarPallet() {
        String codigoPallet = txtCodigoPallet.getText().trim();
        if (codigoPallet.isEmpty()) {
            mostrarError("Ingresa el código del pallet.");
            txtCodigoPallet.requestFocus();
            return;
        }
        if (cmbReferencia.getValue() == null) {
            mostrarError("Selecciona la referencia del panel.");
            return;
        }
        if (seriales.size() < 33 || seriales.size() > 36) {
            mostrarError("El pallet debe tener entre 33 y 36 seriales.\nActualmente tienes: " + seriales.size());
            return;
        }

        btnGuardarPallet.setDisable(true);
        btnGuardarPallet.setText("Guardando...");

        CompletableFuture.runAsync(() -> {
            try {
                ApiServicio.registrarPallet(
                    ingreso.getId(),
                    codigoPallet,
                    cmbReferencia.getValue().getId(),
                    new ArrayList<>(seriales),
                    ConfiguracionCliente.getUsuarioActual()
                );
                Platform.runLater(() -> {
                    mostrarInfo("✅ Pallet " + codigoPallet + " registrado con " + seriales.size() + " paneles.");
                    ventana.close();
                    alGuardar.run();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    btnGuardarPallet.setDisable(false);
                    btnGuardarPallet.setText("💾  Guardar Pallet");
                    mostrarError("Error al guardar: " + ex.getMessage());
                });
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
