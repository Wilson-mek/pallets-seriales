package com.almacen.cliente;

import com.almacen.cliente.vista.auxiliar.VentanaAuxiliar;
import com.almacen.cliente.vista.comun.VentanaLogin;
import com.almacen.cliente.vista.supervisor.VentanaSupervisor;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Punto de entrada de la aplicación cliente JavaFX.
 * Muestra el login y redirige según el rol seleccionado.
 *
 * Para ejecutar: mvn javafx:run
 */
public class AplicacionCliente extends Application {

    @Override
    public void start(Stage escenarioPrincipal) {
        escenarioPrincipal.setTitle("Sistema de Pallets - Paneles Solares");

        VentanaLogin login = new VentanaLogin(
            escenarioPrincipal,
            // Al entrar como Supervisor
            () -> {
                VentanaSupervisor supervisor = new VentanaSupervisor(escenarioPrincipal);
                escenarioPrincipal.setScene(supervisor.construirEscena());
                escenarioPrincipal.setTitle("Sistema de Pallets — Supervisor");
                escenarioPrincipal.setMaximized(true);
            },
            // Al entrar como Auxiliar
            () -> {
                VentanaAuxiliar auxiliar = new VentanaAuxiliar(escenarioPrincipal);
                escenarioPrincipal.setScene(auxiliar.construirEscena());
                escenarioPrincipal.setTitle("Sistema de Pallets — Auxiliar (PDA)");
                escenarioPrincipal.setWidth(480);
                escenarioPrincipal.setHeight(800);
                escenarioPrincipal.setResizable(false);
            }
        );

        escenarioPrincipal.setScene(login.construirEscena());
        escenarioPrincipal.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
