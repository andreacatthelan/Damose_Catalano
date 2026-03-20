package org.example.view;

import org.example.model.Routes;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.painter.Painter;

import java.awt.*;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.List;

/**
 * Painter personalizzato per disegnare un percorso (polilinea) sulla mappa JXMapViewer.
 * <p>
 * Funzionalità:
 * <ul>
 *     <li>Disegna una linea continua seguendo una lista ordinata di coordinate</li>
 *     <li>Colora la linea in base al tipo di trasporto ({@link Routes.RouteType})</li>
 *     <li>Converte automaticamente le coordinate geografiche in coordinate pixel della mappa</li>
 * </ul>
 *
 * Questo painter viene combinato in un {@code CompoundPainter} insieme ai waypoint
 * (fermate e bus) nella HomeView.
 */
public class RoutePainterView implements Painter<JXMapViewer> {

    /** Sequenza ordinata delle coordinate del percorso */
    private final List<GeoPosition> track;

    /** Tipo di linea (BUS, TRAM, METRO, ecc.) per determinare il colore */
    private final Routes.RouteType routeType;

    /**
     * Costruisce un painter per un percorso.
     *
     * @param track lista ordinata di coordinate geografiche
     * @param routeType tipo di linea per definire il colore
     */
    public RoutePainterView(List<GeoPosition> track, Routes.RouteType routeType) {
        this.track = track;
        this.routeType = routeType;
    }

    /**
     * Disegna la polilinea del percorso sulla mappa.
     *
     * @param g contesto grafico
     * @param map mappa JXMapViewer
     * @param w larghezza viewport
     * @param h altezza viewport
     */
    @Override
    public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
        g = (Graphics2D) g.create();

        // Colore linea per tipo trasporto
        Color lineColor;
        if (routeType == null) {
            lineColor = Color.GRAY;
        } else {
            switch (routeType) {
                case BUS:
                    lineColor = new Color(255, 105, 180); // Rosa
                    break;
                case TRAM:
                    lineColor = new Color(135, 93, 1);    // Giallo scuro
                    break;
                case MEA:
                    lineColor = new Color(230, 120, 0);   // Arancione Metro A
                    break;
                case MEB:
                case MEB1:
                    lineColor = new Color(0, 150, 200);   // Blu Metro B/B1
                    break;
                case MEC:
                    lineColor = new Color(0, 150, 0);     // Verde Metro C
                    break;
                case METRO:
                    lineColor = Color.CYAN;               // Generico
                    break;
                default:
                    lineColor = Color.BLACK;
            }
        }

        g.setColor(lineColor);
        g.setStroke(new BasicStroke(3)); // Spessore linea 3px

        if (track == null || track.isEmpty()) {
            g.dispose();
            return;
        }

        // Disegna polilinea
        GeneralPath path = new GeneralPath();
        boolean first = true;

        for (GeoPosition gp : track) {
            // Converti geo → pixel mappa → viewport
            Point2D pt = map.getTileFactory().geoToPixel(gp, map.getZoom());
            Point2D viewPt = new Point2D.Double(
                    pt.getX() - map.getViewportBounds().getX(),
                    pt.getY() - map.getViewportBounds().getY()
            );

            if (first) {
                path.moveTo(viewPt.getX(), viewPt.getY());
                first = false;
            } else {
                path.lineTo(viewPt.getX(), viewPt.getY());
            }
        }

        g.draw(path);
        g.dispose();
    }
}
