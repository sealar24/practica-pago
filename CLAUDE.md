# Proyecto: practicaDePago

## Descripción
- Proyecto de práctica para aprender a integrar la galería de pagos de Mercado Pago (Checkout Pro) en modo prueba.
- Simula el pago de un servicio ("Abono mensual de servicio", $1.000 ARS) usando las tarjetas de prueba de Argentina.
- Cliente / área: proyecto personal de práctica (porfolio).

## Forma de trabajo
- La integración con Mercado Pago se agrega paso a paso, un paso por vez.
- En cada paso, explicar qué se hace y por qué con palabras simples, como para un chico de 12 años, antes de escribir el código.

## Idioma de los nombres
- Español (variables, clases, atributos y métodos; los comentarios siempre en español).

## Stack
- Lenguaje: Java 17
- Framework: ninguno (servidor HTTP del JDK: `com.sun.net.httpserver`)
- Base de datos: ninguna
- Build: Maven (pendiente de migrar; hoy es un proyecto simple de IntelliJ)
- Otros: SDK de Mercado Pago para Java (`com.mercadopago:sdk-java`), Checkout Pro, país Argentina (moneda ARS)

## Comandos
- Compilar: `mvn clean package`
- Ejecutar: [pendiente: se define al crear el pom.xml]
- Tests: [pendiente]

## Estructura del proyecto
- Paquete base: `com.practica.pago`
- Clases y responsabilidades:
  - `Main`: arrancar la aplicación.
  - `ServidorPago`: configurar y levantar el servidor HTTP (puerto 8080).
  - `ServicioPago`: crear la preferencia de pago con el SDK de Mercado Pago.
  - `ManejadorPreferencia`: atender `POST /crear-preferencia` y devolver la URL de pago.
  - `ManejadorRetorno`: atender `/retorno` y mostrar el resultado del pago.
  - `ManejadorEstatico`: servir `index.html` y el CSS.
- Recursos web: `src/main/resources/web/`

## Credenciales de Mercado Pago
- El Access Token de prueba se lee de `credenciales.properties` (raíz del proyecto, clave `MP_ACCESS_TOKEN`); si ahí no está, de la variable de entorno `MP_ACCESS_TOKEN`.
- `credenciales.properties` está en `.gitignore` y nunca se sube a Git.
- Nunca escribir tokens ni claves en el código, en este archivo ni en la bitácora; los carga el usuario.

## Tests (OPCIONAL)
- Framework: [pendiente]
- Generar tests: [pendiente]
- Nombre de la clase de test: `[ClaseOriginal]Test`.

## Dependencias
- No agregar dependencias nuevas (pom.xml) sin consultar.

## Prohibiciones específicas
- [pendiente]
