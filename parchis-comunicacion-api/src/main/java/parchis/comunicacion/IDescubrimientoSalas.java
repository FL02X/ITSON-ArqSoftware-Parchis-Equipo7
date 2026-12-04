package parchis.comunicacion;

import java.io.IOException;

/**
 * Encuentra una sala en la red local a partir de su codigo (CU-01), sin servidor central:
 * la computadora que creo la sala contesta cuando alguien pregunta por su codigo.
 */
public interface IDescubrimientoSalas {

    /** La computadora anfitriona anuncia su sala: contesta a quien pregunte por este codigo. */
    void anunciar(String codigo, int puertoSala) throws IOException;

    /** Pregunta en la red local por el codigo. Regresa "ip:puerto" de la sala o null si nadie contesta. */
    String buscar(String codigo) throws IOException;

    void detener();
}
