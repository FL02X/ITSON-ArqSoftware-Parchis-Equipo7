package parchis.p2p;

import parchis.comunicacion.IDescubrimientoSalas;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * Descubrimiento de salas por difusion UDP en la red local.
 * <pre>
 *   PARCHIS?|codigo            pregunta de quien quiere unirse (broadcast)
 *   PARCHIS!|codigo|puerto     respuesta de la computadora anfitriona
 * </pre>
 * Si la red bloquea la difusion, el codigo tambien puede escribirse como ip:puerto.
 */
public class DescubrimientoUDP implements IDescubrimientoSalas {

    static final int PUERTO_DESCUBRIMIENTO = 45678;
    private static final int INTENTOS = 3;
    private static final int ESPERA_MS = 1000;

    private volatile DatagramSocket anuncio;

    @Override
    public void anunciar(final String codigo, final int puertoSala) throws IOException {
        final DatagramSocket socket = new DatagramSocket(null);
        socket.setReuseAddress(true);
        socket.bind(new InetSocketAddress(PUERTO_DESCUBRIMIENTO));
        anuncio = socket;
        Thread hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                byte[] buffer = new byte[256];
                while (!socket.isClosed()) {
                    try {
                        DatagramPacket p = new DatagramPacket(buffer, buffer.length);
                        socket.receive(p);
                        String texto = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8);
                        if (texto.equals("PARCHIS?|" + codigo)) {
                            byte[] r = ("PARCHIS!|" + codigo + "|" + puertoSala).getBytes(StandardCharsets.UTF_8);
                            socket.send(new DatagramPacket(r, r.length, p.getAddress(), p.getPort()));
                        }
                    } catch (IOException ex) {
                        if (!socket.isClosed()) {
                            System.err.println("[Descubrimiento] " + ex.getMessage());
                        }
                    }
                }
            }
        }, "descubrimiento-salas");
        hilo.setDaemon(true);
        hilo.start();
    }

    @Override
    public String buscar(String codigo) throws IOException {
        String directo = codigo.trim();
        if (directo.contains(":")) {
            return directo; // se escribio ip:puerto
        }
        byte[] pregunta = ("PARCHIS?|" + directo).getBytes(StandardCharsets.UTF_8);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            socket.setSoTimeout(ESPERA_MS);
            for (int i = 0; i < INTENTOS; i++) {
                socket.send(new DatagramPacket(pregunta, pregunta.length,
                        InetAddress.getByName("255.255.255.255"), PUERTO_DESCUBRIMIENTO));
                socket.send(new DatagramPacket(pregunta, pregunta.length,
                        InetAddress.getLoopbackAddress(), PUERTO_DESCUBRIMIENTO));
                long fin = System.currentTimeMillis() + ESPERA_MS;
                while (System.currentTimeMillis() < fin) {
                    try {
                        byte[] buffer = new byte[256];
                        DatagramPacket p = new DatagramPacket(buffer, buffer.length);
                        socket.receive(p);
                        String[] r = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8).split("\\|");
                        if (r.length == 3 && r[0].equals("PARCHIS!") && r[1].equals(directo)) {
                            return p.getAddress().getHostAddress() + ":" + r[2];
                        }
                    } catch (SocketTimeoutException ex) {
                        break;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public void detener() {
        DatagramSocket s = anuncio;
        if (s != null) {
            s.close();
        }
    }
}
