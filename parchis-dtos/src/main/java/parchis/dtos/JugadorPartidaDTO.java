package parchis.dtos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Un jugador durante la partida con sus cuatro fichas (CU-03, CU-04).
 * Inmutable y serializable: viaja entre capas sin logica de negocio.
 */
public class JugadorPartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String color;
    private final String avatar;
    private final boolean local;
    private final boolean abandono;
    private final List<FichaDTO> fichas;

    public JugadorPartidaDTO(String nombre, String color, String avatar, boolean local, boolean abandono, List<FichaDTO> fichas) {
        this.nombre = nombre;
        this.color = color;
        this.avatar = avatar;
        this.local = local;
        this.abandono = abandono;
        this.fichas = fichas == null ? Collections.<FichaDTO>emptyList() : Collections.unmodifiableList(new ArrayList<FichaDTO>(fichas));
    }

    public String getNombre() {
        return nombre;
    }

    public String getColor() {
        return color;
    }

    public String getAvatar() {
        return avatar;
    }

    public boolean isLocal() {
        return local;
    }

    public boolean isAbandono() {
        return abandono;
    }

    public List<FichaDTO> getFichas() {
        return fichas;
    }

    /** Cuantas fichas tiene en la meta. */
    public int getFichasEnMeta() {
        int n = 0;
        for (FichaDTO f : fichas) {
            if (f.getEstado() == EstadoFicha.META) {
                n++;
            }
        }
        return n;
    }

}
