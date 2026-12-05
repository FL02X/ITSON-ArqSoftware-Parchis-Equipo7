package parchis.reglas;

import parchis.dtos.EstadoJuegoDTO;
import parchis.dtos.FasePartida;
import parchis.dtos.JugadorDTO;
import parchis.dtos.JugadorPartidaDTO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * Estado de una partida y sus reglas (CU-03, CU-04, CU-05).
 *
 * <p>Es determinista: si dos computadoras le aplican las mismas acciones en el mismo orden
 * (dado, mover, abandonar), quedan exactamente iguales. Por eso el valor del dado viaja
 * en el mensaje y cada accion lleva un numero consecutivo.</p>
 */
class Partida {

    private final List<JugadorPartida> jugadores = new ArrayList<JugadorPartida>();
    private final List<ReglaMovimiento> reglas = Arrays.<ReglaMovimiento>asList(
            new FichaEnJuego(), new SinBarreraEnElCamino());
    private final List<RestriccionTurno> restricciones = Arrays.<RestriccionTurno>asList(
            new ObligaSalirConCinco(), new ObligaAbrirBarreraConDobles());

    private int turno;
    private FasePartida fase = FasePartida.LANZAR_DADO;
    private Tirada tirada;
    private int dobles;
    private int pasosPendientes;
    private boolean pasosSonPremio;
    private final LinkedList<Integer> premios = new LinkedList<Integer>();
    private Ficha ultimaMovida;
    private int numeroAccion;
    private long reloj;
    private String ganador;
    private String mensaje = "";

    /** Los jugadores juegan en el orden de los colores del tablero: Amarillo, Azul, Rojo, Verde. */
    Partida(List<JugadorDTO> inscritos) {
        List<JugadorDTO> orden = new ArrayList<JugadorDTO>(inscritos);
        Collections.sort(orden, new Comparator<JugadorDTO>() {
            @Override
            public int compare(JugadorDTO a, JugadorDTO b) {
                return Tablero.COLORES.indexOf(a.getColor()) - Tablero.COLORES.indexOf(b.getColor());
            }
        });
        for (JugadorDTO j : orden) {
            jugadores.add(new JugadorPartida(j.getNombre(), j.getColor(), j.getAvatar(), j.isLocal()));
        }
        mensaje = "Empieza " + enTurno().getNombre() + ". Con un 5 se saca una ficha de casa.";
    }

    // ------------------------------------------------------------ consultas

    JugadorPartida enTurno() {
        return jugadores.get(turno);
    }

    JugadorPartida jugador(String nombre) {
        for (JugadorPartida j : jugadores) {
            if (j.getNombre().equals(nombre)) {
                return j;
            }
        }
        return null;
    }

    FasePartida getFase() {
        return fase;
    }

    int getNumeroAccion() {
        return numeroAccion;
    }

    String getGanador() {
        return ganador;
    }

    boolean terminada() {
        return fase == FasePartida.TERMINADA;
    }

    /** Fichas en el lugar de ese avance: en el anillo, de cualquier color; en el pasillo, solo de ese color. */
    List<Ficha> ocupantes(String color, int avance) {
        List<Ficha> res = new ArrayList<Ficha>();
        if (Tablero.enAnillo(avance)) {
            int casilla = Tablero.casilla(color, avance);
            for (JugadorPartida j : jugadores) {
                for (Ficha f : j.getFichas()) {
                    if (f.enAnillo() && f.casilla() == casilla) {
                        res.add(f);
                    }
                }
            }
        } else if (Tablero.enPasillo(avance)) {
            JugadorPartida duenio = porColor(color);
            if (duenio != null) {
                for (Ficha f : duenio.getFichas()) {
                    if (f.getAvance() == avance) {
                        res.add(f);
                    }
                }
            }
        }
        return res;
    }

    /** True si la ficha forma barrera con otra de su mismo color. */
    boolean esBarreraPropia(Ficha ficha) {
        List<Ficha> aqui = ocupantes(ficha.getColor(), ficha.getAvance());
        if (aqui.size() < 2) {
            return false;
        }
        for (Ficha f : aqui) {
            if (!f.getColor().equals(ficha.getColor())) {
                return false;
            }
        }
        return true;
    }

    /** Fichas del jugador en turno que puede mover ahora (vacia si no le toca mover). */
    List<Ficha> movibles() {
        if (fase != FasePartida.MOVER_FICHA) {
            return Collections.emptyList();
        }
        return calcularMovibles(enTurno(), pasosPendientes, pasosSonPremio ? null : tirada);
    }

    // ------------------------------------------------------------ acciones

    /** CU-03: aplica los dos dados del jugador en turno. */
    void aplicarDado(Tirada t) {
        numeroAccion++;
        JugadorPartida j = enTurno();
        tirada = t;
        premios.clear();
        dobles = t.dobles() ? dobles + 1 : 0;
        if (dobles == Tablero.DOBLES_CASTIGO) {
            castigarTresDobles(j);
            return;
        }
        List<Ficha> opciones = calcularMovibles(j, t.pasos(), t);
        if (opciones.isEmpty()) {
            if (t.dobles()) {
                mensaje = j.getNombre() + " saco " + t + " (dobles) y no puede mover: vuelve a lanzar.";
                fase = FasePartida.LANZAR_DADO;
            } else {
                mensaje = j.getNombre() + " saco " + t + " y no puede mover ninguna ficha.";
                pasarTurno();
                mensaje += " Le toca a " + enTurno().getNombre() + ".";
            }
            return;
        }
        pasosPendientes = t.pasos();
        pasosSonPremio = false;
        fase = FasePartida.MOVER_FICHA;
        mensaje = j.getNombre() + " saco " + t + ". Elige una ficha para mover.";
    }

    /** CU-03: mueve una ficha del jugador en turno con los pasos pendientes. */
    boolean aplicarMovimiento(int numeroFicha) {
        JugadorPartida j = enTurno();
        Ficha ficha = j.ficha(numeroFicha);
        if (ficha == null || !movibles().contains(ficha)) {
            return false;
        }
        numeroAccion++;
        StringBuilder texto = new StringBuilder();
        if (ficha.enCasa()) {
            sacarDeCasa(j, ficha, texto);
        } else {
            avanzar(j, ficha, pasosPendientes, texto);
        }
        ultimaMovida = ficha;
        if (j.gano()) {
            terminar(j.getNombre());
            mensaje = texto + " " + j.getNombre() + " metio sus 4 fichas y gano la partida.";
            return true;
        }
        continuar(j, texto);
        mensaje = texto.toString().trim();
        return true;
    }

    /** CU-04: el jugador sale de la partida; si solo queda uno, ese gana (CU-05). */
    boolean abandonar(String nombre) {
        JugadorPartida j = jugador(nombre);
        if (j == null || j.isAbandono() || terminada()) {
            return false;
        }
        boolean eraSuTurno = enTurno() == j;
        j.abandonar();
        List<JugadorPartida> activos = activos();
        mensaje = nombre + " abandono la partida.";
        if (activos.size() == 1) {
            terminar(activos.get(0).getNombre());
            mensaje += " " + ganador + " gana por ser el ultimo jugador.";
            return true;
        }
        if (eraSuTurno) {
            pasarTurno();
            mensaje += " Le toca a " + enTurno().getNombre() + ".";
        }
        return true;
    }

    // ------------------------------------------------------------ movimiento

    /** tirada es null cuando los pasos son un premio de 20 o 10: no se sale de casa ni hay restricciones. */
    private List<Ficha> calcularMovibles(JugadorPartida j, int pasos, Tirada t) {
        boolean esPremio = t == null;
        List<Ficha> candidatas = new ArrayList<Ficha>();
        for (Ficha f : j.getFichas()) {
            if (f.enCasa()) {
                if (!esPremio && t.permiteSalir() && puedeSalir(f)) {
                    candidatas.add(f);
                }
            } else if (puedeAvanzar(f, pasos)) {
                candidatas.add(f);
            }
        }
        if (esPremio) {
            return candidatas;
        }
        for (RestriccionTurno r : restricciones) {
            candidatas = r.filtrar(this, j, t, candidatas);
        }
        return candidatas;
    }

    private boolean puedeAvanzar(Ficha f, int pasos) {
        for (ReglaMovimiento r : reglas) {
            if (!r.permite(this, f, pasos)) {
                return false;
            }
        }
        return true;
    }

    /** Se sale a la casilla de salida si hay lugar, o si uno de los dos ocupantes es rival (se lo come). */
    private boolean puedeSalir(Ficha f) {
        List<Ficha> enSalida = ocupantes(f.getColor(), 0);
        return enSalida.size() < 2 || rivalMasReciente(enSalida, f.getColor()) != null;
    }

    private void sacarDeCasa(JugadorPartida j, Ficha ficha, StringBuilder texto) {
        List<Ficha> enSalida = ocupantes(ficha.getColor(), 0);
        texto.append(j.getNombre()).append(" saco la ficha ").append(ficha.getNumero() + 1).append(" de casa.");
        if (enSalida.size() >= 2) {
            Ficha victima = rivalMasReciente(enSalida, ficha.getColor());
            comer(j, victima, texto);
        }
        ficha.mover(0, ++reloj);
    }

    private void avanzar(JugadorPartida j, Ficha ficha, int pasos, StringBuilder texto) {
        int destino = Math.min(ficha.getAvance() + pasos, Tablero.META);
        texto.append(j.getNombre()).append(" movio la ficha ").append(ficha.getNumero() + 1)
                .append(pasosSonPremio ? " " + pasos + " casillas de premio" : "")
                .append(destino == Tablero.META ? " a la meta (+" + Tablero.PREMIO_META + ")." : ".");
        if (Tablero.enAnillo(destino)) {
            int casilla = Tablero.casilla(ficha.getColor(), destino);
            List<Ficha> aqui = ocupantes(ficha.getColor(), destino);
            if (aqui.size() == 1 && !aqui.get(0).getColor().equals(ficha.getColor())
                    && !Tablero.esSeguro(casilla)) {
                comer(j, aqui.get(0), texto);
            }
        }
        ficha.mover(destino, ++reloj);
        if (destino == Tablero.META) {
            premios.add(Tablero.PREMIO_META);
        }
    }

    private void comer(JugadorPartida j, Ficha victima, StringBuilder texto) {
        JugadorPartida duenio = porColor(victima.getColor());
        victima.aCasa();
        premios.add(Tablero.PREMIO_COMER);
        texto.append(" Se comio una ficha de ").append(duenio == null ? victima.getColor() : duenio.getNombre())
                .append(" (+").append(Tablero.PREMIO_COMER).append(").");
    }

    /** Despues de mover: cobra los premios pendientes, repite con 6 o pasa el turno. */
    private void continuar(JugadorPartida j, StringBuilder texto) {
        while (!premios.isEmpty()) {
            int premio = premios.removeFirst();
            if (!calcularMovibles(j, premio, null).isEmpty()) {
                pasosPendientes = premio;
                pasosSonPremio = true;
                fase = FasePartida.MOVER_FICHA;
                texto.append(" Elige una ficha para avanzar ").append(premio).append(" de premio.");
                return;
            }
            texto.append(" No puede usar el premio de ").append(premio).append(".");
        }
        if (tirada != null && tirada.dobles()) {
            fase = FasePartida.LANZAR_DADO;
            texto.append(" Saco dobles: vuelve a lanzar.");
        } else {
            pasarTurno();
            texto.append(" Le toca a ").append(enTurno().getNombre()).append(".");
        }
    }

    /** Tres dobles seguidos: la ultima ficha movida regresa a casa, salvo si ya esta en el pasillo o la meta. */
    private void castigarTresDobles(JugadorPartida j) {
        StringBuilder texto = new StringBuilder(j.getNombre() + " saco tres dobles seguidos.");
        if (ultimaMovida != null && ultimaMovida.enAnillo()) {
            ultimaMovida.aCasa();
            texto.append(" Su ficha ").append(ultimaMovida.getNumero() + 1).append(" regresa a casa.");
        }
        pasarTurno();
        texto.append(" Le toca a ").append(enTurno().getNombre()).append(".");
        mensaje = texto.toString();
    }

    private void pasarTurno() {
        int n = jugadores.size();
        for (int i = 1; i <= n; i++) {
            int siguiente = (turno + i) % n;
            if (!jugadores.get(siguiente).isAbandono()) {
                turno = siguiente;
                break;
            }
        }
        fase = FasePartida.LANZAR_DADO;
        dobles = 0;
        premios.clear();
        ultimaMovida = null;
        pasosPendientes = 0;
    }

    private void terminar(String nombreGanador) {
        ganador = nombreGanador;
        fase = FasePartida.TERMINADA;
        premios.clear();
        pasosPendientes = 0;
    }

    private Ficha rivalMasReciente(List<Ficha> fichas, String color) {
        Ficha elegida = null;
        for (Ficha f : fichas) {
            if (!f.getColor().equals(color) && (elegida == null || f.getLlegada() > elegida.getLlegada())) {
                elegida = f;
            }
        }
        return elegida;
    }

    private JugadorPartida porColor(String color) {
        for (JugadorPartida j : jugadores) {
            if (j.getColor().equals(color)) {
                return j;
            }
        }
        return null;
    }

    private List<JugadorPartida> activos() {
        List<JugadorPartida> res = new ArrayList<JugadorPartida>();
        for (JugadorPartida j : jugadores) {
            if (!j.isAbandono()) {
                res.add(j);
            }
        }
        return res;
    }

    // ------------------------------------------------------------ DTO

    EstadoJuegoDTO aDTO(String mensajeExtra) {
        List<JugadorPartidaDTO> dtos = new ArrayList<JugadorPartidaDTO>();
        for (JugadorPartida j : jugadores) {
            dtos.add(j.aDTO());
        }
        List<Integer> movibles = new ArrayList<Integer>();
        for (Ficha f : movibles()) {
            movibles.add(f.getNumero());
        }
        String texto = mensajeExtra == null ? mensaje : mensajeExtra;
        return new EstadoJuegoDTO(dtos, enTurno().getNombre(), tirada == null ? 0 : tirada.getDado1(),
                tirada == null ? 0 : tirada.getDado2(), fase, pasosPendientes, movibles, ganador, texto);
    }

    /** Jugadores ordenados para la tabla de resultados: ganador, luego por fichas en meta y avance. */
    List<JugadorPartida> clasificacion() {
        List<JugadorPartida> orden = new ArrayList<JugadorPartida>(jugadores);
        Collections.sort(orden, new Comparator<JugadorPartida>() {
            @Override
            public int compare(JugadorPartida a, JugadorPartida b) {
                if (a.getNombre().equals(ganador)) {
                    return -1;
                }
                if (b.getNombre().equals(ganador)) {
                    return 1;
                }
                if (a.isAbandono() != b.isAbandono()) {
                    return a.isAbandono() ? 1 : -1;
                }
                if (a.fichasEnMeta() != b.fichasEnMeta()) {
                    return b.fichasEnMeta() - a.fichasEnMeta();
                }
                return b.avanceTotal() - a.avanceTotal();
            }
        });
        return orden;
    }
}
