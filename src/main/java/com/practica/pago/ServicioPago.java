package com.practica.pago;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.preference.Preference;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

// Comunicarse con Mercado Pago para crear las órdenes de cobro
public class ServicioPago {

    // Guardar la ruta del archivo local con el token y la dirección pública (se busca en la carpeta desde la que se ejecuta)
    private static final Path ARCHIVO_CREDENCIALES = Path.of("credenciales.properties");

    // Guardar la parte final de la dirección a la que vuelve el comprador después de pagar
    private static final String RUTA_RETORNO = "/retorno";

    // Crear en Mercado Pago la preferencia del abono y devolver su respuesta
    public Preference crearPreferencia() throws MPException, MPApiException {
        // Guardar el token secreto que identifica a la cuenta que cobra
        String tokenAcceso = leerConfiguracion("MP_ACCESS_TOKEN");
        // Entregar el token al SDK para que firme los pedidos
        MercadoPagoConfig.setAccessToken(tokenAcceso);
        // Guardar la dirección completa de vuelta (la pública del túnel, sin barra final, más la ruta)
        String urlRetorno = leerConfiguracion("URL_PUBLICA").replaceAll("/+$", "") + RUTA_RETORNO;
        // Cortar si la dirección no es https, porque Mercado Pago descarta localhost sin avisar
        if (!urlRetorno.startsWith("https://")) {
            throw new IllegalStateException("URL_PUBLICA tiene que empezar con https:// (usar la dirección del túnel)");
        }
        // Guardar las direcciones de vuelta para cada resultado (todas llevan a la misma página)
        PreferenceBackUrlsRequest urlsRetorno = PreferenceBackUrlsRequest.builder()
                .success(urlRetorno)
                .pending(urlRetorno)
                .failure(urlRetorno)
                .build();
        // Guardar la respuesta de Mercado Pago con la URL de pago y la cuenta que cobra
        Preference preferencia = new PreferenceClient().create(
                PreferenceRequest.builder()
                        // Cobrar una unidad del abono con el precio fijado en el servidor
                        .items(List.of(PreferenceItemRequest.builder()
                                .title("Abono mensual de servicio")
                                .quantity(1)
                                .currencyId("ARS")
                                .unitPrice(new BigDecimal("1000"))
                                .build()))
                        // Indicar a dónde vuelve el comprador al terminar
                        .backUrls(urlsRetorno)
                        // Volver automáticamente a la tienda cuando el pago se aprueba
                        .autoReturn("approved")
                        .build());
        // Mostrar por consola qué cuenta va a recibir el pago
        System.out.println("Preferencia creada: " + preferencia.getId()
                + " | collector_id (cuenta que cobra): " + preferencia.getCollectorId());
        return preferencia;
    }

    // Buscar un dato por su clave en el archivo de credenciales y, si no está ahí, en la variable de entorno
    private String leerConfiguracion(String clave) {
        // Guardar los datos leídos del archivo de credenciales
        Properties credenciales = new Properties();
        // Leer el archivo solo si existe
        if (Files.exists(ARCHIVO_CREDENCIALES)) {
            // Abrir el archivo y cerrarlo automáticamente al terminar
            try (Reader lector = Files.newBufferedReader(ARCHIVO_CREDENCIALES)) {
                credenciales.load(lector);
            } catch (IOException error) {
                // Avisar que el archivo existe pero no se pudo leer
                throw new IllegalStateException("No se pudo leer " + ARCHIVO_CREDENCIALES.toAbsolutePath(), error);
            }
        }
        // Guardar el dato encontrado en el archivo, sin espacios sobrantes
        String valor = credenciales.getProperty(clave, "").trim();
        // Usar la variable de entorno si el archivo no tiene el dato
        if (valor.isEmpty() && System.getenv(clave) != null) {
            valor = System.getenv(clave).trim();
        }
        // Cortar con un mensaje claro si el dato no está en ningún lado
        if (valor.isEmpty()) {
            throw new IllegalStateException("Falta cargar " + clave + " en " + ARCHIVO_CREDENCIALES.toAbsolutePath());
        }
        return valor;
    }
}
