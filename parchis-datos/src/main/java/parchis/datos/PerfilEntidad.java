package parchis.datos;

/**
 * Fila de la tabla perfil. Solo la usan el DAO y PerfilBO: la presentacion nunca ve una entidad.
 */
public class PerfilEntidad {

    private final String nombre;
    private final String colorPreferido;
    private final String avatar;
    private final int partidasJugadas;
    private final int partidasGanadas;

    public PerfilEntidad(String nombre, String colorPreferido, String avatar, int partidasJugadas,
            int partidasGanadas) {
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
