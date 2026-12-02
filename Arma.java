package spiderrun.entidades;

public class Arma {

    private int cargadorMaximo = 12;
    private int balasCargador = 12;
    private int municionReserva = 48;

    private boolean recargando = false;
    private long tiempoRecarga = 0;

    public boolean disparar() {
        if (recargando || balasCargador <= 0) {
            return false;
        }

        balasCargador--;
        return true;
    }

    public void recargar() {
        if (recargando || balasCargador == cargadorMaximo
                || municionReserva <= 0) {
            return;
        }

        recargando = true;
        tiempoRecarga = System.currentTimeMillis();
    }

    public void actualizar() {
        if (!recargando) {
            return;
        }

        if (System.currentTimeMillis() - tiempoRecarga >= 2000) {
            int necesarias = cargadorMaximo - balasCargador;
            int recargadas = Math.min(necesarias, municionReserva);

            balasCargador += recargadas;
            municionReserva -= recargadas;

            recargando = false;
        }
    }

    public int getBalasCargador() {
        return balasCargador;
    }

    public int getMunicionReserva() {
        return municionReserva;
    }

    public boolean estaRecargando() {
        return recargando;
    }
    public void agregarMunicion(int cantidad) {
        municionReserva += cantidad;
    }
}
