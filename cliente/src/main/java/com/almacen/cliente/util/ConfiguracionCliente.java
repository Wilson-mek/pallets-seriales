package com.almacen.cliente.util;

import java.util.prefs.Preferences;

/**
 * Configuración del cliente: URL del servidor y preferencias de usuario.
 * La URL del servidor puede ser cambiada en tiempo de ejecución.
 */
public class ConfiguracionCliente {

    private static final String CLAVE_URL_SERVIDOR = "url_servidor";
    private static final String CLAVE_USUARIO = "usuario_actual";
    private static final String CLAVE_MODO = "modo_app"; // SUPERVISOR o AUXILIAR
    private static final String URL_SERVIDOR_DEFAULT = "http://192.168.1.100:8080";

    private static final Preferences preferencias = Preferences.userNodeForPackage(ConfiguracionCliente.class);

    private ConfiguracionCliente() {}

    public static String getUrlServidor() {
        return preferencias.get(CLAVE_URL_SERVIDOR, URL_SERVIDOR_DEFAULT);
    }

    public static void setUrlServidor(String url) {
        preferencias.put(CLAVE_URL_SERVIDOR, url);
    }

    public static String getUsuarioActual() {
        return preferencias.get(CLAVE_USUARIO, "");
    }

    public static void setUsuarioActual(String usuario) {
        preferencias.put(CLAVE_USUARIO, usuario);
    }

    public static String getModoApp() {
        return preferencias.get(CLAVE_MODO, "SUPERVISOR");
    }

    public static void setModoApp(String modo) {
        preferencias.put(CLAVE_MODO, modo);
    }

    public static boolean esModoSupervisor() {
        return "SUPERVISOR".equalsIgnoreCase(getModoApp());
    }
}
