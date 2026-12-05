package parchis.sala;

import parchis.comunicacion.IComunicacion;
import parchis.comunicacion.ReceptorMensajes;
import parchis.dtos.MensajeDTO;
import parchis.dtos.SalaDTO;
import parchis.dtos.TipoMensaje;
import parchis.interfaces.IFachadaSala;
import parchis.interfaces.IInicioPartida;
import parchis.interfaces.ObservadorSala;
import parchis.interfaces.SalaException;
import parchis.interfaces.SalaException.Flujo;
import parchis.perfiles.NegocioException;
import parchis.perfiles.PerfilBO;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Subsistema Sala: CU-01 Registrarse y unirse a la sala y CU-02 Iniciar partida.
 *
 * <p>La computadora que crea la sala (anfitrion) atiende las solicitudes UNIRSE una por una,
 * reparte los colores y le manda a todos la sala completa (SALA). Quien se une se conecta
 * despues con cada uno de los demas pares, para que en la partida todos esten conectados
 * con todos. Al iniciar, el mensaje INICIAR lleva la lista final, asi todos empiezan igual.</p>
 * La red se usa solo por IComunicacion, el perfil solo por PerfilBO y Reglas solo por IInicioPartida.
 */
public class FachadaSala implements IFachadaSala {

    private static final int ESPERA_RESPUESTA_S = 8;
    private static final String AVATAR_POR_DEFECTO = "jugador";

    private final IComunicacion comunicacion;
    private final PerfilBO perfiles;
    private final IInicioPartida inicio;
    private final String nombreLocal;
    private final String direccionLocal;
    private final boolean anfitrion;
    private final String codigo;
    private final EstadoSala sala;
    private final List<ObservadorSala> observadores = new CopyOnWriteArrayList<ObservadorSala>();
    private final List<ValidacionRegistro> validacionesRegistro = Arrays.<ValidacionRegistro>asList(
            new NombreValido(), new SalaAbierta(), new NombreLibre(), new SalaConLugar(), new ColorLibre());
    private final List<ValidacionInicio> validacionesInicio = Arrays.<ValidacionInicio>asList(
            new SoloAnfitrion(), new MinimoJugadores());

    private CountDownLatch respuesta;
    private SalaException rechazo;
    private boolean registrado;
    private String mensaje = "";

    public FachadaSala(IComunicacion comunicacion, PerfilBO perfiles, IInicioPartida inicio, String nombreLocal,
            String direccionLocal, boolean anfitrion, int capacidad, String codigo) {
        this.comunicacion = comunicacion;
        this.perfiles = perfiles;
        this.inicio = inicio;
        this.nombreLocal = nombreLocal;
        this.direccionLocal = direccionLocal;
        this.anfitrion = anfitrion;
        this.codigo = codigo;
        this.sala = new EstadoSala(capacidad);
        comunicacion.suscribir(TipoMensaje.UNIRSE, new ReceptorMensajes() {
            @Override
            public void recibir(MensajeDTO m) {
                recibirSolicitud(m);
            }
        });
        comunicacion.suscribir(TipoMensaje.SALA, new ReceptorMensajes() {
            @Override
            public void recibir(MensajeDTO m) {
                recibirSala(m);
            }
        });
        comunicacion.suscribir(TipoMensaje.INICIAR, new ReceptorMensajes() {
            @Override
            public void recibir(MensajeDTO m) {
                recibirInicio(m);
            }
        });
    }

    // ------------------------------------------------------------ CU-01

    @Override
    public SalaDTO registrarJugador(String nombre, String color, String avatar) throws SalaException {
        String av = avatar == null || avatar.trim().isEmpty() ? AVATAR_POR_DEFECTO : avatar.trim();
        if (nombre == null || !nombre.trim().equals(nombreLocal)) {
            throw new SalaException(Flujo.CU01_NOMBRE_INVALIDO, "El nombre no coincide con el de esta computadora.");
        }
        new NombreValido().validar(new JugadorEnSala(nombreLocal, "", av, "", false), sala);
        revisarBaseDeDatos();
        if (anfitrion) {
            registrarAnfitrion(color, av);
        } else {
            solicitarLugar(color, av);
        }
        JugadorEnSala yo;
        synchronized (this) {
            yo = sala.buscar(nombreLocal);
        }
        try {
            perfiles.obtenerOCrear(nombreLocal, yo.getColor(), av);
        } catch (NegocioException e) {
            throw new SalaException(Flujo.CU01_ERROR_PERFIL, e.getMessage() + " Revisa que MySQL este encendido"
                    + " y que exista db.properties.");
        }
        SalaDTO dto;
        synchronized (this) {
            registrado = true;
            mensaje = nombreLocal + " entro a la sala con el color " + yo.getColor() + ".";
            dto = sala.aDTO(nombreLocal, codigo, mensaje);
        }
        notificar(dto);
        return dto;
    }

    private void registrarAnfitrion(String color, String avatar) throws SalaException {
        synchronized (this) {
            String c = color == null || color.isEmpty() ? sala.primerColorLibre() : color;
            JugadorEnSala yo = new JugadorEnSala(nombreLocal, c == null ? "" : c, avatar, direccionLocal, true);
            for (ValidacionRegistro v : validacionesRegistro) {
                v.validar(yo, sala);
            }
            sala.agregar(yo);
        }
    }

    /** Quien se une le pide lugar al anfitrion y espera su respuesta; luego se conecta con los demas pares. */
    private void solicitarLugar(String color, String avatar) throws SalaException {
        synchronized (this) {
            respuesta = new CountDownLatch(1);
            rechazo = null;
        }
        enviar(TipoMensaje.UNIRSE, nombreLocal + "|" + (color == null ? "" : color) + "|" + avatar + "|"
                + direccionLocal);
        boolean contesto;
        try {
            contesto = respuesta.await(ESPERA_RESPUESTA_S, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            contesto = false;
        }
        synchronized (this) {
            if (rechazo != null) {
                throw rechazo;
            }
            if (!contesto || sala.buscar(nombreLocal) == null) {
                throw new SalaException(Flujo.CU01_SALA_LLENA, "La sala no respondio. Revisa el codigo e intentalo otra vez.");
            }
        }
        conectarConLosDemas();
    }

    private void conectarConLosDemas() {
        List<JugadorEnSala> otros;
        synchronized (this) {
            otros = new java.util.ArrayList<JugadorEnSala>(sala.getJugadores());
        }
        for (JugadorEnSala j : otros) {
            if (j.isAnfitrion() || j.getNombre().equals(nombreLocal) || j.getDireccion().isEmpty()) {
                continue;
            }
            String[] hp = j.getDireccion().split(":");
            try {
                comunicacion.conectar(hp[0], Integer.parseInt(hp[1]));
            } catch (IOException | RuntimeException ex) {
                System.err.println("[Sala] No se pudo conectar con " + j.getNombre() + ": " + ex.getMessage());
            }
        }
    }

    // ------------------------------------------------------------ CU-02

    @Override
    public void iniciarPartida() throws SalaException {
        SalaDTO dto;
        synchronized (this) {
            new SalaAbierta().validar(null, sala);
            for (ValidacionInicio v : validacionesInicio) {
                v.validar(nombreLocal, sala);
            }
            sala.iniciar();
            enviar(TipoMensaje.INICIAR, sala.codificar());
            mensaje = "La partida empezo.";
            dto = sala.aDTO(nombreLocal, codigo, mensaje);
        }
        inicio.iniciar(dto.getJugadores());
        notificar(dto);
    }

    @Override
    public synchronized SalaDTO obtenerSala() {
        return sala.aDTO(nombreLocal, codigo, mensaje);
    }

    @Override
    public void agregarObservador(ObservadorSala observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    // ------------------------------------------------------------ mensajes de otros pares

    /** UNIRSE: nombre|color|avatar|direccion. Solo lo atiende el anfitrion, de uno en uno. */
    private void recibirSolicitud(MensajeDTO m) {
        if (!anfitrion) {
            return;
        }
        String[] p = m.getContenido().split("\\|", -1);
        if (p.length < 4) {
            return;
        }
        SalaDTO dto;
        synchronized (this) {
            String color = p[1].isEmpty() ? sala.primerColorLibre() : p[1];
            JugadorEnSala nuevo = new JugadorEnSala(p[0], color == null ? "" : color, p[2], p[3], false);
            try {
                for (ValidacionRegistro v : validacionesRegistro) {
                    v.validar(nuevo, sala);
                }
            } catch (SalaException ex) {
                enviar(TipoMensaje.SALA, "NO|" + p[0] + "|" + ex.getFlujo().name() + "|" + ex.getMessage());
                return;
            }
            sala.agregar(nuevo);
            mensaje = nuevo.getNombre() + " se unio a la sala.";
            enviar(TipoMensaje.SALA, "OK|" + sala.codificar());
            dto = sala.aDTO(nombreLocal, codigo, mensaje);
        }
        notificar(dto);
    }

    /** SALA: OK|capacidad|iniciada|lista  o  NO|destinatario|flujo|mensaje. */
    private void recibirSala(MensajeDTO m) {
        String[] p = m.getContenido().split("\\|", 4);
        if (p.length < 4 || anfitrion) {
            return;
        }
        SalaDTO dto = null;
        synchronized (this) {
            if ("NO".equals(p[0])) {
                if (p[1].equals(nombreLocal) && respuesta != null) {
                    Flujo flujo;
                    try {
                        flujo = Flujo.valueOf(p[2]);
                    } catch (IllegalArgumentException ex) {
                        flujo = Flujo.CU01_SALA_LLENA;
                    }
                    rechazo = new SalaException(flujo, p[3]);
                    respuesta.countDown();
                }
                return;
            }
            try {
                sala.reemplazar(Integer.parseInt(p[1]), "1".equals(p[2]), EstadoSala.decodificarLista(p[3]));
            } catch (NumberFormatException ex) {
                return;
            }
            if (respuesta != null && sala.buscar(nombreLocal) != null) {
                respuesta.countDown();
            }
            if (registrado) {
                mensaje = "Se unio un jugador. Hay " + sala.getJugadores().size() + " de " + sala.getCapacidad() + ".";
                dto = sala.aDTO(nombreLocal, codigo, mensaje);
            }
        }
        if (dto != null) {
            notificar(dto);
        }
    }

    /** INICIAR: capacidad|iniciada|lista. Todos empiezan con la misma lista que mando el anfitrion. */
    private void recibirInicio(MensajeDTO m) {
        String[] p = m.getContenido().split("\\|", 3);
        if (p.length < 3) {
            return;
        }
        SalaDTO dto;
        synchronized (this) {
            if (sala.isIniciada() || !registrado) {
                return;
            }
            sala.reemplazar(Integer.parseInt(p[0]), true, EstadoSala.decodificarLista(p[2]));
            if (sala.buscar(nombreLocal) == null) {
                return; // no quedo en la sala
            }
            mensaje = "La partida empezo.";
            dto = sala.aDTO(nombreLocal, codigo, mensaje);
        }
        inicio.iniciar(dto.getJugadores());
        notificar(dto);
    }

    // ------------------------------------------------------------ privados

    /** CU-01 alterno: si MySQL no responde, no se entra a la sala. */
    private void revisarBaseDeDatos() throws SalaException {
        try {
            perfiles.consultar(nombreLocal);
        } catch (NegocioException e) {
            throw new SalaException(Flujo.CU01_ERROR_PERFIL, e.getMessage() + " Revisa que MySQL este encendido"
                    + " y que exista db.properties.");
        }
    }

    private void enviar(TipoMensaje tipo, String contenido) {
        try {
            comunicacion.enviar(new MensajeDTO(tipo, nombreLocal, contenido));
        } catch (IOException ex) {
            System.err.println("[Sala] No se pudo enviar " + tipo + ": " + ex.getMessage());
        }
    }

    private void notificar(SalaDTO dto) {
        for (ObservadorSala o : observadores) {
            o.salaActualizada(dto);
        }
    }
}
