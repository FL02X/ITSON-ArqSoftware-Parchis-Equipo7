package parchis.fabrica;

import parchis.comunicacion.IDescubrimientoSalas;
import parchis.datos.PerfilDAOMySQL;
import parchis.interfaces.IFachadaSala;
import parchis.interfaces.IReglasParchisFachada;
import parchis.p2p.DescubrimientoUDP;
import parchis.p2p.EscuchaConexiones;
import parchis.p2p.Peer;
import parchis.perfiles.PerfilBO;
import parchis.reglas.Dado;
import parchis.reglas.FachadaReglas;
import parchis.sala.FachadaSala;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Random;

/**
 * Unica clase que conoce las implementaciones concretas: Peer, DescubrimientoUDP, PerfilDAOMySQL,
 * FachadaSala y FachadaReglas. La presentacion solo recibe IFachadaSala e IReglasParchisFachada.
 */
public final class FabricaParchis {

    private static final int PRIMER_PUERTO = 5000;
    private static final int PUERTOS_A_PROBAR = 20;
    private static final boolean MODO_PRUEBA = Boolean.getBoolean("parchis.modoPrueba");

    private static Peer peer;
    private static IDescubrimientoSalas descubrimiento;
    private static FachadaSala sala;
    private static FachadaReglas reglas;
    private static Dado dado;

    private FabricaParchis() {
    }

    /** CU-01: un codigo nuevo de 5 digitos para la sala que se va a crear. */
    public static String nuevoCodigo() {
        return String.valueOf(10000 + new Random().nextInt(90000));
    }

    /**
     * CU-01: esta computadora crea la sala y la anuncia en la red local con el codigo dado.
     *
     * @return el codigo de la sala, que los demas escriben para unirse.
     */
    public static synchronized String crearSala(String nombre, int jugadores, String codigo) throws IOException {
        reiniciar();
        int puerto = abrirPeer(nombre);
        armar(nombre, "", true, jugadores, codigo);
        descubrimiento = new DescubrimientoUDP();
        try {
            descubrimiento.anunciar(codigo, puerto);
        } catch (IOException ex) {
            System.err.println("[Fabrica] No se pudo anunciar la sala por UDP: " + ex.getMessage());
        }
        return codigo;
    }

    /**
     * CU-01: busca la sala por su codigo (o por ip:puerto) y se conecta a la computadora anfitriona.
     *
     * @throws IOException si nadie contesta con ese codigo o no se puede conectar.
     */
    public static synchronized void unirseASala(String nombre, String codigo) throws IOException {
        reiniciar();
        String direccion = new DescubrimientoUDP().buscar(codigo);
        if (direccion == null) {
            throw new IOException("No se encontro ninguna sala con el codigo " + codigo
                    + ". Revisa el codigo o escribe la IP y el puerto de la sala (por ejemplo 192.168.1.31:5000).");
        }
        String[] hp = direccion.split(":");
        String host = hp[0];
        int puertoSala = Integer.parseInt(hp[1].trim());
        int puerto = abrirPeer(nombre);
        armar(nombre, ipLocalHacia(host) + ":" + puerto, false, 0, codigo);
        try {
            peer.conectar(host, puertoSala);
        } catch (IOException ex) {
            reiniciar();
            throw new IOException("No se pudo conectar con la sala (" + direccion + "). Puede que ya haya alguien"
                    + " con tu nombre o que el firewall bloquee Java.", ex);
        }
    }

    public static synchronized IFachadaSala obtenerFachadaSala() {
        return sala;
    }

    public static synchronized IReglasParchisFachada obtenerFachadaReglas() {
        return reglas;
    }

    /** Modo prueba (-Dparchis.modoPrueba=true): la ventana deja elegir los dados para los casos de prueba. */
    public static boolean modoPrueba() {
        return MODO_PRUEBA;
    }

    public static synchronized void forzarDados(int dado1, int dado2) {
        if (MODO_PRUEBA && dado != null) {
            dado.forzarSiguiente(dado1, dado2);
        }
    }

    /** Cierra la red; se usa al salir o al volver a la pantalla inicial. */
    public static synchronized void reiniciar() {
        if (descubrimiento != null) {
            descubrimiento.detener();
            descubrimiento = null;
        }
        if (peer != null) {
            peer.desconectar();
            peer = null;
        }
        sala = null;
        reglas = null;
        dado = null;
    }

    // ------------------------------------------------------------ privados

    private static int abrirPeer(String nombre) throws IOException {
        IOException ultimo = null;
        for (int p = PRIMER_PUERTO; p < PRIMER_PUERTO + PUERTOS_A_PROBAR; p++) {
            Peer candidato = new Peer(nombre);
            try {
                candidato.iniciar(p);
                peer = candidato;
                return p;
            } catch (IOException ex) {
                ultimo = ex;
            }
        }
        throw new IOException("No hay un puerto libre entre " + PRIMER_PUERTO + " y "
                + (PRIMER_PUERTO + PUERTOS_A_PROBAR - 1), ultimo);
    }

    private static void armar(String nombre, String direccion, boolean anfitrion, int jugadores, String codigo) {
        PerfilBO perfiles = new PerfilBO(new PerfilDAOMySQL());
        dado = new Dado();
        final FachadaReglas r = new FachadaReglas(peer, perfiles, nombre, dado);
        reglas = r;
        sala = new FachadaSala(peer, perfiles, r, nombre, direccion, anfitrion, jugadores, codigo);
        peer.setEscuchaConexiones(new EscuchaConexiones() {
            @Override
            public void peerConectado(String nombreRemoto) {
                // nada: la sala se entera por el mensaje UNIRSE
            }

            @Override
            public void peerDesconectado(String nombreRemoto) {
                r.jugadorDesconectado(nombreRemoto);
            }
        });
    }

    /** IP de esta computadora en la red que llega a la sala (no manda datos: solo elige la interfaz). */
    private static String ipLocalHacia(String host) {
        try (DatagramSocket s = new DatagramSocket()) {
            s.connect(InetAddress.getByName(host), 9);
            String ip = s.getLocalAddress().getHostAddress();
            return "0.0.0.0".equals(ip) ? "127.0.0.1" : ip;
        } catch (IOException ex) {
            return "127.0.0.1";
        }
    }
}
