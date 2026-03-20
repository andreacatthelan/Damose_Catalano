package org.example.renderer;

import org.example.model.WayPointModel;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.WaypointRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;

/**
 * Renderer personalizzato per waypoint di tipo "fermata".
 * <p>
 * Questa classe viene utilizzata dal {@code WaypointPainter} di JXMapViewer
 * per disegnare sulla mappa un'icona che rappresenta una fermata del trasporto pubblico.
 * <br><br>
 * Funzionalità principali:
 * <ul>
 *     <li>Carica e ridimensiona un'icona di fermata dalle risorse</li>
 *     <li>Converte la posizione geografica del waypoint in coordinate pixel</li>
 *     <li>Disegna l'icona centrata sulla posizione</li>
 *     <li>Mostra il nome della fermata solo quando lo zoom è sufficientemente ravvicinato</li>
 * </ul>
 */
public class StopWaypointRenderer implements WaypointRenderer<WayPointModel> {

    /** Icona grafica che rappresenta la fermata sulla mappa */
    private final Icon stopIcon;

    /** Soglia di zoom sotto la quale viene mostrata l'etichetta della fermata */
    private static final int LABEL_ZOOM_THRESHOLD = 3;

    /**
     * Costruttore.
     * <p>
     * Carica l'icona della fermata dalle risorse del progetto
     * e la ridimensiona alle dimensioni desiderate.
     */
    public StopWaypointRenderer() {
        ImageIcon rawIcon = new ImageIcon(
                StopWaypointRenderer.class.getResource("/icon/stopIcon.png")
        );

        int targetW = 35;
        int targetH = 35;

        Image scaled = rawIcon.getImage().getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
        this.stopIcon = new ImageIcon(scaled);
    }

    /**
     * Metodo chiamato automaticamente da JXMapViewer per disegnare ogni waypoint.
     *
     * @param g   contesto grafico
     * @param map mappa su cui disegnare
     * @param wp  waypoint da rappresentare
     */
    @Override
    public void paintWaypoint(Graphics2D g, JXMapViewer map, WayPointModel wp) {
        // Converte lat/lon in coordinate pixel
        Point2D pt = map.getTileFactory().geoToPixel(wp.getPosition(), map.getZoom());
        int x = (int) pt.getX();
        int y = (int) pt.getY();

        int w = stopIcon.getIconWidth();
        int h = stopIcon.getIconHeight();

        // Disegna l'icona centrata orizzontalmente e appoggiata sul punto
        stopIcon.paintIcon(map, g, x - w / 2, y - h);

        int zoom = map.getZoom();

        // Mostra il nome della fermata solo se si è abbastanza zoomati
        if (zoom <= LABEL_ZOOM_THRESHOLD) {
            String label = wp.getLabel();
            if (label != null && !label.isEmpty()) {
                g.setColor(Color.BLACK);
                g.setFont(g.getFont().deriveFont(Font.PLAIN, 11f));

                g.drawString(label, x + w / 2 + 2, y - h / 2);
            }
        }
    }
}
