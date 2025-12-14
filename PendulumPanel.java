package virtuallab;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Simple pendulum animation using SHM approximate: x = A * sin(omega * t)
 */
public class PendulumPanel extends ExperimentPanel {
    private double amplitude = 120; // pixels
    private double omega = 1.5; // angular frequency
    private double time = 0;
    private Timer timer;
    private JPanel canvas;
    private JButton startStop;

    public PendulumPanel(User user) {
        super(user, "Pendulum");
        init();
    }

    private void init() {
        setLayout(new BorderLayout(8,8));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8,8));

        controls.add(new JLabel("Amplitude (px):"));
        JTextField ampField = new JTextField(String.valueOf((int)amplitude), 4);
        controls.add(ampField);

        controls.add(new JLabel("Speed:"));
        JTextField speedField = new JTextField(String.valueOf(omega), 4);
        controls.add(speedField);

        startStop = new JButton("Start");
        controls.add(startStop);

        add(controls, BorderLayout.NORTH);

        canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawPendulum(g);
            }
        };
        canvas.setBackground(new Color(245, 250, 255));
        add(canvas, BorderLayout.CENTER);

        startStop.addActionListener(this::toggle);

        timer = new Timer(20, e -> {
            time += 0.02;
            canvas.repaint();
        });

        ampField.addActionListener(e -> {
            try { amplitude = Integer.parseInt(ampField.getText()); } catch(Exception ex){}
        });
        speedField.addActionListener(e -> {
            try { omega = Double.parseDouble(speedField.getText()); } catch(Exception ex){}
        });

        // save geometry on close
    }

    private void toggle(ActionEvent e) {
        if (timer.isRunning()) {
            timer.stop();
            startStop.setText("Start");
        } else {
            timer.start();
            startStop.setText("Stop");
        }
    }

    private void drawPendulum(Graphics g) {
        int w = canvas.getWidth(), h = canvas.getHeight();
        int cx = w/2, cy = 60; // pivot
        double x = amplitude * Math.sin(omega * time);
        int bobX = (int) (cx + x);
        int bobY = cy + 200;

        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(3f));
        g2.setColor(Color.DARK_GRAY);
        g2.drawLine(cx, cy, bobX, bobY);

        g2.setColor(Color.RED);
        g2.fillOval(bobX-18, bobY-18, 36, 36);

        g2.setColor(Color.BLACK);
        g2.drawString(String.format("t=%.2fs  θ≈%.2f rad", time, Math.sin(omega*time)), 12, 18);
    }
}
