package com.almacen.pallets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del servidor del sistema de gestión de pallets de paneles solares.
 *
 * Para iniciar: mvn spring-boot:run
 * El servidor escucha en http://0.0.0.0:8080
 */
@SpringBootApplication
public class ServidorPalletsAplicacion {

    public static void main(String[] args) {
        SpringApplication.run(ServidorPalletsAplicacion.class, args);
    }
}
