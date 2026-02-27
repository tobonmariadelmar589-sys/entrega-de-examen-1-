import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class CajaRegistradora extends JFrame {

    private final int[] denominaciones = {
        50000, 20000, 10000, 5000, 2000, 1000, 500, 200, 100, 50
    };

    private final String[] tipo = {
        "billete", "billete", "billete", "billete", "billete", "billete",
        "moneda",  "moneda",  "moneda",  "moneda"
    };

    private final int[] existencia = new int[denominaciones.length];

    private JComboBox<String> cmbDenominacion;
    private JTextField txtExistencia;
    private JTextField txtValorDevolver;
    private JButton btnActualizar;
    private JButton btnDevolver;
    private JTable tblResultado;
    private DefaultTableModel modeloTabla;

    public CajaRegistradora() {
        super("Caja registradora");
        initUI();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 420);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));
        JPanel panelNorte = crearPanelNorte();
        add(panelNorte, BorderLayout.NORTH);

        String[] columnas = {"Cantidad", "Presentacion", "Denominación"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblResultado = new JTable(modeloTabla);
        tblResultado.setFillsViewportHeight(true);
        add(new JScrollPane(tblResultado), BorderLayout.CENTER);

        ((JPanel) getContentPane()).setBorder(
            BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    private JPanel crearPanelNorte() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill   = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        panel.add(new JLabel("Denominación"), c);

        String[] items = new String[denominaciones.length];
        for (int i = 0; i < denominaciones.length; i++) {
            items[i] = String.valueOf(denominaciones[i]);
        }
        cmbDenominacion = new JComboBox<>(items);
        c.gridx = 1; c.weightx = 1;
        panel.add(cmbDenominacion, c);

        btnActualizar = new JButton("Actualizar Existencia");
        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        panel.add(btnActualizar, c);

        txtExistencia = new JTextField(8);
        c.gridx = 1; c.weightx = 1;
        panel.add(txtExistencia, c);

        c.gridx = 0; c.gridy = 2; c.weightx = 0;
        panel.add(new JLabel("Valor a Devolver"), c);

        txtValorDevolver = new JTextField(10);
        c.gridx = 1; c.weightx = 1;
        panel.add(txtValorDevolver, c);

        btnDevolver = new JButton("Devolver");
        c.gridx = 2; c.weightx = 0;
        panel.add(btnDevolver, c);

        btnActualizar.addActionListener(e -> actualizarExistencia());
        btnDevolver.addActionListener(e -> calcularDevolucion());

        cmbDenominacion.addActionListener(e -> {
            int idx = cmbDenominacion.getSelectedIndex();
            txtExistencia.setText(String.valueOf(existencia[idx]));
        });

        txtExistencia.setText(String.valueOf(existencia[0]));

        return panel;
    }

    private void actualizarExistencia() {
        try {
            int valor = Integer.parseInt(txtExistencia.getText().trim());
            if (valor < 0) throw new NumberFormatException();
            int idx = cmbDenominacion.getSelectedIndex();
            existencia[idx] = valor;
            JOptionPane.showMessageDialog(this,
                "Existencia actualizada: " + denominaciones[idx] +
                " → " + valor + " unidades",
                "Información", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Ingrese un número entero positivo para la existencia.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calcularDevolucion() {
    
        modeloTabla.setRowCount(0);

        int valorDevolver;
        try {
            valorDevolver = Integer.parseInt(txtValorDevolver.getText().trim());
            if (valorDevolver <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Ingrese un valor a devolver válido (entero positivo).",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int restante = valorDevolver;

        for (int i = 0; i < denominaciones.length; i++) {
            if (restante <= 0) break;

            int necesarias = restante / denominaciones[i];

            int usadas = Math.min(necesarias, existencia[i]);

            if (usadas > 0) {
                restante -= usadas * denominaciones[i];
       
                modeloTabla.addRow(new Object[]{
                    usadas,
                    tipo[i],
                    denominaciones[i]
                });
            }
        }

        if (restante > 0) {
            JOptionPane.showMessageDialog(this,
                "No hay suficiente efectivo en caja para completar la\n" +
                "devolución. Faltan: $" + restante,
                "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new CajaRegistradora().setVisible(true));
    }
}
