// Pedir la orden de cobro al servidor y llevar al comprador a Mercado Pago
const iniciarPago = async () => {
    // Controlar los problemas de conexión con el servidor
    try {
        // Guardar la respuesta del servidor (URL de pago o mensaje de error)
        const intercambio = await fetch("/crear-preferencia", { method: "POST" });
        // Mostrar el mensaje si el servidor informó un error
        if (!intercambio.ok) {
            alert(await intercambio.text());
            return;
        }
        // Abrir la página de pago de Mercado Pago
        window.location.href = await intercambio.text();
    } catch {
        // Avisar que el servidor no respondió
        alert("No se pudo conectar con el servidor.");
    }
};

// Ejecutar el pago al hacer clic en el botón
document.querySelector(".boton-pagar").addEventListener("click", iniciarPago);
