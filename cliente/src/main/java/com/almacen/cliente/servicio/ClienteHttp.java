package com.almacen.cliente.servicio;

import com.almacen.cliente.util.ConfiguracionCliente;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Servicio HTTP genérico para comunicarse con la API REST del servidor.
 * Usa java.net.http.HttpClient (incluido desde Java 11).
 */
public class ClienteHttp {

    private static final ObjectMapper mapeador;
    private static final HttpClient clienteHttp;

    static {
        mapeador = new ObjectMapper();
        mapeador.registerModule(new JavaTimeModule());
        mapeador.configure(
            com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false
        );

        clienteHttp = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    }

    private ClienteHttp() {}

    /** Realiza un GET y deserializa la respuesta al tipo indicado */
    public static <T> T get(String ruta, TypeReference<T> tipo) throws Exception {
        HttpRequest peticion = HttpRequest.newBuilder()
            .uri(URI.create(ConfiguracionCliente.getUrlServidor() + ruta))
            .timeout(Duration.ofSeconds(15))
            .header("Content-Type", "application/json")
            .GET()
            .build();

        HttpResponse<String> respuesta = clienteHttp.send(peticion, HttpResponse.BodyHandlers.ofString());
        verificarRespuesta(respuesta);
        return mapeador.readValue(respuesta.body(), tipo);
    }

    /** Realiza un POST con cuerpo JSON y deserializa la respuesta */
    public static <T> T post(String ruta, Object cuerpo, TypeReference<T> tipo) throws Exception {
        String json = mapeador.writeValueAsString(cuerpo);

        HttpRequest peticion = HttpRequest.newBuilder()
            .uri(URI.create(ConfiguracionCliente.getUrlServidor() + ruta))
            .timeout(Duration.ofSeconds(15))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> respuesta = clienteHttp.send(peticion, HttpResponse.BodyHandlers.ofString());
        verificarRespuesta(respuesta);
        return mapeador.readValue(respuesta.body(), tipo);
    }

    /** Realiza un PUT con cuerpo JSON y deserializa la respuesta */
    public static <T> T put(String ruta, Object cuerpo, TypeReference<T> tipo) throws Exception {
        String json = mapeador.writeValueAsString(cuerpo);

        HttpRequest peticion = HttpRequest.newBuilder()
            .uri(URI.create(ConfiguracionCliente.getUrlServidor() + ruta))
            .timeout(Duration.ofSeconds(15))
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> respuesta = clienteHttp.send(peticion, HttpResponse.BodyHandlers.ofString());
        verificarRespuesta(respuesta);
        return mapeador.readValue(respuesta.body(), tipo);
    }

    /** Descarga bytes (para Excel) */
    public static byte[] getBytes(String ruta) throws Exception {
        HttpRequest peticion = HttpRequest.newBuilder()
            .uri(URI.create(ConfiguracionCliente.getUrlServidor() + ruta))
            .timeout(Duration.ofSeconds(30))
            .GET()
            .build();

        HttpResponse<byte[]> respuesta = clienteHttp.send(peticion, HttpResponse.BodyHandlers.ofByteArray());
        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            throw new RuntimeException("Error del servidor: " + respuesta.statusCode());
        }
        return respuesta.body();
    }

    private static void verificarRespuesta(HttpResponse<String> respuesta) throws Exception {
        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            // Intentar extraer mensaje del JSON de error
            try {
                var nodo = new ObjectMapper().readTree(respuesta.body());
                String mensaje = nodo.has("mensaje") ? nodo.get("mensaje").asText()
                    : respuesta.body();
                throw new RuntimeException(mensaje);
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException("Error del servidor [" + respuesta.statusCode() + "]: " + respuesta.body());
            }
        }
    }
}
