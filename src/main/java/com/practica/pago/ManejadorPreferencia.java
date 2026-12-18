package com.practica.pago;

import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.preference.Preference;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

// Atender POST /crear-preferencia y devolver la URL de pago como texto
public class ManejadorPreferencia implements HttpHandler {

    // Crear la preferencia y responder con su URL, o con un mensaje si algo falla
    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        // Rechazar los pedidos que no sean POST
        if (!intercambio.getRequestMethod().equals("POST")) {
            intercambio.getResponseHeaders().set("Allow", "POST");
            intercambio.sendResponseHeaders(405, -1);
            intercambio.close();
            return;
        }
        // Avisar al navegador que la respuesta es texto simple
        intercambio.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        // Guardar los bytes que se envían al navegador (URL de pago o mensaje de error)
        byte[] contenido;
        // Pedir la preferencia a Mercado Pago y controlar los posibles errores
        try {
            // Guardar la orden de cobro creada por Mercado Pago
            Preference preferencia = new ServicioPago().crearPreferencia();
            contenido = preferencia.getInitPoint().getBytes(StandardCharsets.UTF_8);
            intercambio.sendResponseHeaders(200, contenido.length);
        } catch (IllegalStateException error) {
            // Informar que falta cargar el token
            System.err.println(error.getMessage());
            contenido = error.getMessage().getBytes(StandardCharsets.UTF_8);
            intercambio.sendResponseHeaders(500, contenido.length);
        } catch (MPApiException error) {
            // Registrar por consola el motivo del rechazo de Mercado Pago
            System.err.println("Mercado Pago respondió " + error.getStatusCode()
                    + ": " + error.getApiResponse().getContent());
            contenido = "Mercado Pago rechazó el pedido. Revisá la consola del servidor."
                    .getBytes(StandardCharsets.UTF_8);
            intercambio.sendResponseHeaders(502, contenido.length);
        } catch (MPException error) {
            // Registrar por consola el problema de comunicación
            System.err.println("No se pudo conectar con Mercado Pago: " + error.getMessage());
            contenido = "No se pudo conectar con Mercado Pago.".getBytes(StandardCharsets.UTF_8);
            intercambio.sendResponseHeaders(502, contenido.length);
        }
        // Escribir la respuesta y cerrar la conversación con el navegador
        intercambio.getResponseBody().write(contenido);
        intercambio.close();
    }
}
