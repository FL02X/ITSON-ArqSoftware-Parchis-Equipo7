package parchis.reglas;

import parchis.comunicacion.IComunicacion;
import parchis.comunicacion.ReceptorMensajes;
import parchis.dtos.EstadoJuegoDTO;
import parchis.dtos.FasePartida;
import parchis.dtos.JugadorDTO;
import parchis.dtos.MensajeDTO;
import parchis.dtos.PerfilDTO;
import parchis.dtos.TipoMensaje;
import parchis.interfaces.IInicioPartida;
import parchis.interfaces.IReglasParchisFachada;
import parchis.interfaces.ObservadorReglas;
import parchis.interfaces.ReglasParchisException;
import parchis.interfaces.ReglasParchisException.Flujo;
import parchis.perfiles.NegocioException;
import parchis.perfiles.PerfilBO;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Subsistema Reglas: CU-03 Lanzar dado y mover ficha, CU-04 Abandonar partida y
 * CU-05 Terminar partida y registrar estadisticas.
 *
 * <p>Consistencia entre pares (estilo peer-to-peer, sin arbitro central):</p>
 * <ul>
 *   <li>Un solo escritor: solo actua la computadora del jugador en turno.</li>
 *   <li>Los dados viajan: los valores van en el mensaje DADO; las demas no vuelven a lanzar.</li>
 *   <li>Acciones numeradas: DADO y MOVER llevan un numero consecutivo; una adelantada espera a la que falta
 *   y una repetida se descarta.</li>
 * </ul>
 * La red se usa solo por IComunicacion y el perfil solo por PerfilBO.
 */
public class FachadaReglas implements IReglasParchisFachada, IInicioPartida {

    private final IComunicacion comunicacion;
    private final PerfilBO perfiles;
    private final String nombreLocal;
    private final Dado dado;
    private final List<ObservadorReglas> observadores = new CopyOnWriteArrayList<ObservadorReglas>();
    private final List<ValidacionTurno> validaciones = Arrays.<ValidacionTurno>asList(
            new PartidaIniciada(), new JugadorActivo(), new TurnoDelJugador());

    private Partida partida;
    private final Map<Integer, MensajeDTO> pendientes = new HashMap<Integer, MensajeDTO>();
    private boolean estadisticasRegistradas;
    private PerfilDTO estadisticas;
    private String avisoEstadisticas;

    public FachadaReglas(IComunicacion comunicacion, PerfilBO perfiles, String nombreLocal, Dado dado) {
        this.comunicacion = comunicacion;
        this.perfiles = perfiles;
        this.nombreLocal = nombreLocal;
        this.dado = dado;
        comunicacion.suscribir(TipoMensaje.DADO, new ReceptorMensajes() {
            @Override
            public void recibir(MensajeDTO m) {
                recibirDado(m);
            }
        });
        comunicacion.suscribir(TipoMensaje.MOVER, new ReceptorMensajes() {
            @Override
            public void recibir(MensajeDTO m) {
                recibirMovimiento(m);
            }
        });
        comunicacion.suscribir(TipoMensaje.ABANDONAR, new ReceptorMensajes() {
            @Override
            public void recibir(MensajeDTO m) {
                recibirAbandono(m);
            }
        });
    }

    // ------------------------------------------------------------ IInicioPartida (lo llama Sala, CU-02)

    @Override
    public synchronized void iniciar(List<JugadorDTO> jugadores) {
        if (partida == null) {
            partida = new Partida(jugadores);
        }
        notificar(null);
    }

    // ------------------------------------------------------------ IReglasParchisFachada

    @Override
    public EstadoJuegoDTO lanzarDado() throws ReglasParchisException {
        EstadoJuegoDTO estado;
        synchronized (this) {
            validar();
            if (partida.getFase() != FasePartida.LANZAR_DADO) {
                throw new ReglasParchisException(Flujo.CU03_DEBE_MOVER_FICHA,
                        "Ya lanzaste el dado: elige una de las fichas marcadas.");
            }
            Tirada tirada = dado.lanzar();
            partida.aplicarDado(tirada);
            enviar(TipoMensaje.DADO, partida.getNumeroAccion() + "|" + nombreLocal + "|" + tirada.codigo());
            estado = despuesDeCambiar();
        }
        notificarEstado(estado);
        return estado;
    }

    @Override
    public EstadoJuegoDTO moverFicha(int numeroFicha) throws ReglasParchisException {
        EstadoJuegoDTO estado;
        synchronized (this) {
            validar();
            if (partida.getFase() != FasePartida.MOVER_FICHA) {
                throw new ReglasParchisException(Flujo.CU03_DEBE_LANZAR_DADO, "Primero lanza el dado.");
            }
            if (!partida.aplicarMovimiento(numeroFicha)) {
                throw new ReglasParchisException(Flujo.CU03_MOVIMIENTO_INVALIDO,
                        "Esa ficha no se puede mover. Elige una de las fichas marcadas.");
            }
            enviar(TipoMensaje.MOVER, partida.getNumeroAccion() + "|" + nombreLocal + "|" + numeroFicha);
            estado = despuesDeCambiar();
        }
        notificarEstado(estado);
        return estado;
    }

    @Override
    public EstadoJuegoDTO abandonarPartida() throws ReglasParchisException {
        EstadoJuegoDTO estado;
        synchronized (this) {
            new PartidaIniciada().validar(nombreLocal, partida);
            new JugadorActivo().validar(nombreLocal, partida);
            partida.abandonar(nombreLocal);
            enviar(TipoMensaje.ABANDONAR, nombreLocal);
            registrarEstadisticas(false);
            estado = partida.aDTO(null);
        }
        notificarEstado(estado);
        return estado;
    }

    @Override
    public synchronized EstadoJuegoDTO obtenerEstado() {
        return partida == null ? null : partida.aDTO(null);
    }

    @Override
    public synchronized PerfilDTO obtenerEstadisticas() throws ReglasParchisException {
        if (avisoEstadisticas != null) {
            throw new ReglasParchisException(Flujo.CU05_ERROR_ESTADISTICAS, avisoEstadisticas);
        }
        if (estadisticas != null) {
            return estadisticas;
        }
        try {
            return perfiles.consultar(nombreLocal);
        } catch (NegocioException e) {
            throw new ReglasParchisException(Flujo.CU05_ERROR_ESTADISTICAS,
                    e.getMessage() + " Revisa que MySQL este encendido.");
        }
    }

    @Override
    public void agregarObservador(ObservadorReglas observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    /**
     * CU-04, flujo alterno: la computadora de un jugador se desconecto sin avisar
     * (cerro la ventana o se fue la red). Cada par lo detecta por su cuenta y lo trata como abandono.
     * Lo conecta la fabrica con el aviso de desconexion del subsistema de comunicacion.
     */
    public void jugadorDesconectado(String nombre) {
        EstadoJuegoDTO estado;
        synchronized (this) {
            if (partida == null || !partida.abandonar(nombre)) {
                return;
            }
            estado = despuesDeCambiar();
        }
        notificarEstado(estado);
    }

    // ------------------------------------------------------------ mensajes de otros pares

    /** DADO: numero|jugador|dados (7 y 2 viajan como 72). Se aplican los mismos dados; no se vuelve a lanzar. */
    private void recibirDado(MensajeDTO m) {
        recibirAccion(m);
    }

    /** MOVER: numero|jugador|ficha. */
    private void recibirMovimiento(MensajeDTO m) {
        recibirAccion(m);
    }

    /**
     * Las acciones llegan por conexiones distintas y pueden adelantarse: si Ana mueve y luego Beto lanza,
     * el mensaje de Beto puede llegar antes que el de Ana. Una accion adelantada se guarda hasta que
     * llegue la que falta; una repetida o vieja se descarta.
     */
    private void recibirAccion(MensajeDTO m) {
        EstadoJuegoDTO estado = null;
        synchronized (this) {
            int numero = numeroDe(m);
            if (partida == null || numero <= partida.getNumeroAccion()) {
                descartar(m);
                return;
            }
            pendientes.put(numero, m);
            MensajeDTO siguiente;
            while (!partida.terminada() && (siguiente = pendientes.remove(partida.getNumeroAccion() + 1)) != null) {
                if (!aplicar(siguiente)) {
                    descartar(siguiente);
                    break;
                }
                estado = despuesDeCambiar();
            }
        }
        if (estado != null) {
            notificarEstado(estado);
        }
    }

    /** Aplica una accion que ya es la siguiente; valida remitente en turno y fase. */
    private boolean aplicar(MensajeDTO m) {
        String[] p = m.getContenido().split("\\|");
        if (p.length < 3 || !partida.enTurno().getNombre().equals(p[1])) {
            return false;
        }
        int dato;
        try {
            dato = Integer.parseInt(p[2]);
        } catch (NumberFormatException ex) {
            return false;
        }
        if (m.getTipo() == TipoMensaje.DADO) {
            Tirada tirada = Tirada.deCodigo(dato);
            if (tirada == null || partida.getFase() != FasePartida.LANZAR_DADO) {
                return false;
            }
            partida.aplicarDado(tirada);
            return true;
        }
        return partida.getFase() == FasePartida.MOVER_FICHA && partida.aplicarMovimiento(dato);
    }

    private static int numeroDe(MensajeDTO m) {
        try {
            return Integer.parseInt(m.getContenido().split("\\|")[0]);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /** ABANDONAR: jugador. No va numerado: quitar a un jugador da el mismo resultado en cualquier orden. */
    private void recibirAbandono(MensajeDTO m) {
        EstadoJuegoDTO estado;
        synchronized (this) {
            if (partida == null || !partida.abandonar(m.getContenido().trim())) {
                return;
            }
            estado = despuesDeCambiar();
        }
        notificarEstado(estado);
    }

    // ------------------------------------------------------------ privados

    private void validar() throws ReglasParchisException {
        for (ValidacionTurno v : validaciones) {
            v.validar(nombreLocal, partida);
        }
    }

    /** CU-05: al terminar, cada computadora guarda la partida de su jugador local en su MySQL. */
    private EstadoJuegoDTO despuesDeCambiar() {
        if (partida.terminada()) {
            JugadorPartida local = partida.jugador(nombreLocal);
            if (local != null && !local.isAbandono()) {
                registrarEstadisticas(nombreLocal.equals(partida.getGanador()));
            }
        }
        return partida.aDTO(null);
    }

    private void registrarEstadisticas(boolean gano) {
        if (estadisticasRegistradas) {
            return;
        }
        estadisticasRegistradas = true;
        try {
            estadisticas = perfiles.registrarPartida(nombreLocal, gano);
        } catch (NegocioException e) {
            avisoEstadisticas = e.getMessage() + " Revisa que MySQL este encendido.";
            System.err.println("[Reglas] " + avisoEstadisticas);
        }
    }

    private void enviar(TipoMensaje tipo, String contenido) {
        try {
            comunicacion.enviar(new MensajeDTO(tipo, nombreLocal, contenido));
        } catch (IOException ex) {
            System.err.println("[Reglas] No se pudo enviar " + tipo + ": " + ex.getMessage());
        }
    }

    private void descartar(MensajeDTO m) {
        System.err.println("[Reglas] Mensaje descartado (fuera de orden o de quien no tiene el turno): " + m);
    }

    private void notificar(String mensaje) {
        EstadoJuegoDTO estado = partida == null ? null : partida.aDTO(mensaje);
        notificarEstado(estado);
    }

    /** Se avisa fuera del candado para que la vista nunca bloquee a la red. */
    private void notificarEstado(EstadoJuegoDTO estado) {
        if (estado == null) {
            return;
        }
        for (ObservadorReglas o : observadores) {
            o.juegoActualizado(estado);
        }
    }
}
