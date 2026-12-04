package parchis.sala;

import parchis.dtos.JugadorDTO;

/** Un jugador inscrito en la sala, con la direccion donde escucha su computadora. */
class JugadorEnSala {

    private final String nombre;
    private final String color;
    private final String avatar;
    private final String direccion;
    private final boolean anfitrion;

    JugadorEnSala(String nombre, String color, String avatar, String direccion, boolean anfitrion) {
        this.nombre = nombre;
        this.color = color;
        this.avatar = avatar;
        this.direccion = direccion == null ? "" : direccion;
        this.anfitrion = anfitrion;
    }

    String getNombre() {
        return nombre;
    }

    String getColor() {
        return color;
    }

    String getAvatar() {
        return avatar;
    }

    String getDireccion() {
        return direccion;
    }

    boolean isAnfitrion() {
        return anfitrion;
    }

    JugadorDTO aDTO(String nombreLocal) {
        return new JugadorDTO(nombre, color, avatar, anfitrion, nombre.equals(nombreLocal));
    }

    /** nombre,color,avatar,direccion,anfitrion */
    String codificar() {
        return nombre + "," + color + "," + avatar + "," + direccion + "," + (anfitrion ? "1" : "0");
    }

    static JugadorEnSala decodificar(String texto) {
        String[] p = texto.split(",", -1);
        if (p.length < 5) {
            return null;
        }
        return new JugadorEnSala(p[0], p[1], p[2], p[3], "1".equals(p[4]));
    }
}
