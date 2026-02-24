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
 * Diálogo que muestra los pallets asignados a un despacho y su estado de confirmación.
 */
public class DialogoPalletsDespacho {

    private final Stage padre;
    private final Modelos.Despacho despacho;

    public DialogoPalletsDespacho(Stage padre, Modelos.Despacho despacho) {
        this.padre = padre;
        this.despacho = despacho;
    }

    public void mostrar() {
        Stage dialogo = new Stage();
        dialogo.initOwner(padre);
        dialogo.initModality(Modality.WINDOW_MODAL);
        dialogo.setTitle("Pallets del Despacho: " + despacho.getNumeroDespacho());

        Label titulo = new Label("Despacho: " + despacho.getNumeroDespacho() +
            "  |  Cliente: " + despacho.getCliente() +
            "  |  Estado: " + despacho.getEstado());
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        Label progreso = new Label(
            "Progreso: " + despacho.getTotalPalletsConfirmados() +
            " / " + despacho.getTotalPalletsAsignados() + " pallets confirmados"
        );
        progreso.setFont(Font.font("Arial", 12));

        TableView<Modelos.Pallet> tabla = new TableView<>();
        agregarCol(tabla, "Código Pallet", "codigoPallet", 160);
        agregarCol(tabla, "Referencia", "referenciaCodigo", 150);
        agregarCol(tabla, "Paneles", "cantidadPaneles", 80);
        agregarCol(tabla, "Registrado por", "registradoPor", 130);

        Label lblTotal = new Label("Cargando...");

        CompletableFuture.runAsync(() -> {
            try {
                List<Modelos.Pallet> pallets = ApiServicio.listarPalletsDeDespacho(despacho.getId());
                Platform.runLater(() -> {
                    tabla.getItems().setAll(pallets);
                    lblTotal.setText(pallets.size() + " pallets asignados");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> lblTotal.setText("Error: " + ex.getMessage()));
            }
        });

        Button btnCerrar = new Button("Cerrar");
        btnCerrar.setOnAction(e -> dialogo.close());

        VBox contenido = new VBox(10, titulo, progreso, tabla, lblTotal, btnCerrar);
        contenido.setPadding(new Insets(20));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        dialogo.setScene(new Scene(contenido, 580, 440));
        dialogo.showAndWait();
    }

    private <T> void agregarCol(TableView<T> tabla, String titulo, String propiedad, double ancho) {
        TableColumn<T, Object> col = new TableColumn<>(titulo);
        col.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        col.setPrefWidth(ancho);
        tabla.getColumns().add(col);
    }
}
