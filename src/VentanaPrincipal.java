import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private DefaultTableModel modeloTabla;
    private JTable tablaProcesos;
    private JLabel lblCpu1, lblCpu2;
    private JProgressBar barraMemoria;

    private int contadorProcesos = 1;
    private JTextField txtPrioridad;
    private JTextField txtTiempo;
    private JTextField txtMemoria;

    private Planificador planificador = new Planificador();
    private List<Proceso> listaProcesos = new ArrayList<>();
    
    private boolean simulacionIniciada = false; 
    private final int MEMORIA_TOTAL = 1024; 

    public VentanaPrincipal() {

        setTitle("Simulador Prioridad Preemptivo");
        setSize(850, 650);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

    
        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Estado", "T. Restante", "Prioridad", "Memoria (MB)"},
                0
        );

        tablaProcesos = new JTable(modeloTabla);
        JScrollPane sp = new JScrollPane(tablaProcesos);
        sp.setBounds(20, 20, 500, 300);
        add(sp);

        
        int xControls = 540;
        
        JLabel lblP = new JLabel("Prioridad:");
        lblP.setBounds(xControls, 40, 100, 30);
        add(lblP);

        txtPrioridad = new JTextField();
        txtPrioridad.setBounds(xControls + 80, 40, 100, 30);
        add(txtPrioridad);

        
        JLabel lblT = new JLabel("Tiempo:");
        lblT.setBounds(xControls, 90, 100, 30);
        add(lblT);

        txtTiempo = new JTextField();
        txtTiempo.setBounds(xControls + 80, 90, 100, 30);
        add(txtTiempo);

        JLabel lblM = new JLabel("Memoria:");
        lblM.setBounds(xControls, 140, 100, 30);
        add(lblM);

        txtMemoria = new JTextField();
        txtMemoria.setBounds(xControls + 80, 140, 100, 30);
        add(txtMemoria);

        
        JButton btnAgregar = new JButton("Agregar Proceso");
        btnAgregar.setBounds(xControls, 200, 200, 40);
        add(btnAgregar);
        btnAgregar.addActionListener(e -> agregarProceso());

        
        JButton btnIniciar = new JButton("INICIAR SIMULACIÓN");
        btnIniciar.setBounds(xControls, 260, 200, 40);
        btnIniciar.setBackground(new Color(144, 238, 144)); // Verde claro
        add(btnIniciar);
        btnIniciar.addActionListener(e -> iniciarSimulacion());

        
        
        
        lblCpu1 = new JLabel("CPU1: [Libre]");
        lblCpu1.setOpaque(true);
        lblCpu1.setBackground(Color.LIGHT_GRAY);
        lblCpu1.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        lblCpu1.setHorizontalAlignment(SwingConstants.CENTER);
        lblCpu1.setBounds(20, 340, 240, 50);
        add(lblCpu1);

        lblCpu2 = new JLabel("CPU2: [Libre]");
        lblCpu2.setOpaque(true);
        lblCpu2.setBackground(Color.LIGHT_GRAY);
        lblCpu2.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        lblCpu2.setHorizontalAlignment(SwingConstants.CENTER);
        lblCpu2.setBounds(280, 340, 240, 50);
        add(lblCpu2);

        
        JLabel lblRam = new JLabel("Uso de Memoria RAM (Total: " + MEMORIA_TOTAL + " MB):");
        lblRam.setBounds(20, 410, 300, 20);
        add(lblRam);

        barraMemoria = new JProgressBar(0, MEMORIA_TOTAL);
        barraMemoria.setBounds(20, 435, 500, 30);
        barraMemoria.setStringPainted(true); 
        barraMemoria.setForeground(new Color(100, 149, 237)); 
        add(barraMemoria);

        
        new Timer(100, e -> actualizarSimulacion()).start();

        setLocationRelativeTo(null); 
        setVisible(true);
    }

    private void agregarProceso() {
        try {
            int prioridad = Integer.parseInt(txtPrioridad.getText());
            int tiempo = Integer.parseInt(txtTiempo.getText());
            int memoria = Integer.parseInt(txtMemoria.getText()); 

            
            if (memoria > MEMORIA_TOTAL) {
                JOptionPane.showMessageDialog(this, "El proceso excede la memoria total.");
                return;
            }

            Proceso p = new Proceso(contadorProcesos++, tiempo, prioridad, memoria);
            listaProcesos.add(p);

            if (simulacionIniciada) {
                planificador.agregarProceso(p);
            } 
            
            txtPrioridad.setText("");
            txtTiempo.setText("");
            txtMemoria.setText("");
            
            actualizarTabla(); 

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese datos numéricos válidos.");
        }
    }

    private void iniciarSimulacion() {
        if (simulacionIniciada) return; 

        simulacionIniciada = true;

        for (Proceso p : listaProcesos) {
            if (p.getEstado().equals("NUEVO")) {
                planificador.agregarProceso(p);
            }
        }
    }

    private void actualizarSimulacion() {
        if (simulacionIniciada) {
            planificador.revisarProcesosTerminados();
        }

        actualizarTabla();
        actualizarBarraMemoria(); 
        actualizarCpus();
    }
    
    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (Proceso p : listaProcesos) {
            modeloTabla.addRow(new Object[]{
                    p.getIdProceso(),
                    p.getEstado(),
                    p.getTiempoRestante(),
                    p.getPrioridad(),
                    p.getTamanoMemoria() + " MB"
            });
        }
    }

    private void actualizarBarraMemoria() {
        int memoriaUsada = 0;
        
        for (Proceso p : listaProcesos) {
            if (!p.isTerminado()) {
                memoriaUsada += p.getTamanoMemoria();
            }
        }
        
        barraMemoria.setValue(memoriaUsada);
        barraMemoria.setString(memoriaUsada + " MB / " + MEMORIA_TOTAL + " MB");
        
        if (memoriaUsada > MEMORIA_TOTAL * 0.8) {
            barraMemoria.setForeground(Color.RED);
        } else {
            barraMemoria.setForeground(new Color(100, 149, 237));
        }
    }
    
    private void actualizarCpus() {
        Proceso c1 = planificador.getCpu(0);
        Proceso c2 = planificador.getCpu(1);

        if (c1 != null) {
            lblCpu1.setText("<html><center>CPU 1<br><b>Proceso " + c1.getIdProceso() + "</b></center></html>");
            lblCpu1.setBackground(new Color(255, 100, 100)); 
        } else {
            lblCpu1.setText("CPU 1: [Libre]");
            lblCpu1.setBackground(Color.LIGHT_GRAY);
        }

        if (c2 != null) {
            lblCpu2.setText("<html><center>CPU 2<br><b>Proceso " + c2.getIdProceso() + "</b></center></html>");
            lblCpu2.setBackground(new Color(255, 100, 100));
        } else {
            lblCpu2.setText("CPU 2: [Libre]");
            lblCpu2.setBackground(Color.LIGHT_GRAY);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        
        SwingUtilities.invokeLater(VentanaPrincipal::new);
    }
}