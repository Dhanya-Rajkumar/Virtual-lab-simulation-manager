package virtuallab;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Login / Create account UI.
 */
public class LoginFrame extends JFrame {
    private final JTextField userField = new JTextField(18);
    private final JPasswordField passField = new JPasswordField(18);
    private final JComboBox<Role> roleBox = new JComboBox<>(Role.values());
    private final JLabel status = new JLabel();

    public LoginFrame() {
        setTitle("Virtual Lab Simulation Manager — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 300);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        var gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx=0; gbc.gridy=0; root.add(new JLabel("Username:"), gbc);
        gbc.gridx=1; root.add(userField, gbc);

        gbc.gridx=0; gbc.gridy=1; root.add(new JLabel("Password:"), gbc);
        gbc.gridx=1; root.add(passField, gbc);

        gbc.gridx=0; gbc.gridy=2; root.add(new JLabel("Role (for new accounts):"), gbc);
        gbc.gridx=1; root.add(roleBox, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton loginBtn = new JButton("Login / Create Account");
        JButton guestBtn = new JButton("Use Guest Student");
        btnRow.add(loginBtn);
        btnRow.add(guestBtn);

        gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2;
        root.add(btnRow, gbc);

        gbc.gridy=4;
        status.setText("<html>Enter credentials. If username not found, a new account will be created using selected Role.</html>");
        root.add(status, gbc);

        loginBtn.addActionListener(this::doLogin);
        guestBtn.addActionListener(e -> {
            userField.setText("student");
            passField.setText("student");
            roleBox.setSelectedItem(Role.STUDENT);
            doLogin(null);
        });

        add(root);
    }

    private void doLogin(ActionEvent ae) {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        Role selectedRole = (Role) roleBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            status.setText("Please provide both username and password.");
            return;
        }

        var ds = DataStore.getInstance();
        User existing = ds.users.get(username);
        if (existing != null) {
            // verify password
            if (existing.password.equals(password)) {
                status.setText("Welcome back " + username + " (" + existing.role + ")");
                openDashboard(existing);
            } else {
                status.setText("Incorrect password for user: " + username);
            }
        } else {
            // create user
            User created = ds.createUser(username, password, selectedRole);
            if (created != null) {
                status.setText("Created account: " + username + " (" + selectedRole + ")");
                openDashboard(created);
            } else {
                status.setText("Failed to create user (username may already exist).");
            }
        }
    }

    private void openDashboard(User user) {
        SwingUtilities.invokeLater(() -> {
            DataStore.getInstance().save();
            DashboardFrame df = new DashboardFrame(user);
            df.setVisible(true);
            this.dispose();
        });
    }
}
