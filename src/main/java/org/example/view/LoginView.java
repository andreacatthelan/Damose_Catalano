package org.example.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Vista dedicata all'autenticazione utente.
 * <p>
 * Include:
 * <ul>
 *     <li>Campi di input personalizzati (username e password) con stile moderno</li>
 *     <li>Bottoni arrotondati in stile Material Design</li>
 *     <li>Supporto per login, registrazione e accesso come ospite</li>
 *     <li>Gestione placeholder, focus e visibilità password</li>
 * </ul>
 *
 * La view non contiene logica di autenticazione: espone getter e bottoni
 * per essere gestita da un controller esterno.
 */
public class LoginView {

    // === PALETTE COLORI MATERIAL DESIGN ===
    private static final Color PRIMARY = new Color(33, 150, 243);
    private static final Color PRIMARY_DARK = new Color(21, 101, 192);
    private static final Color SURFACE = new Color(248, 249, 250);
    private static final Color ON_SURFACE = new Color(33, 33, 33);
    private static final Color SUCCESS = new Color(76, 175, 80);
    private static final Color ERROR = new Color(244, 67, 54);

    // Componenti UI principali
    private JFrame frame;
    private RoundedTextField usernameField;
    private RoundedPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton guestButton;
    private JLabel statusLabel;

    // Dimensioni fisse campi/bottoni
    private static final Dimension FIELD_SIZE = new Dimension(320, 45);
    private static final Dimension STATUS_SIZE = new Dimension(350, 25);

    /**
     * Costruisce la finestra di login con layout verticale,
     * campi arrotondati e bottoni in stile Material.
     */
    public LoginView() {
        frame = new JFrame("Autenticazione");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setResizable(false);

        // === TITOLO CENTRATO ===
        JLabel titleLabel = new JLabel("Welcome", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(PRIMARY);
        titleLabel.setPreferredSize(new Dimension(350, 40));

        // === STATUS LABEL ===
        statusLabel = new JLabel("Non Autenticato", SwingConstants.CENTER);
        statusLabel.setPreferredSize(STATUS_SIZE);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusLabel.setForeground(Color.GRAY);

        // === CAMPI ROUNDED ===
        usernameField = new RoundedTextField("Username", 25, 25);
        usernameField.setPreferredSize(FIELD_SIZE);

        passwordField = new RoundedPasswordField("Password", 25, 25, FIELD_SIZE);
        passwordField.setPreferredSize(FIELD_SIZE);

        // === BOTTONI ===
        loginButton   = styleButton("Login");
        registerButton = styleButton("Register");
        guestButton    = styleButton("Login as Guest");

        // === MAIN PANEL VERTICALE ===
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

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        statusRow.setOpaque(false);
        statusRow.add(statusLabel);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonRow.setOpaque(false);
        buttonRow.add(loginButton);
        buttonRow.add(registerButton);
        buttonRow.add(guestButton);

        mainPanel.add(titleRow);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(usernameRow);
        mainPanel.add(passwordRow);
        mainPanel.add(statusRow);
        mainPanel.add(buttonRow);

        frame.add(mainPanel);
        frame.pack();
        frame.setSize(450, 420);
        frame.setLocationRelativeTo(null);
    }

    /**
     * Crea un bottone arrotondato in stile Material Design,
     * con hover blu scuro e testo bianco.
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

    /**
     * Aggiorna lo stato mostrato sotto i campi (es. "Login riuscito").
     *
     * @param status testo da mostrare
     * @param isSuccess true → verde, false → rosso
     */
    public void setStatus(String status, boolean isSuccess) {
        statusLabel.setText(status);
        statusLabel.setForeground(isSuccess ? SUCCESS : ERROR);
    }

    /** @return username inserito (senza placeholder) */
    public String getUsername() {
        String txt = usernameField.getText();
        return (txt == null || txt.equals("Username")) ? "" : txt;
    }

    /** @return password inserita (senza placeholder) */
    public String getPassword() {
        String p = String.valueOf(passwordField.getPassword());
        return p.equals(passwordField.getPlaceholder()) ? "" : p;
    }

    /** @return bottone Login */
    public JButton getLoginButton() { return loginButton; }

    /** @return bottone Guest */
    public JButton getGuestButton() { return guestButton; }

    /** @return bottone Register */
    public JButton getRegisterButton() { return registerButton; }

    /** Imposta lo stato senza colore */
    public void setStatus(String status) {
        statusLabel.setText(status);
    }

    /** Chiude la finestra */
    public void close() {
        frame.dispose();
    }

    /**
     * Campo di testo arrotondato con placeholder, bordo animato e gradiente.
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
         * @param size dimensione preferita del campo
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
            passwordField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 40));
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
                togglePasswordVisibility();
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

        private void togglePasswordVisibility() {
            passwordVisible = !passwordVisible;
            if (!String.valueOf(passwordField.getPassword()).equals(placeholder)) {
                passwordField.setEchoChar(passwordVisible ? (char)0 : '●');
            }
        }

        public char[] getPassword() {
            return passwordField.getPassword();
        }

        public String getPlaceholder() {
            return placeholder;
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

    /** @return il frame principale della vista login */
    public JFrame getFrame() {
        return frame;
    }
}
