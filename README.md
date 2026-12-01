# Caso Práctico 3: Servidor y Cliente UDP de Métricas y Tiempo

Aplicación cliente-servidor en Java utilizando sockets de datagramas UDP (`DatagramSocket` y `DatagramPacket`).

## Estructura del proyecto
* `src/ServidorMetricasUDP.java`: Servidor UDP a la escucha en el puerto `7070`.
* `src/ClienteMetricasUDP.java`: Cliente UDP con control de timeout (`3000 ms`).

## Protocolo y formato de respuestas
El servidor interpreta el payload recibido en mayúsculas y responde según el comando:
* **`TIME`**: Devuelve la fecha y hora actual del sistema en formato estándar ISO-8601 (`YYYY-MM-DDTHH:mm:ss.ssssss+ZZ:ZZ`).
* **`RAM`**: Devuelve el estado de memoria de la JVM separando los campos por punto y coma (`;`):
  `RAM Libre = <X> MB (<bytes> bytes); instalada = <Y> MB (<bytes> bytes); maxima = <Z> MB (<bytes> bytes)`
* **`PING`**: Devuelve exactamente la cadena `PONG`.
* **Comando no reconocido**: Si el texto recibido no coincide con ninguno de los anteriores, el servidor devuelve `ERROR: COMANDO_DESCONOCIDO`.

## Control de errores en el cliente
* El cliente establece `setSoTimeout(3000)`. Si tras enviar un datagrama no recibe respuesta en 3 segundos, captura `SocketTimeoutException` y muestra: `Error: Paquete UDP perdido o servidor inalcanzable`.
* El comando `SALIR` cierra el cliente de forma limpia liberando el socket mediante `try-with-resources`.

## Ejecución
1. Ejecutar primero `ServidorMetricasUDP` (queda escuchando en el puerto `7070`).
2. Ejecutar `ClienteMetricasUDP` e introducir comandos por consola (`TIME`, `RAM`, `PING` o `SALIR`).