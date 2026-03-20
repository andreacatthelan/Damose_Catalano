// GESTIONE POPUP CON CUORICINI PREFERITI CLICCABILI
package org.example.view;

import org.example.model.SearchModel;
import org.example.renderer.BusWaypointRenderer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.List;
import java.util.function.Consumer;

/**
 * Finestra popup per la gestione avanzata delle informazioni su fermate e linee,
 * con supporto ai preferiti tramite cuoricini cliccabili.
 * <p>
 * Funzionalità principali:
 * <ul>
 *     <li>Mostrare informazioni su una fermata (linee che passano)</li>
 *     <li>Mostrare informazioni su una linea (lista fermate)</li>
 *     <li>Cuore toggle per aggiungere/rimuovere preferiti</li>
 *     <li>Callback verso controller tramite {@link FavoriteButtonListener}</li>
 *     <li>Badge colorati per le linee</li>
 *     <li>Scroll personalizzato</li>
 * </ul>
 */
public class ManageView extends JDialog {

    /**
     * Listener per notificare aggiunta/rimozione preferiti.
     */
    public interface FavoriteButtonListener {
        void onFavoriteAdded(String itemId, String itemType);
        void onFavoriteRemoved(String itemId, String itemType);
    }

    private FavoriteButtonListener favoriteButtonListener;

    /**
     * Imposta il listener per i pulsanti preferiti.
     *
     * @param listener callback esterna
     */
    public void setFavoriteButtonListener(FavoriteButtonListener listener) {
        this.favoriteButtonListener = listener;
    }

    // Componenti UI principali
    private JPanel contentPanel;
    private JLabel titleLabel;
    private JPanel infoPanel;
    private JButton closeButton;
    private JPanel rightPanel;
    private JList<String> currentStopsList;
    private FavoriteButton currentFavoriteButton;
    private SearchModel searchModel;

    /**
     * Costruisce il popup di gestione fermate/linee.
     *
     * @param parent finestra principale
     * @param searchModel modello statico GTFS per colori linee
     */
    public ManageView(JFrame parent, SearchModel searchModel) {
        super(parent, "", false);
        this.searchModel = searchModel;
        setUndecorated(true);

        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout(0, 10));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        titleLabel = new JLabel();
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(new Color(40, 40, 40));
        titleLabel.setIconTextGap(8);

        closeButton = new JButton("✕");
        closeButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        closeButton.setForeground(new Color(100, 100, 100));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> setVisible(false));

        rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.add(closeButton);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        contentPanel.add(headerPanel, BorderLayout.NORTH);
        contentPanel.add(infoPanel, BorderLayout.CENTER);

        add(contentPanel);
        setSize(350, 400);
    }

    /**
     * Aggiorna il pulsante dei preferiti nel pannello destro.
     *
     * @param itemId id dell’elemento (stop_XXX o linea|direzione)
     * @param itemType tipo ("stop" o "line")
     * @param initialState stato iniziale preferito/non preferito
     */
    private void updateFavoriteButton(String itemId, String itemType, boolean initialState) {
        if (currentFavoriteButton != null) {
            rightPanel.remove(currentFavoriteButton);
        }

        currentFavoriteButton = new FavoriteButton(itemId, itemType, initialState);
        currentFavoriteButton.addActionListener(e -> currentFavoriteButton.toggleFavorite());

        rightPanel.remove(closeButton);
        rightPanel.add(currentFavoriteButton);
        rightPanel.add(closeButton);

        rightPanel.revalidate();
        rightPanel.repaint();
    }

    /**
     * Pulsante cuore toggle per aggiungere/rimuovere preferiti.
     */
    private class FavoriteButton extends JButton {
        private boolean isFavorite = false;
        private String itemId;
        private String itemType;

        public FavoriteButton(String itemId, String itemType, boolean initialState) {
            this.itemId = itemId;
            this.itemType = itemType;
            this.isFavorite = initialState;
            initButton();
        }

        private void initButton() {
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            updateButtonStyle();
        }

        /**
         * Inverte lo stato del cuore e notifica il listener.
         */
        private void toggleFavorite() {
            isFavorite = !isFavorite;
            updateButtonStyle();

            if (favoriteButtonListener != null) {
                if (isFavorite) {
                    favoriteButtonListener.onFavoriteAdded(itemId, itemType);
                } else {
                    favoriteButtonListener.onFavoriteRemoved(itemId, itemType);
                }
            }
        }

        /**
         * Aggiorna l’aspetto grafico del cuore.
         */
        private void updateButtonStyle() {
            if (isFavorite) {
                setText("❤\uFE0F");
                setBackground(new Color(255, 69, 0));
                setForeground(Color.WHITE);
            } else {
                setText("\uD83E\uDD0D");
                setBackground(new Color(240, 240, 240));
                setForeground(new Color(80, 80, 80));
            }
            setOpaque(true);
        }

        public void setFavorite(boolean favorite) {
            this.isFavorite = favorite;
            updateButtonStyle();
        }

        public String getItemId() { return itemId; }
        public String getItemType() { return itemType; }
    }

    /**
     * Mostra informazioni su una fermata:
     * <ul>
     *     <li>Nome fermata</li>
     *     <li>Linee che passano</li>
     *     <li>Badge colorati cliccabili</li>
     *     <li>Cuore preferiti</li>
     * </ul>
     *
     * @param stopName nome fermata
     * @param routeNumbers lista linee con orari
     * @param placeholderColor colore placeholder se nessuna linea
     * @param onRouteClick callback click linea
     * @param isFavorite stato preferito iniziale
     */
    public void showStopInfo(String stopName, List<String> routeNumbers, Color placeholderColor,
                             Consumer<String> onRouteClick, boolean isFavorite) {
        titleLabel.setText(stopName);
        titleLabel.setIcon(new ImageIcon(createStopIcon()));
        updateFavoriteButton("stop_" + stopName, "stop", isFavorite);

        infoPanel.removeAll();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel lineLabel = new JLabel("Linee che passano:");
        lineLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        lineLabel.setForeground(new Color(60, 60, 60));
        lineLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        lineLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lineLabel);

        if (routeNumbers.size() == 1 && routeNumbers.get(0).equals("Nessuna linea - -")) {
            JLabel placeholderLabel = new JLabel("Nessuna linea - -");
            placeholderLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            placeholderLabel.setForeground(placeholderColor != null ? placeholderColor : Color.GRAY);
            placeholderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            placeholderLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
            infoPanel.add(placeholderLabel);
        } else {
            JPanel linesContainer = new JPanel();
            linesContainer.setLayout(new BoxLayout(linesContainer, BoxLayout.Y_AXIS));
            linesContainer.setBackground(Color.WHITE);

            for (String routeWithTime : routeNumbers) {
                String[] split = routeWithTime.split(" - ", 2);
                String routeName = split[0].trim();
                String routeTime = (split.length > 1) ? split[1].trim() : "";

                JPanel linePanel = new JPanel();
                linePanel.setLayout(new BoxLayout(linePanel, BoxLayout.X_AXIS));
                linePanel.setBackground(Color.WHITE);
                linePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

                Color routeColor = searchModel.getRouteColor(routeName);
                JLabel routeBadge = createRouteBadge(routeName, routeColor);
                routeBadge.setCursor(new Cursor(Cursor.HAND_CURSOR));
                routeBadge.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (onRouteClick != null) onRouteClick.accept(routeName);
                    }
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        routeBadge.setBackground(routeColor.darker());
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        routeBadge.setBackground(routeColor);
                    }
                });

                JLabel timeLabel = new JLabel(routeTime);
                timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
                timeLabel.setForeground(new Color(100, 100, 100));
                timeLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

                linePanel.add(routeBadge);
                linePanel.add(timeLabel);
                linePanel.setBorder(new EmptyBorder(0, 0, 8, 0));
                linesContainer.add(linePanel);
            }

            JScrollPane scrollPane = new JScrollPane(linesContainer);
            scrollPane.setBorder(null);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            infoPanel.add(scrollPane);
        }

        setSize(350, 400);
        revalidate();
        repaint();
    }

    /**
     * Mostra informazioni su una linea:
     * <ul>
     *     <li>Numero linea + direzione</li>
     *     <li>Lista fermate con icona bus sulla fermata corrente</li>
     *     <li>Cuore preferiti</li>
     * </ul>
     *
     * @param routeNumber numero linea
     * @param direction direzione testuale
     * @param directionId id direzione GTFS
     * @param stops lista fermate con orari
     * @param currentStopIndex indice fermata corrente
     * @param onStopClick callback click fermata
     * @param isFavorite stato preferito iniziale
     */
    public void showRouteInfo(String routeNumber, String direction, String directionId,
                              List<String> stops, int currentStopIndex,
                              Consumer<String> onStopClick, boolean isFavorite) {

        titleLabel.setText("Linea " + routeNumber);
        titleLabel.setIcon(new ImageIcon(createBusIcon()));
        updateFavoriteButton(routeNumber + "|" + directionId, "line", isFavorite);

        infoPanel.removeAll();
        infoPanel.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(Color.WHITE);

        JLabel directionLabel = new JLabel("→ " + direction);
        directionLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        directionLabel.setForeground(new Color(60, 60, 60));
        directionLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        directionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(directionLabel);

        JLabel stopsLabel = new JLabel("Fermate della linea:");
        stopsLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        stopsLabel.setForeground(new Color(80, 80, 80));
        stopsLabel.setBorder(new EmptyBorder(0, 0, 8, 0));
        stopsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(stopsLabel);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String stopWithTime : stops) listModel.addElement(stopWithTime);

        JList<String> stopsList = new JList<>(listModel);
        this.currentStopsList = stopsList;
        stopsList.setFont(new Font("SansSerif", Font.PLAIN, 11));
        stopsList.setBackground(Color.WHITE);
        stopsList.setSelectionBackground(new Color(230, 240, 255));
        stopsList.setSelectionForeground(Color.BLACK);
        stopsList.setFixedCellHeight(30);
        stopsList.setCursor(new Cursor(Cursor.HAND_CURSOR));
        stopsList.setBorder(new EmptyBorder(5, 5, 5, 5));

        // Renderer custom con icone
        stopsList.setCellRenderer(new DefaultListCellRenderer() {
            private final Icon busIcon;
            private final Icon dotIcon;

            {
                URL busUrl = BusWaypointRenderer.class.getResource("/icon/busIcon.png");
                if (busUrl != null) {
                    ImageIcon rawBus = new ImageIcon(busUrl);
                    if (rawBus.getImageLoadStatus() == MediaTracker.COMPLETE) {
                        Image img = rawBus.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
                        busIcon = new ImageIcon(img);
                    } else {
                        busIcon = null;
                    }
                } else {
                    busIcon = null;
                }

                int size = 8;
                BufferedImage bi = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = bi.createGraphics();
                g2.setColor(Color.BLACK);
                g2.fillOval(0, 0, size - 1, size - 1);
                g2.dispose();
                dotIcon = new ImageIcon(bi);
            }

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String text = (String) value;
                label.setText(" " + text);

                if (index == currentStopIndex && currentStopIndex >= 0 && busIcon != null) {
                    label.setIcon(busIcon);
                } else {
                    label.setIcon(dotIcon);
                }

                label.setHorizontalTextPosition(SwingConstants.RIGHT);
                label.setIconTextGap(8);
                return label;
            }
        });

        if (onStopClick != null) {
            stopsList.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int index = stopsList.locationToIndex(e.getPoint());
                    if (index >= 0) {
                        String selectedStop = stopsList.getModel().getElementAt(index);
                        String[] parts = selectedStop.split(" - ", 2);
                        String stopNameOnly = parts[0].trim();
                        onStopClick.accept(stopNameOnly);
                    }
                }
            });
        }

        JScrollPane scrollPane = new JScrollPane(stopsList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setPreferredSize(new Dimension(12, 0));
        verticalScrollBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(150, 150, 150);
                this.trackColor = new Color(240, 240, 240);
            }
            @Override
            protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
            @Override
            protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
        });

        infoPanel.add(topPanel, BorderLayout.NORTH);
        infoPanel.add(scrollPane, BorderLayout.CENTER);

        setSize(350, 400);
        revalidate();
        repaint();
    }

    /**
     * Crea un badge colorato per una linea.
     *
     * @param routeNumber numero linea
     * @param customColor colore personalizzato (opzionale)
     * @return JLabel badge
     */
    private JLabel createRouteBadge(String routeNumber, Color customColor) {
        JLabel badge = new JLabel(routeNumber);
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setForeground(Color.WHITE);
        badge.setBackground(customColor != null ? customColor : searchModel.getRouteColor(routeNumber));
        badge.setOpaque(true);
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setBorder(new EmptyBorder(6, 10, 6, 10));
        return badge;
    }

    private Image createStopIcon() {
        return new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
    }

    private Image createBusIcon() {
        return new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
    }

    /**
     * Mostra il popup alle coordinate specificate.
     */
    public void showAt(int x, int y) {
        setLocation(x, y);
        setVisible(true);
    }

    /**
     * Aggiorna lo stato del pulsante preferiti per un elemento specifico.
     * <p>
     * Questo metodo viene usato dal controller quando cambia lo stato
     * dei preferiti (ad esempio dopo un salvataggio su file o database).
     * <ul>
     *     <li>Ricostruisce il pulsante cuore nel pannello destro</li>
     *     <li>Se il pulsante corrente corrisponde all’elemento aggiornato,
     *         ne modifica lo stato grafico</li>
     * </ul>
     *
     * @param itemId id dell’elemento (es. "stop_1234" o "73|1")
     * @param itemType tipo dell’elemento ("stop" o "line")
     * @param isFavorite nuovo stato preferito
     */
    public void setFavoriteState(String itemId, String itemType, boolean isFavorite) {
        updateFavoriteButton(itemId, itemType, isFavorite);
        if (currentFavoriteButton != null
                && currentFavoriteButton.getItemId().equals(itemId)
                && currentFavoriteButton.getItemType().equals(itemType)) {
            currentFavoriteButton.setFavorite(isFavorite);
        }
    }

    /**
     * Restituisce l’indice della fermata selezionata nella lista fermate
     * della vista "info linea".
     * <p>
     * Utile per:
     * <ul>
     *     <li>evidenziare la fermata corrente sulla mappa</li>
     *     <li>sincronizzare UI e controller</li>
     * </ul>
     *
     * @return indice fermata selezionata, oppure -1 se nessuna selezione
     */
    public int getSelectedStopIndex() {
        return currentStopsList != null ? currentStopsList.getSelectedIndex() : -1;
    }
}
