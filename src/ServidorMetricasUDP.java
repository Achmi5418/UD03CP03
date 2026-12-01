import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.time.OffsetDateTime;

public class ServidorMetricasUDP {

    public static void main(String[] args) {
        final int PUERTO = 7070;

        // Creamos el DatagramSocket en el puerto 7070 con try-with-resources
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor UDP de métricas escuchando en el puerto " + PUERTO);

            byte[] buffer = new byte[1024];

            // Bucle infinito para atender peticiones continuamente
            while (true) {
                // Preparamos el paquete vacío para recibir el datagrama
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion); // Bloqueante hasta recibir datos

                // Extraemos el comando enviado y lo normalizamos (sin espacios y en mayúsculas)
                String comandoOriginal = new String(peticion.getData(), 0, peticion.getLength()).trim();
                String comando = comandoOriginal.toUpperCase();

                System.out.println("Petición de " + peticion.getAddress() + ":" + peticion.getPort() + " -> " + comando);

                // Generamos la respuesta según el comando recibido
                String respuesta;
                switch (comando) {
                    case "TIME":
                        // Fecha y hora actual en formato ISO-8601
                        respuesta = OffsetDateTime.now().toString();
                        break;

                    case "RAM":
                        // Métricas de memoria de la JVM mediante Runtime
                        Runtime runtime = Runtime.getRuntime();
                        long libreBytes = runtime.freeMemory();
                        long totalBytes = runtime.totalMemory();
                        long maxBytes = runtime.maxMemory();

                        long libreMB = libreBytes / (1024 * 1024);
                        long totalMB = totalBytes / (1024 * 1024);
                        long maxMB = maxBytes / (1024 * 1024);

                        respuesta = "RAM Libre = " + libreMB + " MB (" + libreBytes + " bytes); "
                                + "instalada = " + totalMB + " MB (" + totalBytes + " bytes); "
                                + "maxima = " + maxMB + " MB (" + maxBytes + " bytes)";
                        break;

                    case "PING":
                        respuesta = "PONG";
                        break;

                    default:
                        respuesta = "ERROR: COMANDO_DESCONOCIDO";
                        break;
                }

                // Convertimos la respuesta a bytes y la enviamos a la IP y puerto del remitente
                byte[] datosRespuesta = respuesta.getBytes();
                DatagramPacket paqueteRespuesta = new DatagramPacket(
                        datosRespuesta,
                        datosRespuesta.length,
                        peticion.getAddress(),
                        peticion.getPort()
                );
                socket.send(paqueteRespuesta);
            }

        } catch (Exception e) {
            System.err.println("Error en el servidor UDP: " + e.getMessage());
        }
    }
}