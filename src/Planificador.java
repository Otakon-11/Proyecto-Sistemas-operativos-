import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Planificador {

    private final List<Proceso> colaListos = new ArrayList<>();
    private final Proceso[] cpus = new Proceso[2];

    public void agregarProceso(Proceso p) {
        p.start();

        for (int i = 0; i < 2; i++) {
            if (cpus[i] == null || cpus[i].isTerminado()) {
                asignarCpu(i, p);
                return;
            }
        }

        for (int i = 0; i < 2; i++) {
            if (p.getPrioridad() < cpus[i].getPrioridad()) {
                Proceso expulsado = cpus[i];
                expulsado.pausar();
                colaListos.add(expulsado);

                asignarCpu(i, p);
                return;
            }
        }

        colaListos.add(p);
        ordenarCola();
    }

    private void ordenarCola() {
        colaListos.sort(Comparator.comparingInt(Proceso::getPrioridad));
    }

    private void asignarCpu(int i, Proceso p) {
        cpus[i] = p;
        p.reanudar();
    }

    public Proceso getCpu(int i) { return cpus[i]; }

    public void revisarProcesosTerminados() {
        for (int i = 0; i < 2; i++) {
            if (cpus[i] != null && cpus[i].isTerminado()) {
                cpus[i] = null;

                if (!colaListos.isEmpty()) {
                    ordenarCola();
                    Proceso siguiente = colaListos.remove(0);
                    asignarCpu(i, siguiente);
                }
            }
        }
    }

    public List<Proceso> getColaListos() {
        return colaListos;
    }
}
