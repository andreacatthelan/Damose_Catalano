package org.example.view;

import org.example.controller.LoginController;
import org.example.model.LoginModel;
import org.example.model.SearchModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Vista dedicata alla registrazione di un nuovo utente.
 * <p>
 * Caratteristiche principali:
 * <ul>
 *     <li>UI moderna coerente con LoginView (Material Design)</li>
 *     <li>Campi arrotondati con placeholder e bordo animato</li>
 *     <li>Conferma password con validazione</li>
 *     <li>Bottoni stilizzati per conferma e ritorno al login</li>
 *     <li>Integrazione con {@link LoginController} per la logica</li>
 * </ul>
 */
public class RegistrationView {

    // Palette colori coerente con LoginView
    private static final Color PRIMARY       = new Color(33, 150, 243);
    private static final Color PRIMARY_DARK  = new Color(21, 101, 192);
    private static final Color SURFACE       = new Color(248, 249, 250);
    private static final Color ON_SURFACE    = new Color(33, 33, 33);
    private static final Color SUCCESS       = new Color(76, 175, 80);
    private static final Color ERROR         = new Color(244, 67, 54);

    private JFrame frame;
    private RoundedTextField usernameField;
    private RoundedPasswordField passwordField;
    private RoundedPasswordField confirmPasswordField;
    private JButton confirmRegistration;
    private JButton backToLoginButton;
    private JLabel statusRegistration;
    private SearchModel searchModel;

    /**
     * Costruttore base: inizializza solo la UI senza logica.
     * <p>
     * Usato dal costruttore principale che aggiunge la logica controller.
     */
    public RegistrationView() {
        frame = new JFrame("Registrazione");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setResizable(false);
        frame.getContentPane().setBackground(SURFACE);

        Dimension fieldSize  = new Dimension(320, 45);
        Dimension statusSize = new Dimension(350, 25);

        // Titolo centrato
        JLabel titleLabel = new JLabel("Registrazione", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(PRIMARY);
        titleLabel.setPreferredSize(new Dimension(350, 40));

        // Campi input custom
        usernameField = new RoundedTextField("Username", 25, 25);
        usernameField.setPreferredSize(fieldSize);

        passwordField = new RoundedPasswordField("Password", 25, 25, fieldSize);
        passwordField.setPreferredSize(fieldSize);

        confirmPasswordField = new RoundedPasswordField("Conferma Password", 25, 25, fieldSize);
        confirmPasswordField.setPreferredSize(fieldSize);

        // Status dinamico
        statusRegistration = new JLabel(" ", SwingConstants.CENTER);
        statusRegistration.setPreferredSize(statusSize);
        statusRegistration.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusRegistration.setForeground(Color.GRAY);

        // Bottoni
        confirmRegistration = styleButton("Confirm registration");
        backToLoginButton = styleButton("Back to login");

        // Layout verticale
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(40, 20, 40, 20));
        mainPanel.setBackground(SURFACE);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        titleRow.setOpaque(false);
        titleRow.add(titleLabel);

        JPanel usernameRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        usernameRow.setOpaque(false);
        usernameRow.add(usernameField);

        JPanel passwordRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        passwordRow.setOpaque(false);
        passwordRow.add(passwordField);

        JPanel confirmRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        confirmRow.setOpaque(false);
        confirmRow.add(confirmPasswordField);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        statusRow.setOpaque(false);
        statusRow.add(statusRegistration);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        buttonRow.setOpaque(false);
        buttonRow.add(backToLoginButton);
        buttonRow.add(confirmRegistration);

        mainPanel.add(titleRow);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(usernameRow);
        mainPanel.add(passwordRow);
        mainPanel.add(confirmRow);
        mainPanel.add(statusRow);
        mainPanel.add(buttonRow);

        frame.add(mainPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Costruttore completo con logica controller.
     *
     * @param model modello login/registrazione
     * @param searchModel modello GTFS (necessario per LoginController)
     */
    public RegistrationView(LoginModel model, SearchModel searchModel) {
        this();
        this.searchModel = searchModel;

        // Torna al login
        backToLoginButton.addActionListener(e -> {
            frame.dispose();
            LoginView loginView = new LoginView();
            new LoginController(loginView, model, searchModel);
            loginView.getFrame().setVisible(true);
        });

        // Conferma registrazione
        confirmRegistration.addActionListener(e -> {
            String username = usernameField.getCleanText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String confirm  = new String(confirmPasswordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                setStatus("Compila tutti i campi!", false);
                return;
            }

            if (!password.equals(confirm)) {
                setStatus("Le password non coincidono!", false);
                return;
            }

            if (!model.registraUtente(username, password)) {
                setStatus("Utente già esistente!", false);
                JOptionPane.showMessageDialog(frame,
                        "Username già esistente! Scegline un altro.",
                        "Errore",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            setStatus("Registrazione completata!", true);
            JOptionPane.showMessageDialog(frame, "Account creato! Ora puoi fare il login.");
            frame.dispose();
            LoginView loginView = new LoginView();
            new LoginController(loginView, model, searchModel);
            loginView.getFrame().setVisible(true);
        });
    }

    /**
     * Aggiorna lo stato della registrazione con colore verde/rosso.
     *
     * @param text messaggio da mostrare
     * @param ok true → verde, false → rosso
     */
    private void setStatus(String text, boolean ok) {
        statusRegistration.setText(text);
        statusRegistration.setForeground(ok ? SUCCESS : ERROR);
    }

    /**
     * Crea un bottone arrotondato in stile Material Design.
     *
     * @param text testo del bottone
     * @return JButton stilizzato
     */
    private JButton styleButton(String text) {
        Color bg = PRIMARY;
        Color hover = PRIMARY_DARK;

        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hover : bg);
                int arc = 14;
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ================== COMPONENTI CUSTOM ==================

    /**
     * Campo di testo arrotondato con placeholder e bordo animato.
     */
    static class RoundedTextField extends JTextField {
        private final String placeholder;
        private final int radius;
        private boolean hasFocus = false;

        /**
         * @param placeholder testo placeholder
         * @param columns numero colonne
         * @param radius raggio angoli arrotondati
         */
        public RoundedTextField(String placeholder, int columns, int radius) {
            super(columns);
            this.placeholder = placeholder;
            this.radius = radius;
            setOpaque(false);
            setText(placeholder);
            setForeground(Color.GRAY);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    hasFocus = true;
                    if (getText().equals(placeholder)) {
                        setText("");
                        setForeground(ON_SURFACE);
                    }
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    hasFocus = false;
                    if (getText().isEmpty()) {
                        setText(placeholder);
                        setForeground(Color.GRAY);
                    }
                    repaint();
                }
            });
        }

        /** @return testo senza placeholder */
        public String getCleanText() {
            String txt = getText();
            return (txt == null || txt.equals(placeholder)) ? "" : txt;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gradient = new GradientPaint(0, 0, Color.WHITE, 0, getHeight(), SURFACE);
            g2.setPaint(gradient);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            super.paintComponent(g2);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hasFocus ? PRIMARY : Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(hasFocus ? 2.5f : 1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radius, radius);
        }
    }

    /**
     * Campo password arrotondato con icona "occhio" per mostrare/nascondere la password.
     */
    static class RoundedPasswordField extends JPanel {
        private final JPasswordField passwordField;
        private final JButton toggleButton;
        private final String placeholder;
        private final int radius;
        private boolean passwordVisible = false;
        private boolean hasFocus = false;

        /**
         * @param placeholder testo placeholder
         * @param columns numero colonne
         * @param radius raggio angoli arrotondati
         * @param size dimensione preferita
         */
        public RoundedPasswordField(String placeholder, int columns, int radius, Dimension size) {
            this.placeholder = placeholder;
            this.radius = radius;
            setLayout(new BorderLayout());
            setOpaque(false);
            setPreferredSize(size);

            passwordField = new JPasswordField(columns);
            passwordField.setText(placeholder);
            passwordField.setForeground(Color.GRAY);
            passwordField.setEchoChar((char)0);
            passwordField.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 40));
            passwordField.setOpaque(false);
            passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            passwordField.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    hasFocus = true;
                    if (String.valueOf(passwordField.getPassword()).equals(placeholder)) {
                        passwordField.setText("");
                        passwordField.setForeground(ON_SURFACE);
                        passwordField.setEchoChar('●');
                    }
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    hasFocus = false;
                    if (passwordField.getPassword().length == 0) {
                        passwordField.setText(placeholder);
                        passwordField.setForeground(Color.GRAY);
                        passwordField.setEchoChar((char)0);
                    }
                    repaint();
                }
            });

            toggleButton = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int w = getWidth(), h = getHeight(), cx = w / 2, cy = h / 2;
                    g2.setColor(hasFocus ? PRIMARY : Color.GRAY);
                    g2.setStroke(new BasicStroke(2.5f));

                    if (!passwordVisible) {
                        g2.drawOval(cx - 8, cy - 5, 16, 10);
                        g2.fillOval(cx - 3, cy - 3, 6, 6);
                    } else {
                        g2.drawArc(cx - 8, cy - 2, 16, 10, 0, -180);
                    }
                }
            };

            toggleButton.setFocusable(false);
            toggleButton.setBorderPainted(false);
            toggleButton.setContentAreaFilled(false);
            toggleButton.setOpaque(false);
            toggleButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            toggleButton.setToolTipText("Mostra/Nascondi password");

            toggleButton.addActionListener(e -> {
                passwordVisible = !passwordVisible;
                if (!String.valueOf(passwordField.getPassword()).equals(placeholder)) {
                    passwordField.setEchoChar(passwordVisible ? (char)0 : '●');
                }
                toggleButton.repaint();
            });

            JPanel overlay = new JPanel(null);
            overlay.setOpaque(false);
            overlay.add(passwordField);
            overlay.add(toggleButton);
            overlay.setComponentZOrder(toggleButton, 0);
            overlay.setComponentZOrder(passwordField, 1);

            overlay.addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    passwordField.setBounds(0, 0, overlay.getWidth(), overlay.getHeight());
                    int btnSize = 30;
                    toggleButton.setBounds(overlay.getWidth() - btnSize - 5,
                            (overlay.getHeight() - btnSize) / 2, btnSize, btnSize);
                }
            });

            add(overlay, BorderLayout.CENTER);
        }

        public char[] getPassword() {
            return passwordField.getPassword();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gradient = new GradientPaint(0, 0, Color.WHITE, 0, getHeight(), SURFACE);
            g2.setPaint(gradient);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

            g2.setColor(hasFocus ? PRIMARY : Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(hasFocus ? 2.5f : 1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, radius, radius);

            super.paintComponent(g2);
        }
    }
}
