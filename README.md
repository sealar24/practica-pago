# Práctica de pago con Mercado Pago

Tienda de práctica que integra **Checkout Pro de Mercado Pago** en modo de prueba, hecha con Java 17 y sin frameworks.

> [!IMPORTANT]
> Es un proyecto de aprendizaje. No se vende nada ni se cobra dinero de verdad.
> No ingreses datos de tarjetas ni cuentas reales.

## Contenido

- [Qué hace](#qué-hace)
- [Tecnologías](#tecnologías)
- [Cómo funciona](#cómo-funciona)
- [Estructura](#estructura)
- [Configuración](#configuración)
- [Ejecutar con Docker](#ejecutar-con-docker)
- [Ejecutar sin Docker](#ejecutar-sin-docker)
- [Hacer un pago de prueba](#hacer-un-pago-de-prueba)
- [Problemas frecuentes](#problemas-frecuentes)
- [Seguridad](#seguridad)

## Qué hace

- Muestra un servicio de ejemplo: "Abono mensual de servicio", $1.000 ARS.
- Crea la orden de cobro (preferencia) en Mercado Pago, con el precio fijado en el servidor.
- Lleva al comprador a la página de pago de Mercado Pago.
- Al volver, muestra si el pago quedó aprobado, pendiente o rechazado.

## Tecnologías

| Parte | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Servidor | Servidor HTTP del JDK (`com.sun.net.httpserver`) |
| Pagos | SDK de Mercado Pago para Java 3.7.0 (Checkout Pro) |
| Página | HTML, CSS y JavaScript |
| Construcción | Maven |
| Contenedor | Docker |

## Cómo funciona

```mermaid
sequenceDiagram
    actor C as Comprador
    participant T as Tienda
    participant M as Mercado Pago
    C->>T: Toca Pagar
    T->>M: Crea la preferencia de pago
    M-->>T: Devuelve la URL de pago
    T-->>C: Lo lleva a Mercado Pago
    C->>M: Paga con la tarjeta de prueba
    M-->>C: Lo devuelve a /retorno
    C->>T: Ve el resultado del pago
```

| Ruta | Para qué sirve |
|---|---|
| `/` | Página con el botón Pagar |
| `POST /crear-preferencia` | Crea la orden y devuelve la URL de pago |
| `/retorno` | Muestra el resultado del pago |

## Estructura

```text
practicaDePago
├── Dockerfile
├── pom.xml
├── direcciones.txt          Direcciones usadas y cómo crear el túnel
├── docker-y-nube.txt        Guía para Docker y la nube
└── src/main
    ├── java/com/practica/pago
    │   ├── Main.java                  Arranca la aplicación
    │   ├── ServidorPago.java          Configura el servidor y sus rutas
    │   ├── ServicioPago.java          Crea la preferencia en Mercado Pago
    │   ├── ManejadorPreferencia.java  Atiende /crear-preferencia
    │   ├── ManejadorRetorno.java      Atiende /retorno
    │   └── ManejadorEstatico.java     Entrega los archivos web
    └── resources/web                  HTML, CSS y JavaScript
```

## Configuración

Hace falta una aplicación de Checkout Pro y dos [cuentas de prueba](https://www.mercadopago.com.ar/developers/es/docs/checkout-pro-preferences/test-accounts) del mismo país: **Vendedor** y **Comprador**.

La tienda necesita dos datos:

| Nombre | Valor |
|---|---|
| `MP_ACCESS_TOKEN` | Access Token del **Vendedor de prueba** |
| `URL_PUBLICA` | Dirección `https://` de la tienda, sin `/retorno` |

En tu computadora, crealos en un archivo `credenciales.properties`, al lado de `pom.xml`:

```properties
MP_ACCESS_TOKEN=token-del-vendedor-de-prueba
URL_PUBLICA=https://tu-direccion.trycloudflare.com
```

En la nube, cargalos como variables de entorno. La tienda usa primero el archivo y, si no encuentra el dato, la variable.

### Dirección pública

Mercado Pago necesita una dirección `https://` para devolver al comprador. En tu computadora se puede obtener con [cloudflared](https://developers.cloudflare.com/cloudflare-one/connections/connect-networks/downloads/):

```shell
cloudflared tunnel --url http://localhost:8080
```

La dirección termina en `.trycloudflare.com` y cambia cada vez que se abre el túnel. El paso a paso está en [direcciones.txt](direcciones.txt).

## Ejecutar con Docker

Desde la carpeta del proyecto y con `credenciales.properties` ya creado:

```shell
docker build -t practica-pago .
```

```shell
docker run -d --name tienda -p 8080:8080 -v "${PWD}/credenciales.properties:/app/credenciales.properties:ro" practica-pago
```

La tienda queda en `http://localhost:8080`. Para ver sus mensajes: `docker logs tienda`.

## Ejecutar sin Docker

Requiere Java 17 o superior y Maven.

```shell
mvn clean package dependency:build-classpath -Dmdep.outputFile=target/cp.txt
```

En Windows (PowerShell):

```powershell
java -cp "target/classes;$(Get-Content target/cp.txt)" com.practica.pago.Main
```

En Linux:

```bash
java -cp "target/classes:$(cat target/cp.txt)" com.practica.pago.Main
```

## Hacer un pago de prueba

1. Abrí una ventana de incógnito e iniciá sesión en Mercado Pago como **Comprador de prueba**.
2. En otra pestaña de esa ventana, abrí la tienda por su dirección pública y tocá **Pagar**.
3. Elegí una tarjeta nueva y completá estos datos:

| Dato | Valor de prueba |
|---|---|
| Tarjeta (Mastercard) | 5031 7557 3453 0604 |
| Vencimiento | 11/30 |
| Código de seguridad | 123 |
| Titular | APRO |
| DNI | 12345678 |

El titular define el resultado: `APRO` aprueba el pago, `OTHE` lo rechaza y `CONT` lo deja pendiente. Hay más opciones en la [guía de compras de prueba](https://www.mercadopago.com.ar/developers/es/docs/checkout-pro-preferences/integration-test/test-purchases).

## Problemas frecuentes

| Qué pasa | Qué revisar |
|---|---|
| "No podés pagar con este e-mail" | Iniciar sesión como Comprador de prueba, no con una cuenta real |
| El botón Pagar de Mercado Pago queda gris | Que no esté abierta la sesión del Vendedor |
| No se encuentra el sitio al volver | Que `URL_PUBLICA` sea la dirección actual, y hacer un pago nuevo |
| "Falta cargar MP_ACCESS_TOKEN" | Que exista el dato en el archivo o en las variables de entorno |

## Seguridad

- `credenciales.properties` está en `.gitignore` y en `.dockerignore`: no se sube al repositorio ni entra en la imagen.
- Usar solo el token del Vendedor de prueba.
- La página de retorno es informativa: lee el resultado de la dirección web, que se puede modificar. El cobro se confirma en la cuenta del Vendedor.

## Autor

[sealar24](https://github.com/sealar24)
