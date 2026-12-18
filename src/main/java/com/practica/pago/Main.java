package com.practica.pago;

import java.io.IOException;

// Arrancar la aplicación de práctica de pagos con Mercado Pago
public class Main {

    // Iniciar el programa levantando el servidor de la tienda
    public static void main(String[] args) throws IOException {
        // Guardar el servidor que atiende la tienda de práctica
        ServidorPago servidor = new ServidorPago();
        // Prender el servidor para poder entrar desde el navegador
        servidor.iniciar();
    }
}
