package virtuallab;

import javax.swing.*;
import java.awt.*;

/**
 * Simple Circuit calculator: I = V / R and a little animated bulb intensity.
 */
public class CircuitPanel extends ExperimentPanel {
    private Timer timer;
    private double current = 0;
    private double targetCurrent = 0;
    private JPanel canvas;

    public CircuitPanel(User user) {
        super(user, "Circuit");
        init();
    }

    private void init() {
        setLayout(new BorderLayout(8,8));
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 8,8));
        ctrl.add(new JLabel("Voltage (V):"));
        JTextField vField = new JTextField("5.0",5);
        ctrl.add(vField);

        ctrl.add(new JLabel("Resistance (Ω):"));
        JTextField rField = new JTextField("10.0",5);
        ctrl.add(rField);

        JButton calc = new JButton("Calculate");
        ctrl.add(calc);

        add(ctrl, BorderLayout.NORTH);

        canvas = new JPanel(){
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawCircuit(g);
            }
        };
        canvas.setBackground(new Color(255, 250, 240));
        add(canvas, BorderLayout.CENTER);

        calc.addActionListener(e -> {
            try {
                double V = Double.parseDouble(vField.getText());
                double R = Double.parseDouble(rField.getText());
                if (R <= 0) {
                    JOptionPane.showMessageDialog(this, "Resistance must be > 0");
                    return;
                }
                targetCurrent = V / R;
                // gently animate to new current
                if (timer == null) {
                    startAnimation();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,"Invalid numbers");
            }
        });
    }

    private void startAnimation() {
        timer = new Timer(40, e -> {
            current += (targetCurrent - current) * 0.08;
            canvas.repaint();
        });
        timer.start();
    }

    private void drawCircuit(Graphics g) {
        int w = canvas.getWidth(), h = canvas.getHeight();
        Graphics2D g2 = (Graphics2D) g;
        // draw a simple bulb and wire
        int cx = w/2, cy = h/2;
        g2.setColor(Color.GRAY);
        g2.fillRect(60, cy-8, w-120, 16); // wire

        // bulb intensity based on current
        float intensity = (float) Math.min(1.0, Math.abs(current) / 2.0); // scale
        int bulbSize = 120;
        int bx = cx - bulbSize/2, by = cy - bulbSize/2;
        Color bulbColor = new Color(1f, 0.8f - intensity*0.4f, 0f);
        g2.setColor(bulbColor);
        g2.fillOval(bx, by, bulbSize, bulbSize);

        g2.setColor(Color.DARK_GRAY);
        g2.drawOval(bx, by, bulbSize, bulbSize);

        g2.drawString(String.format("Current I = %.3f A", current), 12, 18);
    }
}
