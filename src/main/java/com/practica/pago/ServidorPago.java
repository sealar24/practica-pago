package com.practica.pago;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

// Configurar y levantar el servidor HTTP que atiende la tienda de práctica
public class ServidorPago {

    // Guardar el puerto donde escucha el servidor (http://localhost:8080)
    private static final int PUERTO = 8080;

    // Crear el servidor, registrar sus rutas y ponerlo a escuchar
    public void iniciar() throws IOException {
        // Guardar el servidor HTTP que trae el JDK, atado al puerto elegido
        HttpServer servidorHttp = HttpServer.create(new InetSocketAddress(PUERTO), 0);
        // Registrar el manejador que entrega la página y el CSS
        servidorHttp.createContext("/", new ManejadorEstatico());
        // Registrar el manejador que crea la orden de cobro en Mercado Pago
        servidorHttp.createContext("/crear-preferencia", new ManejadorPreferencia());
        // Registrar el manejador que muestra el resultado del pago
        servidorHttp.createContext("/retorno", new ManejadorRetorno());
        // Arrancar el servidor para que empiece a recibir pedidos
        servidorHttp.start();
        // Avisar por consola en qué dirección quedó disponible
        System.out.println("Servidor iniciado en http://localhost:" + PUERTO);
    }
}
