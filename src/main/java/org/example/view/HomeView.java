package org.example.view;

import org.example.controller.StatusController;
import org.example.model.Routes;
import org.example.model.WayPointModel;
import org.example.renderer.BusWaypointRenderer;
import org.example.renderer.StopWaypointRenderer;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.*;
import org.jxmapviewer.painter.Painter;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.util.Set;

/**
 * Vista principale dell’applicazione: contiene la mappa JXMapViewer e tutti gli overlay
 * (barra di ricerca, preferiti, zoom, legenda, stato ritardi).
 * <p>
 * Funzionalità principali:
 * <ul>
 *     <li>Mappa fullscreen con gestione responsive</li>
 *     <li>Overlay ai 4 angoli (search, preferiti, zoom, legenda, status)</li>
 *     <li>Painter per percorsi, fermate e bus realtime</li>
 *     <li>Supporto per waypoint singoli o multipli</li>
 * </ul>
 */
public class HomeView extends JPanel {

    // Componenti mappa + painter
    private JButton zoomInButton;
    private JButton zoomOutButton;
    private JButton infoTimeButton;
    private JXMapViewer mapViewer;
    private JLayeredPane layeredPane;
    private RoutePainterView routePainter;
    private WaypointPainter<WayPointModel> waypointPainter;
    private WayPointModel currentWaypoint;
    private StatusView statusView;
    private StatusController statusController;
    private WaypointPainter<WayPointModel> busWaypointPainter;
    private MapKeyView mapKeyView;

    // Dimensione fissa bottoni toolbar (44x44px uniformi)
    private static final Dimension BTN_SIZE = new Dimension(44, 44);
    private static final int MARGIN = 10;

    /**
     * Costruisce la HomeView principale, composta da:
     * <ul>
     *     <li>Mappa JXMapViewer fullscreen</li>
     *     <li>Overlay top-left: SearchView + FavoriteView</li>
     *     <li>Overlay top-right: Zoom+, Info, Zoom-, Preferiti</li>
     *     <li>Overlay bottom-right: Legenda + StatusView</li>
     * </ul>
     *
     * @param searchView barra di ricerca
     * @param favoriteView pannello preferiti
     * @param statusView pannello stato ritardi
     * @param statusController controller per aggiornare lo stato
     */
    public HomeView(SearchView searchView, FavoriteView favoriteView,
                    StatusView statusView, StatusController statusController) {

        this.statusView = statusView;
        this.statusController = statusController;
        setLayout(new BorderLayout());

        // === MAPPA CENTRALE ===
        mapViewer = MapInitializer.creaMappaBase(statusController);
        mapViewer.setFocusable(false);
        mapViewer.setRequestFocusEnabled(false);
        mapViewer.setOpaque(false);

        // === LAYERED PANE ===
        layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(900, 700));
        layeredPane.setLayout(null);

        mapViewer.setBounds(0, 0, 900, 700);
        layeredPane.add(mapViewer, JLayeredPane.DEFAULT_LAYER);

        // ===== OVERLAY TOP-LEFT =====
        JPanel topLeftOverlay = new JPanel();
        topLeftOverlay.setOpaque(false);
        topLeftOverlay.setLayout(new BoxLayout(topLeftOverlay, BoxLayout.Y_AXIS));
        topLeftOverlay.setBorder(BorderFactory.createEmptyBorder(MARGIN, MARGIN, MARGIN, MARGIN));

        topLeftOverlay.add(searchView);
        topLeftOverlay.add(Box.createVerticalStrut(5));

        layeredPane.add(topLeftOverlay, JLayeredPane.POPUP_LAYER);

        // ===== BOTTONI TOP-RIGHT =====
        zoomInButton = new JButton("+");
        zoomOutButton = new JButton("-");
        infoTimeButton = new JButton();

        URL iconUrl = HomeView.class.getResource("/icon/statsIcon.png");
        if (iconUrl != null) {
            ImageIcon icon = new ImageIcon(iconUrl);
            Image scaled = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            infoTimeButton.setIcon(new ImageIcon(scaled));
        } else {
            infoTimeButton.setText("📊");
        }

        zoomInButton.setFocusable(false);
        zoomOutButton.setFocusable(false);
        infoTimeButton.setFocusable(false);
        favoriteView.setFocusable(false);

        zoomInButton.setPreferredSize(BTN_SIZE);
        zoomOutButton.setPreferredSize(BTN_SIZE);
        infoTimeButton.setPreferredSize(BTN_SIZE);
        favoriteView.setPreferredSize(BTN_SIZE);

        JPanel topRightOverlay = new JPanel(new GridLayout(2, 2, 8, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 120));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        topRightOverlay.setOpaque(false);
        topRightOverlay.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        topRightOverlay.add(zoomInButton);
        topRightOverlay.add(infoTimeButton);
        topRightOverlay.add(zoomOutButton);
        topRightOverlay.add(favoriteView);

        layeredPane.add(topRightOverlay, JLayeredPane.PALETTE_LAYER);

        zoomInButton.addActionListener(e -> mapViewer.setZoom(Math.max(0, mapViewer.getZoom() - 1)));
        zoomOutButton.addActionListener(e -> mapViewer.setZoom(Math.min(20, mapViewer.getZoom() + 1)));

        // ===== OVERLAY BOTTOM-RIGHT =====
        mapKeyView = new MapKeyView();

        JPanel bottomRightOverlay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 120));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bottomRightOverlay.setOpaque(false);
        bottomRightOverlay.setLayout(new BoxLayout(bottomRightOverlay, BoxLayout.Y_AXIS));
        bottomRightOverlay.setBorder(BorderFactory.createEmptyBorder(MARGIN, MARGIN, MARGIN, MARGIN));

        bottomRightOverlay.add(mapKeyView);
        bottomRightOverlay.add(Box.createVerticalStrut(5));
        bottomRightOverlay.add(statusView);

        layeredPane.add(bottomRightOverlay, JLayeredPane.POPUP_LAYER);

        add(layeredPane, BorderLayout.CENTER);

        // ===== RESIZE RESPONSIVE =====
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int width = getWidth();
                int height = getHeight();

                layeredPane.setBounds(0, 0, width, height);
                mapViewer.setBounds(0, 0, width, height);

                Dimension tlSize = topLeftOverlay.getPreferredSize();
                topLeftOverlay.setBounds(MARGIN, MARGIN, tlSize.width, tlSize.height);

                Dimension trSize = topRightOverlay.getPreferredSize();
                topRightOverlay.setBounds(width - trSize.width - MARGIN, MARGIN, trSize.width, trSize.height);

                Dimension brSize = bottomRightOverlay.getPreferredSize();
                bottomRightOverlay.setBounds(width - brSize.width - MARGIN,
                        height - brSize.height - MARGIN, brSize.width, brSize.height);
            }
        });
    }

    /** @return il componente mappa */
    public JXMapViewer getMapViewer() { return mapViewer; }

    /** @return il bottone info/statistiche */
    public JButton getInfoTimeButton() { return infoTimeButton; }

    /** @return il waypoint attualmente evidenziato */
    public WayPointModel getCurrentWaypoint() { return currentWaypoint; }

    /**
     * Mostra un percorso sulla mappa tramite RoutePainter.
     *
     * @param geoPositions lista di coordinate del percorso
     * @param route route GTFS per determinare stile/colore
     */
    public void showRoute(List<GeoPosition> geoPositions, Routes route) {
        Routes.RouteType type = (route != null && route.getRouteType() != null) ? route.getRouteType() : Routes.RouteType.UNKNOWN;
        routePainter = new RoutePainterView(geoPositions, type);
        refreshOverlayPainters();
    }

    /**
     * Mostra un insieme di fermate sulla mappa.
     *
     * @param waypoints insieme di waypoint fermata
     */
    public void setWaypoints(Set<WayPointModel> waypoints) {
        if (waypoints == null || waypoints.isEmpty()) {
            waypointPainter = null;
        } else {
            waypointPainter = new WaypointPainter<>();
            waypointPainter.setWaypoints(waypoints);
            waypointPainter.setRenderer(new StopWaypointRenderer());
        }
        refreshOverlayPainters();
    }

    /**
     * Ricostruisce il CompoundPainter combinando:
     * <ul>
     *     <li>RoutePainter</li>
     *     <li>StopWaypointPainter</li>
     *     <li>BusWaypointPainter</li>
     * </ul>
     */
    private void refreshOverlayPainters() {
        List<Painter<JXMapViewer>> painters = new ArrayList<>();
        if (routePainter != null) painters.add((Painter<JXMapViewer>) routePainter);
        if (waypointPainter != null) painters.add((Painter<JXMapViewer>) waypointPainter);
        if (busWaypointPainter != null) painters.add((Painter<JXMapViewer>) busWaypointPainter);

        if (painters.isEmpty()) {
            mapViewer.setOverlayPainter(null);
        } else if (painters.size() == 1) {
            mapViewer.setOverlayPainter(painters.get(0));
        } else {
            CompoundPainter<JXMapViewer> cp = new CompoundPainter<>();
            cp.setPainters(painters);
            mapViewer.setOverlayPainter(cp);
        }
        mapViewer.repaint();
    }

    /**
     * Evidenzia una singola fermata sulla mappa.
     *
     * @param newWaypoint waypoint da evidenziare
     */
    public void setSingleWaypoint(WayPointModel newWaypoint) {
        currentWaypoint = newWaypoint;
        if (currentWaypoint != null) {
            setWaypoints(Set.of(currentWaypoint));
        } else {
            setWaypoints(null);
        }
    }

    /**
     * Mostra i bus realtime sulla mappa.
     *
     * @param busWaypoints waypoint dei bus
     */
    public void setBusWaypoints(Set<WayPointModel> busWaypoints) {
        if (busWaypoints == null || busWaypoints.isEmpty()) {
            busWaypointPainter = null;
        } else {
            busWaypointPainter = new WaypointPainter<>();
            busWaypointPainter.setWaypoints(busWaypoints);
            busWaypointPainter.setRenderer(new BusWaypointRenderer());
        }
        refreshOverlayPainters();
    }
}
