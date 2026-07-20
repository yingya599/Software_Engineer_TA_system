package com.smartta.view;

import com.smartta.dao.MOProfileDao;
import com.smartta.dao.TAProfileDao;
import com.smartta.model.MOProfile;
import com.smartta.model.TAProfile;
import com.smartta.util.PasswordUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Login frame for role selection and user authentication.
 */
public class LoginFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passwordField;
    private JButton taButton;
    private JButton moButton;
    private JButton registerButton;

    private TAProfileDao taDao;
    private MOProfileDao moDao;

    private static final String CONFIG_FILE = "config.properties";

    public LoginFrame() {
        this.taDao = new TAProfileDao();
        this.moDao = new MOProfileDao();

        setTitle("SmartTA Recruitment System");
        setSize(500, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // -- Main wrapper with blue-gray background --
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG_MAIN);

        // -- Top gradient header --
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UITheme.PRIMARY_DARK, getWidth(), getHeight(), UITheme.PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 120));
        headerPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        JLabel titleLabel = new JLabel("SmartTA", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(UITheme.TEXT_WHITE);

        JLabel subtitleLabel = new JLabel("Recruitment System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(187, 222, 251));

        JPanel headerTextPanel = new JPanel(new GridLayout(2, 1));
        headerTextPanel.setOpaque(false);
        headerTextPanel.setBorder(new EmptyBorder(25, 0, 20, 0));
        headerTextPanel.add(titleLabel);
        headerTextPanel.add(subtitleLabel);
        headerPanel.add(headerTextPanel, BorderLayout.CENTER);

        wrapper.add(headerPanel, BorderLayout.NORTH);

        // -- Form card --
        JPanel cardOuter = new JPanel(new GridBagLayout());
        cardOuter.setBackground(UITheme.BG_MAIN);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fill(new RoundRectangle2D.Float(3, 3, getWidth() - 3, getHeight() - 3, 16, 16));
                g2.setColor(UITheme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 3, getHeight() - 3, 16, 16));
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(30, 36, 30, 36));
        card.setPreferredSize(new Dimension(400, 380));

        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(UITheme.FONT_SUBTITLE);
        welcomeLabel.setForeground(UITheme.TEXT_PRIMARY);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(welcomeLabel);

        JLabel hintLabel = new JLabel("Sign in to continue to your workspace");
        hintLabel.setFont(UITheme.FONT_SMALL);
        hintLabel.setForeground(UITheme.TEXT_SECONDARY);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(hintLabel);
        card.add(Box.createVerticalStrut(24));

        JLabel idLabel = UITheme.createLabel("Account ID");
        idLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(idLabel);
        card.add(Box.createVerticalStrut(6));

        userField = UITheme.createTextField(20);
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(userField);
        card.add(Box.createVerticalStrut(16));

        JLabel passLabel = UITheme.createLabel("Password");
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));

        passwordField = UITheme.createPasswordField(20);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(24));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        taButton = UITheme.createPrimaryButton("Login as TA");
        moButton = UITheme.createSecondaryButton("Login as MO");
        buttonPanel.add(taButton);
        buttonPanel.add(moButton);
        card.add(buttonPanel);
        card.add(Box.createVerticalStrut(16));

        registerButton = UITheme.createLinkButton("No account? Register now");
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(registerButton);

        cardOuter.add(card);
        wrapper.add(cardOuter, BorderLayout.CENTER);

        setContentPane(wrapper);

        taButton.addActionListener(e -> login("TA"));
        moButton.addActionListener(e -> login("MO"));
        registerButton.addActionListener(e -> showRegistrationDialog());

        setVisible(true);
    }

    private void login(String role) {
        try {
            String id = userField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (id.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both ID and password", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (role.equals("TA")) {
                TAProfile profile = taDao.getByStudentID(id);
                if (profile != null && PasswordUtil.verify(password, profile.getPassword())) {
                    JOptionPane.showMessageDialog(this, "Login Successful! Welcome TA " + profile.getName());
                    new TAWorkspace(id);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid TA ID or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                MOProfile profile = moDao.getByMoID(id);
                if (profile != null && PasswordUtil.verify(password, profile.getPassword())) {
                    JOptionPane.showMessageDialog(this, "Login Successful! Welcome MO " + profile.getName());
                    new MOWorkspace(id);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid MO ID or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error during login: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Reads the MO verification code from config.properties.
     */
    private String getMoVerificationCode() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            return props.getProperty("mo.verification.code", "SmartTA2026");
        } catch (IOException e) {
            return "SmartTA2026"; // Default fallback
        }
    }

    private void showRegistrationDialog() {
        JDialog dialog = new JDialog(this, "User Registration", true);
        dialog.setSize(460, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG_MAIN);

        JPanel dHeader = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, UITheme.PRIMARY, getWidth(), 0, UITheme.PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        dHeader.setPreferredSize(new Dimension(0, 50));
        dHeader.setBorder(new EmptyBorder(0, 20, 0, 20));
        JLabel dTitle = new JLabel("Create New Account");
        dTitle.setFont(UITheme.FONT_SUBTITLE);
        dTitle.setForeground(UITheme.TEXT_WHITE);
        dHeader.add(dTitle, BorderLayout.WEST);
        wrapper.add(dHeader, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(new EmptyBorder(24, 30, 24, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.weightx = 1.0;

        String[] roles = {"TA", "MO"};
        JComboBox<String> roleCombo = UITheme.createComboBox(roles);
        JTextField nameField = UITheme.createTextField(20);
        JTextField idField = UITheme.createTextField(20);
        JPasswordField regPassField = UITheme.createPasswordField(20);
        JTextField codeField = UITheme.createTextField(20);
        JLabel codeLabel = UITheme.createLabel("Verification Code (MO only):");

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(UITheme.createLabel("Role:"), gbc);
        gbc.gridy = 1;
        panel.add(roleCombo, gbc);

        gbc.gridy = 2;
        panel.add(UITheme.createLabel("Name:"), gbc);
        gbc.gridy = 3;
        panel.add(nameField, gbc);

        gbc.gridy = 4;
        panel.add(UITheme.createLabel("Account ID:"), gbc);
        gbc.gridy = 5;
        panel.add(idField, gbc);

        gbc.gridy = 6;
        panel.add(UITheme.createLabel("Password:"), gbc);
        gbc.gridy = 7;
        panel.add(regPassField, gbc);

        gbc.gridy = 8;
        panel.add(codeLabel, gbc);
        gbc.gridy = 9;
        panel.add(codeField, gbc);

        codeLabel.setEnabled(false);
        codeField.setEnabled(false);

        roleCombo.addActionListener(e -> {
            boolean isMO = roleCombo.getSelectedItem().equals("MO");
            codeLabel.setEnabled(isMO);
            codeField.setEnabled(isMO);
        });

        JButton submitBtn = UITheme.createPrimaryButton("Register");
        submitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        gbc.gridy = 10;
        gbc.insets = new Insets(20, 0, 0, 0);
        panel.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> {
            try {
                String role = (String) roleCombo.getSelectedItem();
                String name = nameField.getText().trim();
                String id = idField.getText().trim();
                String password = new String(regPassField.getPassword());
                String code = codeField.getText().trim();

                // Input validation
                if (name.isEmpty() || id.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all required fields", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (name.length() > 50) {
                    JOptionPane.showMessageDialog(dialog, "Name must be 50 characters or less", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (password.length() < 6) {
                    JOptionPane.showMessageDialog(dialog, "Password must be at least 6 characters", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Hash the password before storing
                String hashedPassword = PasswordUtil.hash(password);

                if (role.equals("TA")) {
                    if (!id.startsWith("TA")) {
                        JOptionPane.showMessageDialog(dialog, "TA ID must start with 'TA'", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (taDao.getByStudentID(id) != null) {
                        JOptionPane.showMessageDialog(dialog, "ID already exists", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    taDao.save(new TAProfile(id, name, hashedPassword, "", ""));
                } else {
                    if (!id.startsWith("MO")) {
                        JOptionPane.showMessageDialog(dialog, "MO ID must start with 'MO'", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    // Read verification code from config file
                    String expectedCode = getMoVerificationCode();
                    if (!code.equals(expectedCode)) {
                        JOptionPane.showMessageDialog(dialog, "Invalid Verification Code", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (moDao.getByMoID(id) != null) {
                        JOptionPane.showMessageDialog(dialog, "ID already exists", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    moDao.save(new MOProfile(id, name, hashedPassword));
                }

                JOptionPane.showMessageDialog(dialog, "Registration Successful!");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error during registration: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        wrapper.add(panel, BorderLayout.CENTER);
        dialog.setContentPane(wrapper);
        dialog.setVisible(true);
    }
}
