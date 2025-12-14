package virtuallab;

import javax.swing.*;
import java.awt.*;

/**
 * Electrolysis of Water Experiment
 * Computes moles & volume of H2 and O2 produced using:
 * Faraday's Law → moles = (I * t) / (n * F)
 * For water:
 * 2H2O → 2H2 + O2
 * n(H2) = 2 mol e− per mol H2
 * n(O2) = 4 mol e− per mol O2
 */
public class ElectrolysisPanel extends ExperimentPanel {

    private static final double FARADAY = 96485.332; // Coulombs per mole e−
    private static final double R = 0.082057; // Ideal gas constant L·atm/mol·K

    public ElectrolysisPanel(User user) {
        super(user, "Electrolysis of Water");
        init();
    }

    private void init() {
        setLayout(new BorderLayout(10,10));
        JPanel root = new JPanel(new GridBagLayout());
        var gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx=0; gbc.gridy=0; root.add(new JLabel("Current (Amps):"), gbc);
        gbc.gridx=1; JTextField I = new JTextField("2.0",10); root.add(I, gbc);

        gbc.gridx=0; gbc.gridy=1; root.add(new JLabel("Time (seconds):"), gbc);
        gbc.gridx=1; JTextField t = new JTextField("600",10); root.add(t, gbc);

        gbc.gridx=0; gbc.gridy=2; root.add(new JLabel("Temperature (°C):"), gbc);
        gbc.gridx=1; JTextField T = new JTextField("25",10); root.add(T, gbc);

        JButton compute = new JButton("Compute Gas Production");
        gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2;
        root.add(compute, gbc);

        JTextArea out = new JTextArea(10, 35);
        out.setEditable(false);
        gbc.gridy=4;
        root.add(new JScrollPane(out), gbc);

        add(root, BorderLayout.CENTER);

        compute.addActionListener(e -> {
            try {
                double current = Double.parseDouble(I.getText());
                double time = Double.parseDouble(t.getText());
                double tempC = Double.parseDouble(T.getText());
                double tempK = tempC + 273.15;

                double charge = current * time;          // Q = I * t
                double molElec = charge / FARADAY;      // mol e−

                double molH2 = molElec / 2.0;           // 2 e− per mol H2
                double molO2 = molElec / 4.0;           // 4 e− per mol O2

                double volH2 = molH2 * R * tempK;       // Using PV=nRT (assume 1 atm)
                double volO2 = molO2 * R * tempK;

                out.setText(String.format(
                        "Charge passed: %.2f C\n" +
                                "Moles of e−: %.6f mol\n\n" +
                                "H2 Produced:\n" +
                                "  Moles: %.6f mol\n" +
                                "  Volume: %.4f L (at 1 atm)\n\n" +
                                "O2 Produced:\n" +
                                "  Moles: %.6f mol\n" +
                                "  Volume: %.4f L (at 1 atm)\n",
                        charge, molElec,
                        molH2, volH2,
                        molO2, volO2));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input values");
            }
        });
    }
}
