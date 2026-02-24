package com.almacen.cliente.vista.supervisor;

import com.almacen.cliente.modelo.Modelos;
import com.almacen.cliente.servicio.ApiServicio;
import javafx.application.Platform;
import javafx.geometry.Insets;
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

/**
 * Diálogo que muestra los pallets registrados en un ingreso específico.
 */
public class DialogoPalletsIngreso {

    private final Stage padre;
    private final Modelos.Ingreso ingreso;

    public DialogoPalletsIngreso(Stage padre, Modelos.Ingreso ingreso) {
        this.padre = padre;
        this.ingreso = ingreso;
    }

    public void mostrar() {
        Stage dialogo = new Stage();
        dialogo.initOwner(padre);
        dialogo.initModality(Modality.WINDOW_MODAL);
        dialogo.setTitle("Pallets del Ingreso: " + ingreso.getNumeroIngreso());

        Label titulo = new Label("Ingreso: " + ingreso.getNumeroIngreso() + "  |  Cliente: " + ingreso.getCliente());
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        TableView<Modelos.Pallet> tabla = new TableView<>();
        agregarCol(tabla, "Código Pallet", "codigoPallet", 160);
        agregarCol(tabla, "Referencia", "referenciaCodigo", 160);
        agregarCol(tabla, "Descripción", "referenciaDescripcion", 260);
        agregarCol(tabla, "Paneles", "cantidadPaneles", 80);
        agregarCol(tabla, "Registrado por", "registradoPor", 130);

        Label lblTotal = new Label("Cargando...");

        // Ver seriales al seleccionar
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, ant, nuevo) -> {
            if (nuevo != null && nuevo.getSeriales() != null) {
                StringBuilder sb = new StringBuilder("Seriales del pallet " + nuevo.getCodigoPallet() + ":\n");
                nuevo.getSeriales().forEach(s -> sb.append("  • ").append(s).append("\n"));
                Alert alerta = new Alert(Alert.AlertType.INFORMATION, sb.toString(), ButtonType.OK);
                alerta.setTitle("Seriales");
                alerta.setHeaderText(null);
                alerta.showAndWait();
            }
        });

        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Pallet> pallets = ApiServicio.listarPalletsDeIngreso(ingreso.getId());
                int totalPaneles = pallets.stream().mapToInt(Modelos.Pallet::getCantidadPaneles).sum();
                Platform.runLater(() -> {
                    tabla.getItems().setAll(pallets);
                    lblTotal.setText(pallets.size() + " pallets | " + totalPaneles + " paneles en total");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> lblTotal.setText("Error: " + ex.getMessage()));
            }
        });

        Button btnCerrar = new Button("Cerrar");
        btnCerrar.setOnAction(e -> dialogo.close());

        VBox contenido = new VBox(10, titulo, tabla, lblTotal, btnCerrar);
        contenido.setPadding(new Insets(20));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        dialogo.setScene(new Scene(contenido, 820, 500));
        dialogo.showAndWait();
    }

    private <T> void agregarCol(TableView<T> tabla, String titulo, String propiedad, double ancho) {
        TableColumn<T, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        tabla.getColumns().add(col);
    }
}
