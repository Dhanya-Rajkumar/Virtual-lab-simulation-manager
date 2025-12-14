package virtuallab;

import javax.swing.*;
import java.awt.*;

/**
 * Temperature change simulation. Simple exponential approach to equilibrium.
 */
public class ThermoPanel extends ExperimentPanel {
    private Timer timer;
    private double temp = 20.0;
    private double ambient = 25.0;
    private double power = 50.0; // heating power (arbitrary)
    private JPanel graph;

    public ThermoPanel(User user) {
        super(user, "Thermodynamics");
        init();
    }

    private void init() {
        setLayout(new BorderLayout(8,8));
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 8,8));
        ctrl.add(new JLabel("Initial Temp (°C):"));
        JTextField t0 = new JTextField("20.0",6);
        ctrl.add(t0);
        ctrl.add(new JLabel("Ambient (°C):"));
        JTextField ambientF = new JTextField("25.0",6);
        ctrl.add(ambientF);
        ctrl.add(new JLabel("Heat Power:"));
        JTextField pField = new JTextField("50.0",6);
        ctrl.add(pField);

        JButton start = new JButton("Start");
        ctrl.add(start);
        add(ctrl, BorderLayout.NORTH);

        graph = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                draw(g);
            }
        };
        graph.setBackground(Color.white);
        add(graph, BorderLayout.CENTER);

        start.addActionListener(e -> {
            try {
                temp = Double.parseDouble(t0.getText());
                ambient = Double.parseDouble(ambientF.getText());
                power = Double.parseDouble(pField.getText());
                if (timer == null) {
                    timer = new Timer(80, ev -> {
                        // simple thermal model: dT/dt = k*(power) - k2*(T - ambient)
                        double kHeat = 0.02;
                        double kLoss = 0.01;
                        temp += kHeat * power - kLoss * (temp - ambient);
                        graph.repaint();
                    });
                    timer.start();
                } else {
                    timer.start();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid numbers");
            }
        });
    }

    private void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int w = graph.getWidth(), h = graph.getHeight();
        // draw thermometer-like rectangle indicating current temp
        int left = 40, top = 20, bw = 80, bh = h - 60;
        g2.setColor(Color.LIGHT_GRAY);
        g2.fillRect(left, top, bw, bh);
        double maxT = Math.max(ambient + 100, temp + 20);
        double frac = Math.max(0, Math.min(1, (temp - 0) / (maxT - 0)));
        int fillH = (int) (frac * bh);
        g2.setColor(Color.RED);
        g2.fillRect(left, top + (bh - fillH), bw, fillH);

        g2.setColor(Color.BLACK);
        g2.drawRect(left, top, bw, bh);
        g2.drawString(String.format("Temp: %.2f °C", temp), left + bw + 20, top + 20);
        g2.drawString(String.format("Ambient: %.2f °C", ambient), left + bw + 20, top + 40);
    }
}
