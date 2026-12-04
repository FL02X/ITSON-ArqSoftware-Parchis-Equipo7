package parchis.interfaces;

/** Error de negocio del subsistema Sala; el flujo dice que alterno del caso de uso ocurrio. */
public class SalaException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Flujos alternos de CU-01 y CU-02. */
    public enum Flujo {
        CU01_NOMBRE_INVALIDO,
        CU01_NOMBRE_REPETIDO,
        CU01_COLOR_OCUPADO,
        CU01_SALA_LLENA,
        CU01_PARTIDA_INICIADA,
        CU01_ERROR_PERFIL,
        CU02_NO_ES_ANFITRION,
        CU02_FALTAN_JUGADORES
    }

    private final Flujo flujo;

    public SalaException(Flujo flujo, String mensaje) {
        super(mensaje);
        this.flujo = flujo;
    }

    public Flujo getFlujo() {
        return flujo;
    }
}
