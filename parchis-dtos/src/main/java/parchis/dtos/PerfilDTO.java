package parchis.dtos;

import java.io.Serializable;

/**
 * Perfil y estadisticas de un jugador guardados en MySQL (CU-01, CU-05).
 * Inmutable y serializable: viaja entre capas sin logica de negocio.
 */
public class PerfilDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String colorPreferido;
    private final String avatar;
    private final int partidasJugadas;
    private final int partidasGanadas;

    public PerfilDTO(String nombre, String colorPreferido, String avatar, int partidasJugadas, int partidasGanadas) {
        this.nombre = nombre;
        this.colorPreferido = colorPreferido;
        this.avatar = avatar;
        this.partidasJugadas = partidasJugadas;
        this.partidasGanadas = partidasGanadas;
    }

    public String getNombre() {
        return nombre;
    }

    public String getColorPreferido() {
        return colorPreferido;
    }

    public String getAvatar() {
        return avatar;
    }

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public int getPartidasGanadas() {
        return partidasGanadas;
    }

}
