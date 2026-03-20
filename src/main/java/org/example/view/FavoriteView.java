package org.example.view;

import org.example.model.Stops;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;

/**
 * View responsabile del pulsante "Preferiti" (⭐) nella toolbar.
 * <p>
 * Questa componente gestisce:
 * <ul>
 *     <li>Il bottone stella</li>
 *     <li>Un popup menu minimalista con due opzioni: "Linee" e "Fermate"</li>
 *     <li>Dialog modali per mostrare liste di preferiti</li>
 * </ul>
 *
 * La view è pensata per essere controllata da un controller esterno,
 * che può accedere ai bottoni tramite i getter.
 */
public class FavoriteView extends JPanel {

    // Componenti principali UI
    private JButton starButton;
    private JPopupMenu popupMenu;
    private JButton linesButton;
    private JButton stopsButton;
    private boolean isExpanded = false;

    // Dimensione fissa per allineamento toolbar (44x44px)
    private static final Dimension FIXED_SIZE = new Dimension(44, 44);

    /**
     * Costruttore.
     * <p>
     * Inizializza layout, dimensioni e componenti grafici.
     */
    public FavoriteView() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(FIXED_SIZE);
        setMinimumSize(FIXED_SIZE);
        setMaximumSize(FIXED_SIZE);

        initComponents();
    }

    /**
     * Inizializza il bottone stella e il popup menu con le due voci:
     * <ul>
     *     <li>"Linee"</li>
     *     <li>"Fermate"</li>
     * </ul>
     */
    private void initComponents() {
        Dimension btnSize = FIXED_SIZE;

        // === BOTTONCINO STELLA (centro pannello) ===
        starButton = new JButton("⭐");
        starButton.setFont(new Font("SansSerif", Font.PLAIN, 20));
        starButton.setBackground(Color.WHITE);
        starButton.setBorderPainted(true);
        starButton.setFocusPainted(false);
        starButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        starButton.setPreferredSize(btnSize);
        starButton.setMinimumSize(btnSize);
        starButton.setMaximumSize(btnSize);

        add(starButton, BorderLayout.CENTER);

        // === POPUP MENU SOPRA STELLA (2 bottoni: Linee/Fermate) ===
        popupMenu = new JPopupMenu() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // Ombra leggera (40% trasparenza)
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 12, 12);

                // Background bianco arrotondato
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 12, 12);

                g2.dispose();
            }
        };

        popupMenu.setOpaque(false);
        popupMenu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        popupMenu.setLayout(new GridLayout(2, 1, 0, 4));

        // Bottoni menu
        linesButton = createMenuButton("Linee");
        stopsButton = createMenuButton("Fermate");

        popupMenu.add(linesButton);
        popupMenu.add(stopsButton);

        // Mostra popup centrato sopra bottone
        starButton.addActionListener(e -> {
            popupMenu.pack();

            int x = (starButton.getWidth() - popupMenu.getPreferredSize().width) / 2;
            int y = starButton.getHeight();

            popupMenu.show(starButton, x, y);
        });
    }

    /**
     * Crea un bottone per il popup menu con effetto hover.
     *
     * @param text testo del bottone
     * @return JButton configurato
     */
    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 36));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(5, 12, 5, 12));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(240, 240, 240));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
            }
        });

        return button;
    }

    /**
     * Mostra o nasconde il popup menu.
     * <p>
     * Metodo pensato per essere richiamato dal controller.
     */
    public void toggleExpanded() {
        isExpanded = !isExpanded;
        popupMenu.setVisible(isExpanded);
        revalidate();
        repaint();
    }

    // === GETTER PER CONTROLLER ===

    /** @return il bottone stella principale */
    public JButton getHeartButton() {
        return starButton;
    }

    /** @return il bottone "Linee" del popup */
    public JButton getLinesButton() {
        return linesButton;
    }

    /** @return il bottone "Fermate" del popup */
    public JButton getStopsButton() {
        return stopsButton;
    }

    /**
     * Dialog modale utilizzata per mostrare liste di preferiti
     * (linee o fermate) in una finestra elegante e minimalista.
     */
    public static class FavoritePopupView extends JDialog {

        // Componenti dialog
        private JPanel contentPanel;
        private JLabel titleLabel;
        private JPanel infoPanel;
        private JButton closeButton;

        /**
         * Costruttore.
         *
         * @param parent finestra principale che possiede il dialog
         */
        public FavoritePopupView(JFrame parent) {
            super(parent, "", false);
            setUndecorated(true);

            // === PANNELLO CENTRALE (bianco + bordo grigio) ===
            contentPanel = new JPanel();
            contentPanel.setLayout(new BorderLayout(0, 10));
            contentPanel.setBackground(Color.WHITE);
            contentPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    new EmptyBorder(10, 10, 10, 10)
            ));

            // === HEADER: Titolo + X chiude ===
            titleLabel = new JLabel();
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            titleLabel.setForeground(new Color(40, 40, 40));
            titleLabel.setIconTextGap(8);

            closeButton = new JButton("X");
            closeButton.setFont(new Font("SansSerif", Font.BOLD, 14));
            closeButton.setForeground(new Color(100, 100, 100));
            closeButton.setBorderPainted(false);
            closeButton.setContentAreaFilled(false);
            closeButton.setFocusPainted(false);
            closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            closeButton.setPreferredSize(new Dimension(30, 30));
            closeButton.addActionListener(e -> setVisible(false));

            JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
            headerPanel.setBackground(Color.WHITE);
            headerPanel.setBorder(new EmptyBorder(0, 0, 8, 0));
            headerPanel.add(titleLabel, BorderLayout.WEST);
            headerPanel.add(closeButton, BorderLayout.EAST);

            infoPanel = new JPanel();
            infoPanel.setLayout(new BorderLayout());
            infoPanel.setBackground(Color.WHITE);

            contentPanel.add(headerPanel, BorderLayout.NORTH);
            contentPanel.add(infoPanel, BorderLayout.CENTER);

            add(contentPanel);
            setSize(350, 400);
        }


        // Mostra linee preferite cliccabili (con callback)
        /**
         * Mostra nella finestra modale l’elenco delle linee preferite.
         * <p>
         * Funzionalità:
         * <ul>
         *     <li>Imposta titolo e icona (bus)</li>
         *     <li>Mostra messaggio “vuoto” se non ci sono preferiti</li>
         *     <li>Mostra una lista cliccabile (JList) con callback per ogni riga</li>
         *     <li>Applica scrollbar personalizzata</li>
         * </ul>
         *
         * @param favoriteLines lista delle linee preferite (es. "73 → AGRICOLTURA")
         * @param onLineClick callback invocata quando l’utente clicca una linea
         */
        public void showFavoriteLines(List<String> favoriteLines, Consumer<String> onLineClick) {

            titleLabel.setText("Linee Preferite");
            titleLabel.setIcon(new ImageIcon(createBusIcon()));

            infoPanel.removeAll();
            infoPanel.setLayout(new BorderLayout());

            if (favoriteLines == null || favoriteLines.isEmpty()) {
                // Messaggio "vuoto" centrato
                JLabel emptyLabel = new JLabel("<html><center>Nessuna linea<br>nei preferiti</center></html>");
                emptyLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
                emptyLabel.setForeground(Color.GRAY);
                emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
                infoPanel.add(emptyLabel, BorderLayout.CENTER);
            } else {
                // === LISTA CLICCABILE (JList + scroll custom) ===
                DefaultListModel<String> listModel = new DefaultListModel<>();
                listModel.addAll(favoriteLines); // "Linea 73 → AGRICOLTURA"

                JList<String> linesList = new JList<>(listModel);
                linesList.setFont(new Font("SansSerif", Font.PLAIN, 13));
                linesList.setBackground(Color.WHITE);
                linesList.setSelectionBackground(new Color(230, 240, 255));
                linesList.setSelectionForeground(Color.BLACK);
                linesList.setFixedCellHeight(40);
                linesList.setCursor(new Cursor(Cursor.HAND_CURSOR));
                linesList.setBorder(new EmptyBorder(5, 5, 5, 5));

                // Callback click riga
                if (onLineClick != null) {
                    linesList.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            int index = linesList.locationToIndex(e.getPoint());
                            if (index >= 0) {
                                String selectedLine = linesList.getModel().getElementAt(index);
                                onLineClick.accept(selectedLine);
                            }
                        }
                    });
                }

                // === SCROLLBAR CUSTOM (sottile, senza frecce) ===
                JScrollPane scrollPane = new JScrollPane(linesList);
                scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

                JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                verticalScrollBar.setPreferredSize(new Dimension(12, 0));
                verticalScrollBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
                    @Override
                    protected void configureScrollBarColors() {
                        this.thumbColor = new Color(150, 150, 150);
                        this.trackColor = new Color(240, 240, 240);
                    }

                    @Override
                    protected JButton createDecreaseButton(int orientation) {
                        return createZeroButton();
                    }

                    @Override
                    protected JButton createIncreaseButton(int orientation) {
                        return createZeroButton();
                    }

                    private JButton createZeroButton() {
                        JButton button = new JButton();
                        button.setPreferredSize(new Dimension(0, 0));
                        return button;
                    }
                });

                infoPanel.add(scrollPane, BorderLayout.CENTER);
            }

            revalidate();
            repaint();
        }

        // Mostra fermate preferite (cerca nome da Stops list)
        /**
         * Mostra nella finestra modale l’elenco delle fermate preferite.
         * <p>
         * Funzionalità:
         * <ul>
         *     <li>Imposta titolo e icona (fermata)</li>
         *     <li>Mostra messaggio “vuoto” se non ci sono preferiti</li>
         *     <li>Per ogni stop_id preferito cerca il nome reale nella lista {@code stopsList}</li>
         *     <li>Mostra una lista cliccabile (JList) con callback</li>
         *     <li>Applica scrollbar personalizzata</li>
         * </ul>
         *
         * @param favoriteStops lista degli ID fermata preferiti (con o senza prefisso "stop_")
         * @param stopsList lista completa delle fermate GTFS per risolvere i nomi
         * @param onStopClick callback invocata quando l’utente clicca una fermata
         */
        public void showFavoriteStops(List<String> favoriteStops, List<Stops> stopsList, Consumer<String> onStopClick) {

            titleLabel.setText("Fermate Preferite");
            titleLabel.setIcon(new ImageIcon(createStopIcon()));

            infoPanel.removeAll();
            infoPanel.setLayout(new BorderLayout());

            if (favoriteStops == null || favoriteStops.isEmpty()) {
                JLabel emptyLabel = new JLabel("<html><center>Nessuna fermata<br>nei preferiti</center></html>");
                emptyLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
                emptyLabel.setForeground(Color.GRAY);
                emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
                infoPanel.add(emptyLabel, BorderLayout.CENTER);
            } else {
                // === LISTA CON NOMI FERMATA (match stop_id o stop_code) ===
                DefaultListModel<String> listModel = new DefaultListModel<>();
                for (String stopName : favoriteStops) {

                    Stops stopObj = null;

                    if (stopsList != null) {
                        stopObj = stopsList.stream()
                                .filter(s -> s.getStop_name().equalsIgnoreCase(stopName))
                                .findFirst()
                                .orElse(null);
                    }

                    if (stopObj != null) {
                        String stopId = stopObj.getStop_id();
                        String displayName = stopObj.getStop_name();
                        listModel.addElement(displayName + "||" + stopId);
                    } else {
                        // fallback se non trova match
                        listModel.addElement(stopName + "||" + stopName);
                    }
                }


                JList<String> stopsListUI = new JList<>(listModel);
                stopsListUI.setFont(new Font("SansSerif", Font.PLAIN, 13));
                stopsListUI.setBackground(Color.WHITE);
                stopsListUI.setSelectionBackground(new Color(230, 240, 255));
                stopsListUI.setSelectionForeground(Color.BLACK);
                stopsListUI.setFixedCellHeight(40);
                stopsListUI.setCursor(new Cursor(Cursor.HAND_CURSOR));
                stopsListUI.setBorder(new EmptyBorder(5, 5, 5, 5));

                // Callback click fermata
                if (onStopClick != null) {
                    stopsListUI.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            int index = stopsListUI.locationToIndex(e.getPoint());
                            if (index >= 0) {
                                String raw = stopsListUI.getModel().getElementAt(index);
                                String stopId = raw.split("\\|\\|")[1];
                                onStopClick.accept(stopId);

                            }
                        }
                    });
                }

                // Scrollbar custom (come sopra)
                JScrollPane scrollPane = new JScrollPane(stopsListUI);
                scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

                JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                verticalScrollBar.setPreferredSize(new Dimension(12, 0));
                verticalScrollBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
                    @Override
                    protected void configureScrollBarColors() {
                        this.thumbColor = new Color(150, 150, 150);
                        this.trackColor = new Color(240, 240, 240);
                    }

                    @Override
                    protected JButton createDecreaseButton(int orientation) {
                        return createZeroButton();
                    }

                    @Override
                    protected JButton createIncreaseButton(int orientation) {
                        return createZeroButton();
                    }

                    private JButton createZeroButton() {
                        JButton button = new JButton();
                        button.setPreferredSize(new Dimension(0, 0));
                        return button;
                    }
                });

                infoPanel.add(scrollPane, BorderLayout.CENTER);
            }

            revalidate();
            repaint();
        }

        // Placeholder icone (24x24px trasparenti)
        /**
         * Crea una piccola icona trasparente (24×24) usata come placeholder
         * per l’icona delle fermate nel titolo del popup.
         *
         * @return immagine trasparente 24×24
         */
        private Image createStopIcon() {
            return new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        }

        /**
         * Crea una piccola icona trasparente (24×24) usata come placeholder
         * per l’icona delle linee nel titolo del popup.
         *
         * @return immagine trasparente 24×24
         */
        private Image createBusIcon() {
            return new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        }

        /**
         * Posiziona la finestra popup alle coordinate specificate e la rende visibile.
         *
         * @param x posizione X sullo schermo
         * @param y posizione Y sullo schermo
         */
        public void showAt(int x, int y) {
            setLocation(x, y);
            setVisible(true);
        }
    }
}
