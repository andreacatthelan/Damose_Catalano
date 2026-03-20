package org.example.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Barra di ricerca principale dell’applicazione.
 * <p>
 * Contiene due campi:
 * <ul>
 *     <li>Ricerca fermate (nome o codice)</li>
 *     <li>Ricerca linee</li>
 * </ul>
 *
 * Ogni campo ha:
 * <ul>
 *     <li>Stile arrotondato</li>
 *     <li>Placeholder</li>
 *     <li>Popup suggerimenti dinamico</li>
 *     <li>Navigazione tastiera (↑ ↓ Invio Esc)</li>
 * </ul>
 */
public class SearchView extends JPanel {

    private static final Color PRIMARY = new Color(33, 150, 243);

    /** Campo ricerca fermate */
    public final RoundedSearchField stopSearchField =
            new RoundedSearchField("inserisci nome o codice fermata");

    /** Campo ricerca linee */
    public final RoundedSearchField routeSearchField =
            new RoundedSearchField("inserisci linea");

    /** Popup suggerimenti fermate */
    private final SuggestionPopup stopSuggestions =
            new SuggestionPopup(stopSearchField);

    /** Popup suggerimenti linee */
    private final SuggestionPopup routeSuggestions =
            new SuggestionPopup(routeSearchField);

    /**
     * Costruisce la barra di ricerca con layout orizzontale.
     */
    public SearchView() {
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        Dimension fieldSize = new Dimension(260, 40);
        stopSearchField.setPreferredSize(fieldSize);
        routeSearchField.setPreferredSize(fieldSize);

        add(stopSearchField);
        add(routeSearchField);
    }

    /**
     * Mostra i suggerimenti per la ricerca fermate.
     *
     * @param results lista risultati
     * @param onSelect callback quando l’utente seleziona un risultato
     */
    public void showStopSuggestions(List<String> results, Consumer<String> onSelect) {
        stopSuggestions.showSuggestions(results, onSelect);
    }

    /**
     * Mostra i suggerimenti per la ricerca linee.
     *
     * @param results lista risultati
     * @param onSelect callback quando l’utente seleziona un risultato
     */
    public void showRouteSuggestions(List<String> results, Consumer<String> onSelect) {
        routeSuggestions.showSuggestions(results, onSelect);
    }

    /* ============================================================
       RoundedSearchField
       ============================================================ */

    /**
     * Campo di ricerca arrotondato con placeholder e bordo animato.
     * Supporta padding personalizzato e ridisegno completo.
     */
    public static class RoundedSearchField extends JTextField {

        private static final Insets TEXT_INSETS =
                new Insets(8, 16, 8, 16);

        private final String placeholder;
        private final int radius = 20;
        private boolean hasFocus = false;

        /**
         * @param placeholder testo placeholder
         */
        public RoundedSearchField(String placeholder) {
            this.placeholder = placeholder;
            initField();
        }

        /** Inizializza stile, font, placeholder e listener focus */
        private void initField() {
            setText("");
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(Color.BLACK);
            setCaretColor(Color.BLACK);
            setHorizontalAlignment(LEFT);
            setOpaque(false);
            setBorder(null);

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    hasFocus = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    hasFocus = false;
                    repaint();
                }
            });
        }

        /** Padding reale del campo */
        @Override
        public Insets getInsets() {
            return TEXT_INSETS;
        }

        @Override
        public Insets getInsets(Insets insets) {
            insets.top = TEXT_INSETS.top;
            insets.left = TEXT_INSETS.left;
            insets.bottom = TEXT_INSETS.bottom;
            insets.right = TEXT_INSETS.right;
            return insets;
        }

        /** Disegno background + placeholder */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

            super.paintComponent(g2);

            if (!hasFocus && getText().isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.setFont(getFont());

                Insets insets = getInsets();
                FontMetrics fm = g2.getFontMetrics();

                int x = insets.left;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

                g2.drawString(placeholder, x, y);
            }
        }

        /** Bordo blu animato */
        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(hasFocus ? PRIMARY : new Color(100, 150, 220));
            g2.setStroke(new BasicStroke(hasFocus ? 2.2f : 1.8f));
            g2.drawRoundRect(0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radius, radius);
        }
    }

    /* ============================================================
       SuggestionPopup
       ============================================================ */

    /**
     * Popup dei suggerimenti per i campi di ricerca.
     * <p>
     * Funzionalità:
     * <ul>
     *     <li>Lista scrollabile</li>
     *     <li>Navigazione tastiera (↑ ↓ Invio Esc)</li>
     *     <li>Hover e click con mouse</li>
     *     <li>Chiusura automatica alla perdita focus</li>
     * </ul>
     */
    private static class SuggestionPopup extends JPopupMenu {

        private final JList<String> list = new JList<>();
        private final JScrollPane scrollPane = new JScrollPane(list);
        private final RoundedSearchField owner;
        private Consumer<String> currentOnSelect;

        /**
         * @param owner campo di ricerca che possiede il popup
         */
        public SuggestionPopup(RoundedSearchField owner) {
            this.owner = owner;
            initPopup();
        }

        /** Inizializza stile popup, lista e listener */
        private void initPopup() {
            setFocusable(false);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(
                    new Color(200, 200, 200), 1));

            list.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setFixedCellHeight(40);
            list.setBackground(Color.WHITE);
            list.setSelectionBackground(PRIMARY);
            list.setSelectionForeground(Color.WHITE);
            list.setCellRenderer(new StopSuggestionRenderer());

            scrollPane.setBorder(null);
            scrollPane.setPreferredSize(new Dimension(0, 200));

            add(scrollPane);
            setupEventListeners();
        }

        /** Listener tastiera, mouse e focus */
        private void setupEventListeners() {

            // Tastiera
            owner.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (!isVisible()) return;

                    int selected = list.getSelectedIndex();

                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_DOWN -> {
                            e.consume();
                            if (selected < list.getModel().getSize() - 1)
                                list.setSelectedIndex(selected + 1);
                        }
                        case KeyEvent.VK_UP -> {
                            e.consume();
                            if (selected > 0)
                                list.setSelectedIndex(selected - 1);
                        }
                        case KeyEvent.VK_ENTER -> {
                            e.consume();
                            if (selected >= 0 && currentOnSelect != null) {
                                currentOnSelect.accept(list.getSelectedValue());
                                setVisible(false);
                            }
                        }
                        case KeyEvent.VK_ESCAPE -> {
                            e.consume();
                            setVisible(false);
                        }
                    }
                }
            });

            // Hover
            list.addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int index = list.locationToIndex(e.getPoint());
                    if (index != -1 && index != list.getSelectedIndex()) {
                        list.setSelectedIndex(index);
                    }
                }
            });

            // Click
            list.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    list.clearSelection();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        int index = list.locationToIndex(e.getPoint());
                        if (index >= 0 && currentOnSelect != null) {
                            currentOnSelect.accept(list.getModel().getElementAt(index));
                            setVisible(false);
                        }
                    }
                }
            });

            // Focus
            owner.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    SwingUtilities.invokeLater(() -> setVisible(false));
                }
            });
        }

        /**
         * Mostra i suggerimenti sotto il campo associato.
         *
         * @param results lista risultati
         * @param onSelect callback selezione
         */
        public void showSuggestions(List<String> results,
                                    Consumer<String> onSelect) {
            currentOnSelect = onSelect;

            if (results.isEmpty()) {
                setVisible(false);
                return;
            }

            list.setListData(results.toArray(new String[0]));
            list.clearSelection();

            if (owner.isShowing()) {
                int width = owner.getWidth();
                int height = Math.min(results.size(), 5) * 40 + 4;
                scrollPane.setPreferredSize(new Dimension(width, height));
                setPopupSize(width, height);
                show(owner, 0, owner.getHeight());
            }
        }

        /**
         * Renderer personalizzato per i suggerimenti.
         */
        private static class StopSuggestionRenderer
                extends DefaultListCellRenderer {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                label.setBorder(BorderFactory.createEmptyBorder(
                        isSelected ? 10 : 8,
                        16,
                        isSelected ? 10 : 8,
                        16));

                label.setFont(new Font(
                        "Segoe UI",
                        isSelected ? Font.BOLD : Font.PLAIN,
                        13));

                return label;
            }
        }
    }
}
