package com.practica.pago;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

// Atender /retorno y mostrar al comprador el resultado que informa Mercado Pago
public class ManejadorRetorno implements HttpHandler {

    // Guardar la ubicación, dentro de resources, de la página del resultado
    private static final String PLANTILLA_RETORNO = "/web/retorno.html";

    // Leer el resultado del pago y responder con la página completa
    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        // Guardar los datos que Mercado Pago agrega después del signo ?
        String consulta = intercambio.getRequestURI().getRawQuery();
        // Guardar el resultado del pago (solo informativo: la dirección se puede falsificar)
        String estado = obtenerParametro(consulta, "status");
        // Guardar el número de operación
        String numeroPago = obtenerParametro(consulta, "payment_id");
        // Aceptar solo dígitos para no insertar código ajeno en la página
        if (!numeroPago.matches("[0-9]+")) {
            numeroPago = "no disponible";
        }
        // Guardar el título que ve el comprador
        String titulo;
        // Guardar la explicación que ve el comprador
        String mensaje;
        // Elegir los textos según el resultado del pago
        switch (estado) {
            case "approved" -> {
                titulo = "¡Pago aprobado!";
                mensaje = "Mercado Pago informó que tu abono mensual fue pagado.";
            }
            case "pending", "in_process" -> {
                titulo = "Pago pendiente";
                mensaje = "Mercado Pago todavía está procesando tu pago.";
            }
            case "rejected" -> {
                titulo = "Pago rechazado";
                mensaje = "El pago no se pudo realizar. Podés intentarlo de nuevo.";
            }
            default -> {
                titulo = "Pago sin completar";
                mensaje = "No recibimos el resultado de un pago terminado.";
            }
        }
        // Abrir la página del resultado y cerrarla al terminar
        try (InputStream recurso = getClass().getResourceAsStream(PLANTILLA_RETORNO)) {
            // Cortar con un mensaje claro si falta la página
            if (recurso == null) {
                throw new IOException("No se encontró " + PLANTILLA_RETORNO);
            }
            // Guardar la página antes de completar sus espacios
            String plantilla = new String(recurso.readAllBytes(), StandardCharsets.UTF_8);
            // Guardar los bytes de la página con los datos del pago
            byte[] contenido = plantilla
                    .replace("{{titulo}}", titulo)
                    .replace("{{mensaje}}", mensaje)
                    .replace("{{numeroPago}}", numeroPago)
                    .getBytes(StandardCharsets.UTF_8);
            intercambio.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            intercambio.sendResponseHeaders(200, contenido.length);
            // Escribir la página en la respuesta
            intercambio.getResponseBody().write(contenido);
        } finally {
            // Cerrar la conversación con el navegador, incluso si algo falla
            intercambio.close();
        }
    }

    // Buscar un dato por su nombre y devolver texto vacío si no está
    private String obtenerParametro(String consulta, String nombre) {
        // Evitar el error cuando la dirección no trae datos
        if (consulta == null) {
            return "";
        }
        // Recorrer cada par nombre=valor de la dirección
        for (String parametro : consulta.split("&")) {
            // Devolver el valor cuando coincide el nombre
            if (parametro.startsWith(nombre + "=")) {
                return parametro.substring(nombre.length() + 1);
            }
        }
        return "";
    }
}
