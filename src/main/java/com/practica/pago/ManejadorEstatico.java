package com.practica.pago;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

// Entregar al navegador los archivos de la carpeta web (index.html, estilos.css y pago.js)
public class ManejadorEstatico implements HttpHandler {

    // Guardar la carpeta, dentro de resources, donde están los archivos web
    private static final String CARPETA_WEB = "/web/";

    // Atender cada pedido del navegador y responder con el archivo solicitado
    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        // Guardar el archivo que pidió el navegador
        String ruta = intercambio.getRequestURI().getPath();
        // Mostrar index.html cuando se entra a la raíz del sitio
        if (ruta.equals("/")) {
            ruta = "/index.html";
        }
        // Abrir el archivo desde la carpeta web y cerrarlo al terminar
        try (InputStream recurso = getClass().getResourceAsStream(CARPETA_WEB + ruta.substring(1))) {
            // Responder 404 si el archivo no existe
            if (recurso == null) {
                // Guardar el mensaje de error que se envía al navegador
                byte[] contenido = "Archivo no encontrado".getBytes(StandardCharsets.UTF_8);
                intercambio.sendResponseHeaders(404, contenido.length);
                // Escribir la respuesta y cerrar la conversación con el navegador
                intercambio.getResponseBody().write(contenido);
                intercambio.close();
                return;
            }
            // Guardar los bytes del archivo encontrado
            byte[] contenido = recurso.readAllBytes();
            // Guardar el tipo de archivo para que el navegador lo interprete bien
            String tipoContenido = obtenerTipoContenido(ruta);
            intercambio.getResponseHeaders().set("Content-Type", tipoContenido);
            intercambio.sendResponseHeaders(200, contenido.length);
            // Escribir el archivo en la respuesta y cerrar la conversación con el navegador
            intercambio.getResponseBody().write(contenido);
            intercambio.close();
        }
    }

    // Devolver el tipo de contenido según la extensión del archivo
    private String obtenerTipoContenido(String ruta) {
        // Indicar que es una hoja de estilos
        if (ruta.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }
        // Indicar que es un archivo JavaScript
        if (ruta.endsWith(".js")) {
            return "text/javascript; charset=UTF-8";
        }
        // Indicar que es una página HTML (caso por defecto)
        return "text/html; charset=UTF-8";
    }
}
