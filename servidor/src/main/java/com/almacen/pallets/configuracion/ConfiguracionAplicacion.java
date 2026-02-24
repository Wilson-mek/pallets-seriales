package com.almacen.pallets.configuracion;

import com.almacen.pallets.modelo.Cliente;
import com.almacen.pallets.repositorio.ClienteRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración de CORS para permitir peticiones desde clientes JavaFX en red local.
 * También carga datos iniciales necesarios para el sistema.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class ConfiguracionAplicacion implements WebMvcConfigurer, CommandLineRunner {

    private final ClienteRepositorio clienteRepositorio;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOriginPatterns("*")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .maxAge(3600);
    }

    /**
     * Carga los datos iniciales al arrancar el servidor si no existen.
     */
    @Override
    public void run(String... args) {
        cargarClientesIniciales();
    }

    private void cargarClientesIniciales() {
        if (clienteRepositorio.count() == 0) {
            log.info("Cargando clientes iniciales...");
            clienteRepositorio.save(new Cliente("SUNHOUZ", "Cliente SUNHOUZ - Paneles Solares"));
            clienteRepositorio.save(new Cliente("AMARANZERO", "Cliente AMARANZERO - Paneles Solares"));
            log.info("Clientes SUNHOUZ y AMARANZERO creados correctamente.");
        }
    }
}
