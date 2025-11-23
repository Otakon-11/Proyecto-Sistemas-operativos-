public class Proceso extends Thread {
    private int id;
    private int tiempoTotal;
    private int tiempoRestante;
    private int prioridad;
    private int tamanoMemoria; // [NUEVO]
    private String estado;

    private final Object candado = new Object();
    private boolean pausado = true;

    // [MODIFICADO] Constructor recibe tamanoMemoria
    public Proceso(int id, int tiempoTotal, int prioridad, int tamanoMemoria) {
        this.id = id;
        this.tiempoTotal = tiempoTotal;
        this.tiempoRestante = tiempoTotal;
        this.prioridad = prioridad;
        this.tamanoMemoria = tamanoMemoria;
        this.estado = "NUEVO";
    }

    @Override
    public void run() {
        while (tiempoRestante > 0) {
            synchronized (candado) {
                while (pausado) {
                    try {
                        candado.wait();
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }

            try {
                Thread.sleep(1000); 
            } catch (InterruptedException e) {
                return;
            }

            tiempoRestante--;
            if (tiempoRestante == 0) {
                estado = "TERMINADO";
            }
        }
    }

    public void reanudar() {
        synchronized (candado) {
            pausado = false;
            estado = "EJECUTANDO";
            candado.notify();
        }
    }

    public void pausar() {
        synchronized (candado) {
            pausado = true;
            estado = "LISTO";
        }
    }

    public int getPrioridad() { return prioridad; }
    public int getIdProceso() { return id; }
    public String getEstado() { return estado; }
    public int getTiempoRestante() { return tiempoRestante; }
    public int getTamanoMemoria() { return tamanoMemoria; } // [NUEVO]
    public boolean isTerminado() { return tiempoRestante == 0; }
}