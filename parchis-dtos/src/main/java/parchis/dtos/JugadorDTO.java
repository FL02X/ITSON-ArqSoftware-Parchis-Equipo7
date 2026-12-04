package parchis.dtos;

import java.io.Serializable;

/**
 * Un jugador inscrito en la sala (CU-01).
 * Inmutable y serializable: viaja entre capas sin logica de negocio.
 */
public class JugadorDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String color;
    private final String avatar;
    private final boolean anfitrion;
    private final boolean local;

    public JugadorDTO(String nombre, String color, String avatar, boolean anfitrion, boolean local) {
        this.nombre = nombre;
        this.color = color;
        this.avatar = avatar;
        this.anfitrion = anfitrion;
        this.local = local;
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

    public boolean isAnfitrion() {
        return anfitrion;
    }

    public boolean isLocal() {
        return local;
    }

    @Override
    public String toString() {
        return nombre + " (" + color + ")";
    }

}
