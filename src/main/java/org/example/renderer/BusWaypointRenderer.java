package org.example.renderer;

import org.example.model.WayPointModel;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.WaypointRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;

/**
 * Renderer personalizzato per waypoint di tipo "bus".
 * <p>
 * Questa classe viene utilizzata dal {@code WaypointPainter} di JXMapViewer
 * per disegnare sulla mappa un'icona di autobus e un'etichetta associata.
 * <br><br>
 * Funzionalità principali:
 * <ul>
 *     <li>Carica e ridimensiona un'icona bus dalle risorse</li>
 *     <li>Converte la posizione geografica del waypoint in coordinate pixel</li>
 *     <li>Disegna l'icona centrata sulla posizione</li>
 *     <li>Mostra un'etichetta (es. numero linea) accanto al marker</li>
 * </ul>
 */
public class BusWaypointRenderer implements WaypointRenderer<WayPointModel> {

    /** Icona del bus da disegnare sulla mappa */
    private final Icon busIcon;

    /**
     * Costruttore.
     * <p>
     * Carica l'immagine del bus dalle risorse del progetto
     * e la ridimensiona alle dimensioni desiderate.
     */
    public BusWaypointRenderer() {
        ImageIcon rawIcon = new ImageIcon(getClass().getResource("/icon/busIcon.png"));

        int targetW = 50;
        int targetH = 50;

        Image scaled = rawIcon.getImage().getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
        this.busIcon = new ImageIcon(scaled);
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

        int w = busIcon.getIconWidth();
        int h = busIcon.getIconHeight();

        // Disegna l'icona centrata sopra il punto
        busIcon.paintIcon(map, g, x - w / 2, y - h);

        // Disegna l'etichetta (es. numero linea)
        String label = wp.getLabel();
        if (label != null && !label.isEmpty()) {
            g.setColor(Color.BLACK);
            g.setFont(g.getFont().deriveFont(Font.BOLD, 12f));

            g.drawString(label, x + w / 2 + 2, y - h / 2);
        }
    }
}
