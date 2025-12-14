package virtuallab;

import javax.swing.*;
import java.awt.*;

/**
 * pH Neutralization Calculator (strong acid + strong base)
 * Simple calculation: after mixing, compute resulting [H+] and pH.
 */
public class PhNeutralizationPanel extends ExperimentPanel {

    public PhNeutralizationPanel(User user) {
        super(user, "pH Neutralization");
        init();
    }

    private void init() {
        setLayout(new BorderLayout(8,8));
        JPanel ctrl = new JPanel(new GridBagLayout());
        var gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; ctrl.add(new JLabel("Acid: Molarity (M)"), gbc);
        gbc.gridx = 1; JTextField acidM = new JTextField("0.1",8); ctrl.add(acidM, gbc);
        gbc.gridx = 0; gbc.gridy = 1; ctrl.add(new JLabel("Acid Volume (L)"), gbc);
        gbc.gridx = 1; JTextField acidV = new JTextField("0.05",8); ctrl.add(acidV, gbc);

        gbc.gridx = 0; gbc.gridy = 2; ctrl.add(new JLabel("Base: Molarity (M)"), gbc);
        gbc.gridx = 1; JTextField baseM = new JTextField("0.1",8); ctrl.add(baseM, gbc);
        gbc.gridx = 0; gbc.gridy = 3; ctrl.add(new JLabel("Base Volume (L)"), gbc);
        gbc.gridx = 1; JTextField baseV = new JTextField("0.05",8); ctrl.add(baseV, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton calc = new JButton("Calculate pH");
        ctrl.add(calc, gbc);

        add(ctrl, BorderLayout.NORTH);

        JTextArea result = new JTextArea(6, 40);
        result.setEditable(false);
        add(new JScrollPane(result), BorderLayout.CENTER);

        calc.addActionListener(e -> {
            try {
                double Ma = Double.parseDouble(acidM.getText());
                double Va = Double.parseDouble(acidV.getText());
                double Mb = Double.parseDouble(baseM.getText());
                double Vb = Double.parseDouble(baseV.getText());

                double molesH = Ma * Va; // strong acid -> H+
                double molesOH = Mb * Vb; // strong base -> OH-
                double totalVol = Va + Vb;

                StringBuilder sb = new StringBuilder();
                sb.append(String.format("Acid moles (H+): %.6f\n", molesH));
                sb.append(String.format("Base moles (OH-): %.6f\n", molesOH));

                if (Math.abs(molesH - molesOH) < 1e-9) {
                    sb.append("Exact neutralization — pH = 7.00 (neutral at 25°C)\n");
                } else if (molesH > molesOH) {
                    double excessH = molesH - molesOH;
                    double concH = excessH / totalVol;
                    double pH = -Math.log10(concH);
                    sb.append(String.format("Excess H+. [H+] = %.6e M -> pH = %.3f\n", concH, pH));
                } else {
                    double excessOH = molesOH - molesH;
                    double concOH = excessOH / totalVol;
                    double concH = 1e-14 / concOH; // water autoionization approximation at 25°C
                    double pH = -Math.log10(concH);
                    sb.append(String.format("Excess OH-. [OH-] = %.6e M -> pH = %.3f\n", concOH, pH));
                }

                sb.append(String.format("Total volume: %.4f L\n", totalVol));
                result.setText(sb.toString());

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid numbers");
            }
        });
    }
}
