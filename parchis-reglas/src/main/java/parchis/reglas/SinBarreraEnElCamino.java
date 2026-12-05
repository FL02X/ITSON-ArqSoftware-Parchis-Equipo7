package parchis.reglas;

/** Ninguna ficha puede pasar por una barrera (dos fichas en la misma casilla) ni caer en ella. */
class SinBarreraEnElCamino implements ReglaMovimiento {

    @Override
    public boolean permite(Partida partida, Ficha ficha, int pasos) {
        for (int s = 1; s <= pasos; s++) {
            int avance = ficha.getAvance() + s;
            if (avance >= Tablero.META) {
                return true;
            }
            if (partida.ocupantes(ficha.getColor(), avance).size() >= 2) {
                return false;
            }
        }
        return true;
    }
}
