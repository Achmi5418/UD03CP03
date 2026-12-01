import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;

public class ClienteMetricasUDP {

    public static void main(String[] args) {
        final String HOST = "127.0.0.1";
        final int PUERTO = 7070;

        // Creamos el DatagramSocket sin puerto fijo (el SO asigna uno dinámico)
        try (DatagramSocket socket = new DatagramSocket();
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            // Configuramos un tiempo máximo de espera de 3 segundos (3000 ms)
            socket.setSoTimeout(3000);

            InetAddress direccionServidor = InetAddress.getByName(HOST);
            byte[] buffer = new byte[1024];

            System.out.println("Cliente UDP de métricas. Servidor: " + HOST + ":" + PUERTO);
            System.out.println("Comandos: TIME, RAM, PING, SALIR");

            String linea;
            while (true) {
                System.out.print("Comando> ");
                linea = teclado.readLine();

                if (linea == null || linea.trim().equalsIgnoreCase("SALIR")) {
                    break;
                }

                String comando = linea.trim();
                if (comando.isEmpty()) {
                    continue;
                }

                // Nota: Enviamos también comandos no válidos para que el servidor responda ERROR: COMANDO_DESCONOCIDO
                // Si quisieras bloquearlos antes de enviar, aquí se validaría TIME/RAM/PING.
                byte[] datosEnvio = comando.getBytes();
                DatagramPacket paqueteEnvio = new DatagramPacket(
                        datosEnvio,
                        datosEnvio.length,
                        direccionServidor,
                        PUERTO
                );

                // Enviamos el datagrama al servidor
                socket.send(paqueteEnvio);

                // Esperamos la respuesta con el timeout de 3 segundos configurado
                try {
                    DatagramPacket paqueteRespuesta = new DatagramPacket(buffer, buffer.length);
                    socket.receive(paqueteRespuesta);

                    String respuesta = new String(paqueteRespuesta.getData(), 0, paqueteRespuesta.getLength());
                    System.out.println("Respuesta: " + respuesta);

                } catch (SocketTimeoutException e) {
                    System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
                }
            }

            System.out.println("Cliente finalizado.");

        } catch (Exception e) {
            System.err.println("Error en el cliente UDP: " + e.getMessage());
        }
    }
}