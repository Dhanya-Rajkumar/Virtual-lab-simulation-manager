package virtuallab;

import javax.swing.*;
import java.awt.*;

/**
 * Main frame: shows experiments for students, admin panel for admins.
 */
public class DashboardFrame extends JFrame {
    private final User loggedIn;
    private final JTabbedPane tabs = new JTabbedPane();

    public DashboardFrame(User user) {
        this.loggedIn = user;
        setTitle("Virtual Lab — " + user.username + " (" + user.role + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel title = new JLabel("Virtual Lab Simulation Manager");
        title.setFont(title.getFont().deriveFont(18f).deriveFont(Font.BOLD));
        header.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel userLabel = new JLabel("User: " + loggedIn.username + " (" + loggedIn.role + ")");
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            DataStore.getInstance().save();
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        right.add(userLabel);
        right.add(logout);
        header.add(right, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // Role-specific layout:
        if (loggedIn.role == Role.ADMIN) {
            // Admin: show admin controls only
            tabs.addTab("Admin", new AdminPanel());
            tabs.addTab("Modules", new AdminModulePanel()); // small helper panel (see below)
        } else {
            // Student: show experiments + student utilities
            tabs.addTab("Pendulum", new PendulumPanel(loggedIn));
            tabs.addTab("Circuit", new CircuitPanel(loggedIn));
            tabs.addTab("Thermodynamics", new ThermoPanel(loggedIn));
            tabs.addTab("pH Neutralization", new PhNeutralizationPanel(loggedIn));
            tabs.addTab("Electrolysis", new ElectrolysisPanel(loggedIn));
        }

        tabs.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        root.add(tabs, BorderLayout.CENTER);

        // Bottom area: student-only actions (quiz + best scores). Hidden for admin.
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if (loggedIn.role == Role.STUDENT) {
            JButton quizBtn = new JButton("Take Quiz");
            quizBtn.addActionListener(e -> {
                String exp = tabs.getTitleAt(tabs.getSelectedIndex());
                QuizDialog q = new QuizDialog(this, loggedIn, exp);
                q.setVisible(true);
            });
            bottom.add(quizBtn);

            StudentRecord rec = DataStore.getInstance().records.get(loggedIn.username);
            String scoresText = rec == null ? "No records yet" : rec.bestScores.toString();
            bottom.add(new JLabel("Best Scores: " + scoresText));
        } else {
            bottom.add(new JLabel("Admin portal — manage modules and view student histories."));
        }

        root.add(bottom, BorderLayout.SOUTH);
        add(root);
    }

    // Small helper module panel — shows uploaded module list (keeps parity with previous behavior)
    private static class AdminModulePanel extends JPanel {
        private final DefaultListModel<String> model = new DefaultListModel<>();

        public AdminModulePanel() {
            setLayout(new BorderLayout(6,6));
            setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton upload = new JButton("Upload Module");
            top.add(upload);
            add(top, BorderLayout.NORTH);

            JList<String> list = new JList<>(model);
            add(new JScrollPane(list), BorderLayout.CENTER);

            upload.addActionListener(e -> {
                JFileChooser fc = new JFileChooser();
                int res = fc.showOpenDialog(this);
                if (res == JFileChooser.APPROVE_OPTION) {
                    var f = fc.getSelectedFile();
                    model.addElement(f.getName());
                    JOptionPane.showMessageDialog(this, "Module uploaded: " + f.getName());
                }
            });
        }
    }
}
