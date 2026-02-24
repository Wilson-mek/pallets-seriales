package com.almacen.cliente.vista.comun;

import com.almacen.cliente.util.ConfiguracionCliente;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Pantalla de inicio: selección de modo (Supervisor/Auxiliar) y nombre de usuario.
 */
public class VentanaLogin {

    private final Stage escenario;
    private final Runnable alIniciarSupervisor;
    private final Runnable alIniciarAuxiliar;

    public VentanaLogin(Stage escenario, Runnable alIniciarSupervisor, Runnable alIniciarAuxiliar) {
        this.escenario = escenario;
        this.alIniciarSupervisor = alIniciarSupervisor;
        this.alIniciarAuxiliar = alIniciarAuxiliar;
    }

    public Scene construirEscena() {
        // Título
        Label titulo = new Label("Sistema de Pallets");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titulo.setTextFill(Color.WHITE);

        Label subtitulo = new Label("Paneles Solares - Almacén");
        subtitulo.setFont(Font.font("Arial", 14));
        subtitulo.setTextFill(Color.LIGHTGRAY);

        VBox encabezado = new VBox(5, titulo, subtitulo);
        encabezado.setAlignment(Pos.CENTER);
        encabezado.setPadding(new Insets(30, 0, 20, 0));

        // Formulario
        Label lblUsuario = new Label("Nombre de usuario:");
        lblUsuario.setTextFill(Color.WHITE);
        lblUsuario.setFont(Font.font("Arial", 13));

        TextField txtUsuario = new TextField(ConfiguracionCliente.getUsuarioActual());
        txtUsuario.setPromptText("Ingresa tu nombre");
        txtUsuario.setPrefHeight(40);
        txtUsuario.setFont(Font.font("Arial", 14));
        txtUsuario.setStyle("-fx-background-radius: 8; -fx-padding: 8;");

        // URL del servidor
        Label lblServidor = new Label("URL del servidor:");
        lblServidor.setTextFill(Color.WHITE);
        lblServidor.setFont(Font.font("Arial", 13));

        TextField txtServidor = new TextField(ConfiguracionCliente.getUrlServidor());
        txtServidor.setPrefHeight(38);
        txtServidor.setFont(Font.font("Arial", 12));
        txtServidor.setStyle("-fx-background-radius: 8; -fx-padding: 6;");

        // Separador
        Separator separador = new Separator();
        separador.setPadding(new Insets(10, 0, 10, 0));

        Label lblModo = new Label("Selecciona tu modo de trabajo:");
        lblModo.setTextFill(Color.WHITE);
        lblModo.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        // Botones de modo
        Button btnSupervisor = new Button("🖥  Supervisor");
        btnSupervisor.setPrefWidth(220);
        btnSupervisor.setPrefHeight(55);
        btnSupervisor.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        btnSupervisor.setStyle(estiloBoton("#1565C0", "#1976D2"));

        Button btnAuxiliar = new Button("📱  Auxiliar (PDA)");
        btnAuxiliar.setPrefWidth(220);
        btnAuxiliar.setPrefHeight(55);
        btnAuxiliar.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        btnAuxiliar.setStyle(estiloBoton("#2E7D32", "#388E3C"));

        HBox botonesBox = new HBox(20, btnSupervisor, btnAuxiliar);
        botonesBox.setAlignment(Pos.CENTER);
        botonesBox.setPadding(new Insets(10, 0, 0, 0));

        // Acción botón Supervisor
        btnSupervisor.setOnAction(e -> {
            if (!validarEntrada(txtUsuario, txtServidor)) return;
            guardarConfiguracion(txtUsuario, txtServidor, "SUPERVISOR");
            alIniciarSupervisor.run();
        });

        // Acción botón Auxiliar
        btnAuxiliar.setOnAction(e -> {
            if (!validarEntrada(txtUsuario, txtServidor)) return;
            guardarConfiguracion(txtUsuario, txtServidor, "AUXILIAR");
            alIniciarAuxiliar.run();
        });

        // Layout principal
        VBox contenido = new VBox(12,
            encabezado,
            lblUsuario, txtUsuario,
            lblServidor, txtServidor,
            separador,
            lblModo,
            botonesBox
        );
        contenido.setAlignment(Pos.CENTER);
        contenido.setPadding(new Insets(30, 50, 40, 50));
        contenido.setMaxWidth(520);

        VBox raiz = new VBox(contenido);
        raiz.setAlignment(Pos.CENTER);
        raiz.setStyle("-fx-background-color: linear-gradient(to bottom, #1a237e, #283593);");
        raiz.setPrefSize(520, 480);

        return new Scene(raiz, 520, 480);
    }

    private boolean validarEntrada(TextField txtUsuario, TextField txtServidor) {
        if (txtUsuario.getText().trim().isEmpty()) {
            mostrarAlerta("El nombre de usuario es obligatorio.");
            txtUsuario.requestFocus();
            return false;
        }
        if (txtServidor.getText().trim().isEmpty()) {
            mostrarAlerta("La URL del servidor es obligatoria.");
            txtServidor.requestFocus();
            return false;
        }
        return true;
    }

    private void guardarConfiguracion(TextField txtUsuario, TextField txtServidor, String modo) {
        ConfiguracionCliente.setUsuarioActual(txtUsuario.getText().trim());
        ConfiguracionCliente.setUrlServidor(txtServidor.getText().trim());
        ConfiguracionCliente.setModoApp(modo);
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK);
        alerta.setTitle("Validación");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private String estiloBoton(String colorBase, String colorHover) {
        return "-fx-background-color: " + colorBase + "; " +
               "-fx-text-fill: white; " +
               "-fx-background-radius: 10; " +
               "-fx-cursor: hand;";
    }
}
